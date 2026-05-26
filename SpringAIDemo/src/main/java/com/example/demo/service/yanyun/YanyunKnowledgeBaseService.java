package com.example.demo.service.yanyun;

import com.example.demo.config.YanyunAssistantConfig;
import com.example.demo.model.yanyun.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 燕云十六声知识库服务
 * 管理结构化数据加载、倒排索引构建、TF-IDF 检索
 */
@Slf4j
@Service
public class YanyunKnowledgeBaseService {

    // ========== 结构化数据存储 ==========
    private final Map<String, MartialArt> martialArtMap = new LinkedHashMap<>();
    private final Map<String, HeartMethod> heartMethodMap = new LinkedHashMap<>();
    private final Map<String, YanyunEquipment> equipmentMap = new LinkedHashMap<>();
    private final Map<String, Skill> skillMap = new LinkedHashMap<>();
    private final Map<String, Dungeon> dungeonMap = new LinkedHashMap<>();
    private final Map<String, Quest> questMap = new LinkedHashMap<>();

    // ========== RAG 索引 ==========
    private final Map<String, YanyunDocument> documentStore = new HashMap<>();
    private final Map<String, List<Posting>> invertedIndex = new HashMap<>();
    private final Map<String, Double> idfCache = new HashMap<>();
    private int totalDocs = 0;

