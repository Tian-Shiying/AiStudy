package com.example.demo.service.wiki;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BWIKI 内容抓取服务（增强版）
 * 具备重试、超时控制、多层降级解析策略
 */
@Slf4j
@Service
public class WikiCrawlerService {
    private static final String WIKI_URL = "https://wiki.biligame.com/blhx/首页";
    private static final Pattern ACTIVITY_PATTERN = Pattern.compile(
            "「([^」]+)」\\s*([0-9]{2}\\.[0-9]{2}-[0-9]{2}\\.[0-9]{2})?");
    private static final Pattern ALT_ACTIVITY_PATTERN = Pattern.compile(
            "(?:活动|限时)[：:]?\\s*([^\\n【】]+?)(?:\\s+|\\n)(?:时间|期间|期限)?[:：]?\\s*([0-9]{1,2}月[0-9]{1,2}日?[-~至][0-9]{1,2}月[0-9]{1,2}日?)?");
    private static final int MAX_UPDATE_LOGS = 10;
    private static final int MAX_DAILY_REMINDER_LENGTH = 120;
    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_BASE_DELAY_MS = 1_000;

    private final RestTemplate restTemplate;
    private final LoadingCache<String, WikiInfo> cache;

    public WikiCrawlerService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(READ_TIMEOUT_MS);
        this.restTemplate = new RestTemplate(factory);
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build(key -> doFetchWithRetry());
    }

    public WikiInfo fetchWikiInfo() {
        return cache.get("wiki");
    }

    public WikiInfo refreshWikiInfo() {
        cache.invalidate("wiki");
        return cache.get("wiki");
    }

    /**
     * 带重试机制的抓取
     */
    private WikiInfo doFetchWithRetry() {
        WikiInfo lastResult = null;
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                if (attempt > 1) {
                    long delay = RETRY_BASE_DELAY_MS * (1L << (attempt - 2)); // 指数退避: 1s, 2s
                    log.info("[Wiki-Crawl] 第 {} 次重试，等待 {}ms", attempt, delay);
                    Thread.sleep(delay);
                }
                WikiInfo result = doFetch();
                // 如果解析结果质量足够好，直接返回
                if (isResultQualityAcceptable(result)) {
                    log.info("[Wiki-Crawl] 第 {} 次尝试成功，结果质量良好", attempt);
                    return result;
                }
                // 否则保存结果，继续重试看能否拿到更好的
                lastResult = result;
                log.warn("[Wiki-Crawl] 第 {} 次尝试结果质量不足，继续重试", attempt);
            } catch (ResourceAccessException e) {
                lastException = e;
                boolean isTimeout = e.getCause() instanceof SocketTimeoutException;
                log.warn("[Wiki-Crawl] 第 {} 次尝试网络{}: {}", attempt, isTimeout ? "超时" : "失败", e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("[Wiki-Crawl] 重试被中断");
                break;
            } catch (Exception e) {
                lastException = e;
                log.warn("[Wiki-Crawl] 第 {} 次尝试异常: {}", attempt, e.getMessage());
            }
        }

        // 所有重试结束
        if (lastResult != null && !lastResult.isCompletelyEmpty()) {
            log.info("[Wiki-Crawl] 使用最后一次尝试的部分结果作为降级返回");
            return lastResult;
        }

        log.error("[Wiki-Crawl] 所有 {} 次尝试均失败，返回降级信息", MAX_RETRIES, lastException);
        return fallbackWikiInfo();
    }

    private WikiInfo doFetch() {
        log.info("[Wiki-Crawl] 开始抓取 WIKI 数据, URL: {}", WIKI_URL);
        long startTime = System.currentTimeMillis();
        try {
            byte[] bytes = restTemplate.getForObject(java.net.URI.create(WIKI_URL), byte[].class);
            if (bytes == null || bytes.length == 0) {
                log.warn("[Wiki-Crawl] 获取到的 HTML 为空");
                return emptyWikiInfo();
            }
            String html = new String(bytes, StandardCharsets.UTF_8);
            if (html.isBlank()) {
                log.warn("[Wiki-Crawl] HTML 内容为空");
                return emptyWikiInfo();
            }

            Document doc = Jsoup.parse(html);

            String dailyReminder = parseDailyReminder(doc);
            List<Activity> activities = parseActivities(doc);
            List<String> updateLogs = parseUpdateLogs(doc);

            long duration = System.currentTimeMillis() - startTime;
            log.info("[Wiki-Crawl] WIKI 数据解析完成, 耗时: {}ms, 提醒: '{}...', 活动数: {}, 日志数: {}",
                    duration,
                    dailyReminder.length() > 20 ? dailyReminder.substring(0, 20) : dailyReminder,
                    activities.size(),
                    updateLogs.size());
            return new WikiInfo(dailyReminder, activities, updateLogs, System.currentTimeMillis());
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[Wiki-Crawl] 抓取 WIKI 失败, 耗时: {}ms, 错误: {}", duration, e.getMessage());
            throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException(e);
        }
    }

    /**
     * 判断解析结果质量是否可接受
     */
    private boolean isResultQualityAcceptable(WikiInfo info) {
        if (info == null) return false;
        // 至少有每日提醒 + 至少一个活动，或至少有更新日志
        boolean hasReminder = info.dailyReminder() != null && !info.dailyReminder().isBlank();
        boolean hasActivities = info.recentActivities() != null && !info.recentActivities().isEmpty();
        boolean hasLogs = info.updateLogs() != null && !info.updateLogs().isEmpty();
        return (hasReminder && hasActivities) || (hasActivities && hasLogs) || (hasReminder && hasLogs);
    }

    // ==================== 每日提醒解析（多层降级） ====================

    private String parseDailyReminder(Document doc) {
        // 策略1: 从事件日历表格中查找红色字体
        String result = tryParseFromSelectors(doc,
                new String[]{"table.eventCalendar", "table.event-calendar", "table.EventCalendar"},
                "font[color=red]", "今天是");
        if (!result.isEmpty()) return result;

        // 策略2: 从通用wiki表格中查找
        result = tryParseFromSelectors(doc,
                new String[]{"table.wikitable", "table.wiki-table", "table[data-name=calendar]"},
                "font[color=red], span[style*=red], .text-danger, .text-red", "今天是");
        if (!result.isEmpty()) return result;

        // 策略3: 从侧边栏/面板查找
        result = tryParseFromSelectors(doc,
                new String[]{".sidebar", "#sidebar", ".side-panel", ".mw-parser-output > div", ".card"},
                "*", "今天是");
        if (!result.isEmpty()) return result;

        // 策略4: 全局搜索红色字体
        for (Element font : doc.select("font[color=red], span[style*=red], .text-danger")) {
            String text = font.text().trim();
            if (text.contains("今天是") && text.length() < MAX_DAILY_REMINDER_LENGTH) {
                return text;
            }
        }

        // 策略5: 全文正则匹配
        String bodyText = doc.body().text();
        Matcher m = Pattern.compile("今天是[^。哦！\n]{2,60}[。哦！]").matcher(bodyText);
        if (m.find()) {
            return m.group().trim();
        }

        // 策略6: 简单文本搜索
        int idx = bodyText.indexOf("今天是");
        if (idx >= 0) {
            int end = findSentenceEnd(bodyText, idx);
            return bodyText.substring(idx, end).trim();
        }

        return "";
    }

    private String tryParseFromSelectors(Document doc, String[] containerSelectors,
                                          String textSelectors, String keyword) {
        for (String containerSel : containerSelectors) {
            Element container = doc.selectFirst(containerSel);
            if (container == null) continue;
            for (Element el : container.select(textSelectors)) {
                String text = el.text().trim();
                if (text.contains(keyword) && text.length() < MAX_DAILY_REMINDER_LENGTH) {
                    return text;
                }
            }
        }
        return "";
    }

    private int findSentenceEnd(String text, int start) {
        int end = text.indexOf("哦", start);
        if (end < 0) end = text.indexOf("。", start);
        if (end < 0) end = text.indexOf("！", start);
        if (end < 0) end = text.indexOf('\n', start);
        if (end < 0) {
            end = Math.min(start + MAX_DAILY_REMINDER_LENGTH, text.length());
        } else {
            end = end + 1; // 包含结束标点
        }
        return end;
    }

    // ==================== 活动解析（多层降级） ====================

    private List<Activity> parseActivities(Document doc) {
        Set<Activity> activities = new LinkedHashSet<>();

        // 策略1: 从含"最近活动"的表格单元格中提取
        for (String keyword : new String[]{"最近活动", "当前活动", "限时活动", "正在进行", "活动"}) {
            Elements cells = doc.select("td:contains(" + keyword + "), th:contains(" + keyword + "), " +
                    "div:contains(" + keyword + "), span:contains(" + keyword + ")");
            for (Element cell : cells) {
                Element container = cell.closest("table, div.card, div.panel, section");
                if (container == null) container = cell.parent();
                extractActivitiesFromText(container.text(), activities);
            }
            if (!activities.isEmpty()) break;
        }

        // 策略2: 从全文中提取
        if (activities.isEmpty()) {
            extractActivitiesFromText(doc.body().text(), activities);
        }

        // 策略3: 备用正则匹配（更宽松的活动名称模式）
        if (activities.isEmpty()) {
            extractActivitiesWithAltPattern(doc.body().text(), activities);
        }

        return new ArrayList<>(activities);
    }

    private void extractActivitiesFromText(String text, Set<Activity> activities) {
        Matcher matcher = ACTIVITY_PATTERN.matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1);
            String period = matcher.group(2) != null ? matcher.group(2) : "";
            if (name.length() > 1 && name.length() < 30) {
                activities.add(new Activity(name, period));
            }
        }
    }

    private void extractActivitiesWithAltPattern(String text, Set<Activity> activities) {
        Matcher matcher = ALT_ACTIVITY_PATTERN.matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1).trim();
            String period = matcher.group(2) != null ? matcher.group(2) : "";
            if (name.length() > 1 && name.length() < 30 && !name.contains("BWIKI") && !name.contains("wiki")) {
                activities.add(new Activity(name, period));
            }
        }
    }

    // ==================== 更新日志解析（多层降级） ====================

    private List<String> parseUpdateLogs(Document doc) {
        List<String> logs = new ArrayList<>();

        // 策略1: 从h2/h3/h4标题"更新日志"后的列表
        Elements headers = doc.select("h2, h3, h4, .mw-headline");
        for (Element header : headers) {
            if (header.text().contains("更新日志") || header.text().contains("更新记录") || header.text().contains("最近更新")) {
                Element sibling = header.nextElementSibling();
                while (sibling != null && !sibling.tagName().matches("h[1-6]")) {
                    if (sibling.tagName().equals("ul") || sibling.tagName().equals("ol")) {
                        addLogItems(sibling.select("li"), logs);
                    }
                    sibling = sibling.nextElementSibling();
                }
                if (!logs.isEmpty()) break;
            }
        }

        // 策略2: 从含"更新"的div/panel中提取列表
        if (logs.isEmpty()) {
            for (Element div : doc.select("div:contains(更新日志), div:contains(更新记录), section:contains(更新)")) {
                addLogItems(div.select("li"), logs);
                if (!logs.isEmpty()) break;
            }
        }

        return logs;
    }

    private void addLogItems(Elements items, List<String> logs) {
        for (Element li : items) {
            String text = li.text().trim();
            if (!text.isEmpty() && !logs.contains(text) && logs.size() < MAX_UPDATE_LOGS) {
                logs.add(text);
            }
        }
    }

    // ==================== 降级信息 ====================

    private WikiInfo emptyWikiInfo() {
        return new WikiInfo("", Collections.emptyList(), Collections.emptyList(), System.currentTimeMillis());
    }

    private WikiInfo fallbackWikiInfo() {
        String fallbackText = """
                BWIKI 页面暂时无法访问，可能是网络问题或 BWIKI 正在维护。
                
                你可以：
                1. 点击"刷新"按钮稍后重试
                2. 直接访问 https://wiki.biligame.com/blhx/首页 查看最新信息
                3. 使用 AI 问答功能询问当前活动信息
                """;
        return new WikiInfo(fallbackText, Collections.emptyList(), Collections.emptyList(), System.currentTimeMillis());
    }

    // ==================== 数据模型 ====================

    public record WikiInfo(
            String dailyReminder,
            List<Activity> recentActivities,
            List<String> updateLogs,
            long fetchTime
    ) {
        public boolean isCompletelyEmpty() {
            return (dailyReminder == null || dailyReminder.isBlank())
                    && (recentActivities == null || recentActivities.isEmpty())
                    && (updateLogs == null || updateLogs.isEmpty());
        }

        public String toFormattedString() {
            StringBuilder sb = new StringBuilder();
            if (dailyReminder != null && !dailyReminder.isBlank()) {
                sb.append("【每日提醒】").append(dailyReminder).append("\n");
            }
            if (recentActivities != null && !recentActivities.isEmpty()) {
                sb.append("【最近活动】\n");
                for (Activity activity : recentActivities) {
                    sb.append("- ").append(activity.name());
                    if (activity.period() != null && !activity.period().isBlank()) {
                        sb.append("（").append(activity.period()).append("）");
                    }
                    sb.append("\n");
                }
            }
            if (updateLogs != null && !updateLogs.isEmpty()) {
                sb.append("【更新日志】\n");
                for (String log : updateLogs) {
                    sb.append("- ").append(log).append("\n");
                }
            }
            return sb.toString();
        }
    }

    public record Activity(String name, String period) {
    }
}
