package com.example.demo.service.impl;

import com.example.demo.service.WikiCrawlerService;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BWIKI 内容抓取服务实现
 * 使用 Jsoup 解析碧蓝航线 biligame wiki 首页
 */
@Slf4j
@Service
public class WikiCrawlerServiceImpl implements WikiCrawlerService {
    private static final String WIKI_URL = "https://wiki.biligame.com/blhx/首页";
    private static final Pattern ACTIVITY_PATTERN = Pattern.compile(
            "「([^」]+)」\\s*([0-9]{2}\\.[0-9]{2}-[0-9]{2}\\.[0-9]{2})?");
    private static final int MAX_UPDATE_LOGS = 10;
    private static final int MAX_DAILY_REMINDER_LENGTH = 100;

    private final RestTemplate restTemplate;
    private final LoadingCache<String, WikiInfo> cache;

    public WikiCrawlerServiceImpl() {
        this.restTemplate = new RestTemplate();
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build(key -> doFetch());
    }

    @Override
    public WikiInfo fetchWikiInfo() {
        return cache.get("wiki");
    }

    @Override
    public WikiInfo refreshWikiInfo() {
        cache.invalidate("wiki");
        return cache.get("wiki");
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
            log.info("[Wiki-Crawl] WIKI 数据解析成功, 耗时: {}ms, 活动数: {}, 更新日志数: {}", 
                    duration, activities.size(), updateLogs.size());
            return new WikiInfo(dailyReminder, activities, updateLogs, System.currentTimeMillis());
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[Wiki-Crawl] 抓取 WIKI 失败, 耗时: {}ms, 错误: {}", duration, e.getMessage(), e);
            return emptyWikiInfo();
        }
    }

    /**
     * 解析每日副本提醒
     */
    private String parseDailyReminder(Document doc) {
        // 策略1：在活动日历表格中查找包含"今天是"的短文本
        Element eventTable = doc.selectFirst("table.eventCalendar");
        if (eventTable != null) {
            for (Element font : eventTable.select("font[color=red]")) {
                String text = font.text().trim();
                if (text.contains("今天是") && text.length() < 50) {
                    return text;
                }
            }
        }

        // 策略2：在 wikitable 中查找
        Element wikiTable = doc.selectFirst("table.wikitable");
        if (wikiTable != null) {
            for (Element font : wikiTable.select("font[color=red]")) {
                String text = font.text().trim();
                if (text.contains("今天是") && text.length() < 50) {
                    return text;
                }
            }
        }

        // 策略3：在整个页面中查找包含"今天是"的 font[color=red]
        for (Element font : doc.select("font[color=red]")) {
            String text = font.text().trim();
            if (text.contains("今天是") && text.length() < 50) {
                return text;
            }
        }

        // 策略4：文本提取兜底
        String text = doc.body().text();
        int idx = text.indexOf("今天是");
        if (idx >= 0) {
            int end = text.indexOf("哦", idx);
            if (end < 0) end = text.indexOf("。", idx);
            if (end < 0) end = text.indexOf('\n', idx);
            if (end < 0) {
                end = Math.min(idx + MAX_DAILY_REMINDER_LENGTH, text.length());
            }
            return text.substring(idx, end + 1).trim();
        }

        return "";
    }

    /**
     * 解析最近活动
     */
    private List<Activity> parseActivities(Document doc) {
        Set<Activity> activities = new LinkedHashSet<>();

        // 策略1：查找包含"最近活动"的区域
        Elements cells = doc.select("td:contains(最近活动), th:contains(最近活动)");
        for (Element cell : cells) {
            Element container = cell.closest("table");
            if (container == null) {
                container = cell.parent();
            }
            extractActivitiesFromText(container.text(), activities);
        }

        // 策略2：若未找到，在整个页面文本中搜索
        if (activities.isEmpty()) {
            extractActivitiesFromText(doc.body().text(), activities);
        }

        return new ArrayList<>(activities);
    }

    /**
     * 从文本中提取活动信息
     */
    private void extractActivitiesFromText(String text, Set<Activity> activities) {
        Matcher matcher = ACTIVITY_PATTERN.matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1);
            String period = matcher.group(2) != null ? matcher.group(2) : "";
            activities.add(new Activity(name, period));
        }
    }

    /**
     * 解析更新日志
     */
    private List<String> parseUpdateLogs(Document doc) {
        List<String> logs = new ArrayList<>();

        Elements headers = doc.select("h2, h3, h4");
        for (Element header : headers) {
            if (header.text().contains("更新日志")) {
                Element sibling = header.nextElementSibling();
                while (sibling != null && !sibling.tagName().matches("h[1-6]")) {
                    if (sibling.tagName().equals("ul") || sibling.tagName().equals("ol")) {
                        addLogItems(sibling.select("li"), logs);
                    }
                    sibling = sibling.nextElementSibling();
                }
                break;
            }
        }

        return logs;
    }

    /**
     * 添加日志条目
     */
    private void addLogItems(Elements items, List<String> logs) {
        for (Element li : items) {
            String text = li.text().trim();
            if (!text.isEmpty() && !logs.contains(text) && logs.size() < MAX_UPDATE_LOGS) {
                logs.add(text);
            }
        }
    }

    private WikiInfo emptyWikiInfo() {
        return new WikiInfo("", Collections.emptyList(), Collections.emptyList(), System.currentTimeMillis());
    }
}