    private static final Pattern CHINESE_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]{2,}");
    private static final Pattern ALNUM_PATTERN = Pattern.compile("[a-zA-Z0-9]{2,}");

    private final Path externalDataDir;
    private final ObjectMapper mapper;

    public YanyunKnowledgeBaseService() {
        this.externalDataDir = Paths.get(System.getProperty("user.dir"), ".data", "yanyun");
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        try {
            Files.createDirectories(externalDataDir);
        } catch (Exception e) {
            log.warn("[YanyunKB] 创建外部数据目录失败: {}", e.getMessage());
        }
    }

    @PostConstruct
    public void init() {
        loadAllData();
        buildIndex();
        log.info("[YanyunKB] 知识库初始化完成: {} 武学, {} 心法, {} 装备, {} 奇术, {} 副本, {} 任务, {} 文档",
                martialArtMap.size(), heartMethodMap.size(), equipmentMap.size(),
                skillMap.size(), dungeonMap.size(), questMap.size(), totalDocs);
    }

    // ========== 数据加载 ==========

    private void loadAllData() {
        loadMartialArts();
        loadHeartMethods();
        loadEquipments();
        loadSkills();
        loadDungeons();
        loadQuests();
    }

    private <T> List<T> loadFromExternalOrClasspath(String filename, TypeReference<List<T>> typeRef) {
        // 优先外部目录
        Path external = externalDataDir.resolve(filename);
        if (Files.exists(external)) {
            try {
                List<T> list = mapper.readValue(external.toFile(), typeRef);
                log.info("[YanyunKB] 从外部目录加载 {}: {} 条", filename, list.size());
                return list;
            } catch (Exception e) {
                log.warn("[YanyunKB] 外部文件加载失败 {}: {}", filename, e.getMessage());
            }
        }
        // 回退 classpath
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("yanyun/" + filename)) {
            if (is != null) {
                List<T> list = mapper.readValue(is, typeRef);
                log.info("[YanyunKB] 从 classpath 加载 {}: {} 条", filename, list.size());
                return list;
            }
        } catch (Exception e) {
            log.warn("[YanyunKB] classpath 加载失败 {}: {}", filename, e.getMessage());
        }
        return new ArrayList<>();
    }

    private void loadMartialArts() {
        List<MartialArt> list = loadFromExternalOrClasspath("martial_arts.json", new TypeReference<>() {});
        list.forEach(a -> martialArtMap.put(a.getName(), a));
    }

    private void loadHeartMethods() {
        List<HeartMethod> list = loadFromExternalOrClasspath("heart_methods.json", new TypeReference<>() {});
        list.forEach(h -> heartMethodMap.put(h.getName(), h));
    }

    private void loadEquipments() {
        List<YanyunEquipment> list = loadFromExternalOrClasspath("equipments.json", new TypeReference<>() {});
        list.forEach(e -> equipmentMap.put(e.getName(), e));
    }

    private void loadSkills() {
        List<Skill> list = loadFromExternalOrClasspath("skills.json", new TypeReference<>() {});
        list.forEach(s -> skillMap.put(s.getName(), s));
    }

    private void loadDungeons() {
        List<Dungeon> list = loadFromExternalOrClasspath("dungeons.json", new TypeReference<>() {});
        list.forEach(d -> dungeonMap.put(d.getName(), d));
    }

    private void loadQuests() {
        List<Quest> list = loadFromExternalOrClasspath("quests.json", new TypeReference<>() {});
        list.forEach(q -> questMap.put(q.getName(), q));
    }

    // ========== 数据持久化 ==========

    public synchronized void saveAllData() {
        saveToFile("martial_arts.json", new ArrayList<>(martialArtMap.values()));
        saveToFile("heart_methods.json", new ArrayList<>(heartMethodMap.values()));
        saveToFile("equipments.json", new ArrayList<>(equipmentMap.values()));
        saveToFile("skills.json", new ArrayList<>(skillMap.values()));
        saveToFile("dungeons.json", new ArrayList<>(dungeonMap.values()));
        saveToFile("quests.json", new ArrayList<>(questMap.values()));
        log.info("[YanyunKB] 所有数据已保存到 {}", externalDataDir);
    }

    private <T> void saveToFile(String filename, List<T> data) {
        try {
            File file = externalDataDir.resolve(filename).toFile();
            mapper.writeValue(file, data);
        } catch (Exception e) {
            log.error("[YanyunKB] 保存失败 {}: {}", filename, e.getMessage());
        }
    }

    // ========== 数据管理 CRUD ==========

    public synchronized void putMartialArt(MartialArt art) {
        martialArtMap.put(art.getName(), art);
    }

    public synchronized void removeMartialArt(String name) {
        martialArtMap.remove(name);
    }

    public synchronized void putHeartMethod(HeartMethod hm) {
        heartMethodMap.put(hm.getName(), hm);
    }

    public synchronized void removeHeartMethod(String name) {
        heartMethodMap.remove(name);
    }

    public synchronized void putEquipment(YanyunEquipment equip) {
        equipmentMap.put(equip.getName(), equip);
    }

    public synchronized void removeEquipment(String name) {
        equipmentMap.remove(name);
    }

    public synchronized void putSkill(Skill skill) {
        skillMap.put(skill.getName(), skill);
    }

    public synchronized void removeSkill(String name) {
        skillMap.remove(name);
    }

    public synchronized void putDungeon(Dungeon dungeon) {
        dungeonMap.put(dungeon.getName(), dungeon);
    }

    public synchronized void removeDungeon(String name) {
        dungeonMap.remove(name);
    }

    public synchronized void putQuest(Quest quest) {
        questMap.put(quest.getName(), quest);
    }

    public synchronized void removeQuest(String name) {
        questMap.remove(name);
    }

    public synchronized void rebuildIndex() {
        buildIndex();
    }

    // ========== 索引构建 ==========

    public synchronized void buildIndex() {
        invertedIndex.clear();
        documentStore.clear();
        idfCache.clear();

        List<YanyunDocument> allDocs = new ArrayList<>();
        martialArtMap.values().forEach(a -> allDocs.add(YanyunDocument.fromMartialArt(a)));
        heartMethodMap.values().forEach(h -> allDocs.add(YanyunDocument.fromHeartMethod(h)));
        equipmentMap.values().forEach(e -> allDocs.add(YanyunDocument.fromEquipment(e)));
        skillMap.values().forEach(s -> allDocs.add(YanyunDocument.fromSkill(s)));
        dungeonMap.values().forEach(d -> allDocs.add(YanyunDocument.fromDungeon(d)));
        questMap.values().forEach(q -> allDocs.add(YanyunDocument.fromQuest(q)));

        totalDocs = allDocs.size();
        if (totalDocs == 0) {
            log.warn("[YanyunKB] 无文档可索引");
            return;
        }

        // 文档频率统计
        Map<String, Integer> docFreq = new HashMap<>();

        for (YanyunDocument doc : allDocs) {
            documentStore.put(doc.getId(), doc);

            Set<String> contentTerms = extractTerms(doc.getContent());
            Set<String> titleTerms = extractTerms(doc.getTitle());

            // 统计文档频率（内容 + 标题各算一次）
            Set<String> allTerms = new HashSet<>();
            allTerms.addAll(contentTerms);
            allTerms.addAll(titleTerms);
            for (String term : allTerms) {
                docFreq.merge(term, 1, Integer::sum);
            }
            // 标题额外加权统计
            for (String term : titleTerms) {
                docFreq.merge(term, 1, Integer::sum);
            }

            // 建立倒排索引：计算 TF
            Map<String, Integer> termCount = new HashMap<>();
            for (String term : contentTerms) {
                termCount.merge(term, 1, Integer::sum);
            }
            for (String term : titleTerms) {
                termCount.merge(term, 3, Integer::sum); // 标题权重 = 3
            }

            int totalTermsInDoc = contentTerms.size() + titleTerms.size() * 3;
            if (totalTermsInDoc == 0) totalTermsInDoc = 1;

            for (Map.Entry<String, Integer> entry : termCount.entrySet()) {
                double tf = (double) entry.getValue() / totalTermsInDoc;
                invertedIndex.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                        .add(new Posting(doc.getId(), tf));
            }
        }

        // 预计算 IDF
        for (Map.Entry<String, Integer> entry : docFreq.entrySet()) {
            double idf = Math.log((double) (totalDocs + 1) / (entry.getValue() + 1)) + 1; // smoothed IDF
            idfCache.put(entry.getKey(), idf);
        }

        log.info("[YanyunKB] 索引构建完成: {} 文档, {} 术语", totalDocs, idfCache.size());
    }

    // ========== 检索 ==========

    /**
     * 基于关键词的 TF-IDF 检索
     */
    public List<SearchResult> search(String query, int topK) {
        if (query == null || query.isBlank() || totalDocs == 0) {
            return Collections.emptyList();
        }

        Set<String> queryTerms = extractTerms(query);
        if (queryTerms.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, Double> scores = new HashMap<>();

        for (String term : queryTerms) {
            List<Posting> postings = invertedIndex.get(term);
            if (postings == null) continue;

            Double idf = idfCache.get(term);
            if (idf == null) continue;

            for (Posting posting : postings) {
                YanyunDocument doc = documentStore.get(posting.docId);
                if (doc == null) continue;
                double score = posting.tf * idf * doc.getWeight();
                scores.merge(posting.docId, score, Double::sum);
            }
        }

        return scores.entrySet().stream()
                .filter(e -> e.getValue() >= YanyunAssistantConfig.MIN_RELEVANCE_SCORE)
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topK)
                .map(e -> new SearchResult(documentStore.get(e.getKey()), e.getValue()))
                .toList();
    }

    /**
     * 提取检索术语（中文 2-4 gram + 英文单词）
     */
    private Set<String> extractTerms(String text) {
        Set<String> terms = new HashSet<>();
        if (text == null || text.isBlank()) return terms;

        String cleaned = text.replaceAll("[【】：、，。！？；\\s\\n\\r]+", "");

        // 中文 2-4 gram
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

        // 英文/数字词
        Matcher am = ALNUM_PATTERN.matcher(cleaned);
        while (am.find()) {
            terms.add(am.group().toLowerCase());
        }

        return terms;
    }

    // ========== 数据访问 ==========

    public Map<String, MartialArt> getMartialArtMap() {
        return Collections.unmodifiableMap(martialArtMap);
    }

    public Map<String, HeartMethod> getHeartMethodMap() {
        return Collections.unmodifiableMap(heartMethodMap);
    }

    public Map<String, YanyunEquipment> getEquipmentMap() {
        return Collections.unmodifiableMap(equipmentMap);
    }

    public Map<String, Skill> getSkillMap() {
        return Collections.unmodifiableMap(skillMap);
    }

    public Map<String, Dungeon> getDungeonMap() {
        return Collections.unmodifiableMap(dungeonMap);
    }

    public Map<String, Quest> getQuestMap() {
        return Collections.unmodifiableMap(questMap);
    }

    public int getTotalDocs() {
        return totalDocs;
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
        private final YanyunDocument document;
        private final double score;
    }
}
