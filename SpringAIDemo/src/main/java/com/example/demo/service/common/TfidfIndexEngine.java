package com.example.demo.service.common;

import com.example.demo.model.common.KnowledgeDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通用 TF-IDF 索引引擎
 * 支持多游戏、多分类知识库的统一索引与检索
 */
@Slf4j
public class TfidfIndexEngine {

    private static final Pattern CHINESE_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]{2,}");
    private static final Pattern ALNUM_PATTERN = Pattern.compile("[a-zA-Z0-9]{2,}");
    private static final Pattern CLEAN_PATTERN = Pattern.compile("[【】：、，。！？；\\s\\n\\r]+");

    private final Map<String, KnowledgeDocument> documentStore = new HashMap<>();
    private final Map<String, List<Posting>> invertedIndex = new HashMap<>();
    private final Map<String, Double> idfCache = new HashMap<>();
    private int totalDocs = 0;

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final double titleWeight;
    private final double minRelevanceScore;

    public TfidfIndexEngine() {
        this(3.0, 0.05);
    }

    public TfidfIndexEngine(double titleWeight, double minRelevanceScore) {
        this.titleWeight = titleWeight;
        this.minRelevanceScore = minRelevanceScore;
    }

    /**
     * 使用文档列表重建索引
     */
    public void buildIndex(Collection<KnowledgeDocument> documents) {
        lock.writeLock().lock();
        try {
            documentStore.clear();
            invertedIndex.clear();
            idfCache.clear();

            if (documents == null || documents.isEmpty()) {
                totalDocs = 0;
                log.warn("[TfidfEngine] 无文档可索引");
                return;
            }

            Map<String, Integer> docFreq = new HashMap<>();

            for (KnowledgeDocument doc : documents) {
                if (doc == null || doc.getId() == null) {
                    continue;
                }
                documentStore.put(doc.getId(), doc);

                Set<String> contentTerms = extractTerms(doc.toSearchableText());
                Set<String> titleTerms = extractTerms(doc.getTitle());

                // 文档频率统计：标题额外加权
                Set<String> allTerms = new HashSet<>(contentTerms);
                allTerms.addAll(titleTerms);
                for (String term : allTerms) {
                    docFreq.merge(term, 1, Integer::sum);
                }
                for (String term : titleTerms) {
                    docFreq.merge(term, 1, Integer::sum);
                }

                // 词频统计
                Map<String, Integer> termCount = new HashMap<>();
                for (String term : contentTerms) {
                    termCount.merge(term, 1, Integer::sum);
                }
                for (String term : titleTerms) {
                    termCount.merge(term, (int) titleWeight, Integer::sum);
                }

                int totalTermsInDoc = contentTerms.size() + (int) (titleTerms.size() * titleWeight);
                if (totalTermsInDoc == 0) totalTermsInDoc = 1;

                // 建立倒排索引
                for (Map.Entry<String, Integer> entry : termCount.entrySet()) {
                    double tf = (double) entry.getValue() / totalTermsInDoc;
                    invertedIndex.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                            .add(new Posting(doc.getId(), tf));
                }
            }

            totalDocs = documentStore.size();

            // 预计算 IDF（平滑）
            for (Map.Entry<String, Integer> entry : docFreq.entrySet()) {
                double idf = Math.log((double) (totalDocs + 1) / (entry.getValue() + 1)) + 1;
                idfCache.put(entry.getKey(), idf);
            }

            log.info("[TfidfEngine] 索引构建完成: {} 文档, {} 术语", totalDocs, idfCache.size());
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 检索文档
     */
    public List<SearchResult> search(String query, int topK) {
        return search(query, null, topK);
    }

    /**
     * 检索文档，支持游戏过滤
     */
    public List<SearchResult> search(String query, String gameFilter, int topK) {
        return searchWithFilter(query, doc -> gameFilter == null || gameFilter.isBlank()
                || (doc.getGame() != null && doc.getGame().equals(gameFilter)), topK);
    }

    /**
     * 检索文档，支持自定义过滤条件
     */
    public List<SearchResult> searchWithFilter(String query, Predicate<KnowledgeDocument> filter, int topK) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }

        Set<String> queryTerms = extractTerms(query);
        if (queryTerms.isEmpty()) {
            return Collections.emptyList();
        }

        lock.readLock().lock();
        try {
            if (totalDocs == 0) {
                return Collections.emptyList();
            }

            Map<String, Double> scores = new HashMap<>();

            for (String term : queryTerms) {
                List<Posting> postings = invertedIndex.get(term);
                if (postings == null) continue;

                Double idf = idfCache.get(term);
                if (idf == null) continue;

                for (Posting posting : postings) {
                    KnowledgeDocument doc = documentStore.get(posting.docId);
                    if (doc == null) continue;
                    if (filter != null && !filter.test(doc)) continue;

                    double score = posting.tf * idf * doc.getWeight();
                    scores.merge(posting.docId, score, Double::sum);
                }
            }

            return scores.entrySet().stream()
                    .filter(e -> e.getValue() >= minRelevanceScore)
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .limit(topK)
                    .map(e -> new SearchResult(documentStore.get(e.getKey()), e.getValue()))
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 将检索结果组装为 Prompt 上下文文本
     */
    public String retrieveContext(String query, String gameFilter, int topK) {
        List<SearchResult> results = search(query, gameFilter, topK);
        if (results.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== 以下是知识库中与问题相关的资料 ===\n\n");
        for (int i = 0; i < results.size(); i++) {
            SearchResult sr = results.get(i);
            sb.append("--- 资料 ").append(i + 1)
              .append(" [相关度:").append(String.format("%.3f", sr.getScore())).append("] ---\n");
            sb.append(sr.getDocument().toContextText()).append("\n");
        }
        return sb.toString();
    }

    /**
     * 提取检索术语（中文 2-4 gram + 英文/数字词）
     */
    public Set<String> extractTerms(String text) {
        Set<String> terms = new HashSet<>();
        if (text == null || text.isBlank()) return terms;

        String cleaned = CLEAN_PATTERN.matcher(text).replaceAll("");

        Matcher cm = CHINESE_PATTERN.matcher(cleaned);
        while (cm.find()) {
            String ch = cm.group();
            int maxLen = Math.min(4, ch.length());
            for (int len = 2; len <= maxLen; len++) {
                for (int i = 0; i <= ch.length() - len; i++) {
                    terms.add(ch.substring(i, i + len));
                }
            }
        }

        Matcher am = ALNUM_PATTERN.matcher(cleaned);
        while (am.find()) {
            terms.add(am.group().toLowerCase());
        }

        return terms;
    }

    public int getTotalDocs() {
        lock.readLock().lock();
        try {
            return totalDocs;
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean isEmpty() {
        return getTotalDocs() == 0;
    }

    // ========== 内部类 ==========

    @Data
    @AllArgsConstructor
    public static class Posting {
        private String docId;
        private double tf;
    }

    @Getter
    @AllArgsConstructor
    public static class SearchResult {
        private final KnowledgeDocument document;
        private final double score;
    }
}
