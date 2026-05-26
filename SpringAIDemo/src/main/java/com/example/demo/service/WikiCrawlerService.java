package com.example.demo.service;

import java.util.List;

/**
 * Wiki 内容抓取服务接口
 */
public interface WikiCrawlerService {

    /**
     * 获取缓存的 WIKI 信息（若过期则自动抓取）
     */
    WikiInfo fetchWikiInfo();

    /**
     * 强制刷新 WIKI 信息
     */
    WikiInfo refreshWikiInfo();

    /**
     * WIKI 信息数据载体
     */
    record WikiInfo(
            String dailyReminder,
            List<Activity> recentActivities,
            List<String> updateLogs,
            long fetchTime
    ) {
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

    record Activity(String name, String period) {
    }
}
