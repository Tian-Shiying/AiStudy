package com.example.demo.service.yanyun;

import com.example.demo.config.YanyunAssistantConfig;
import com.example.demo.model.common.KnowledgeDocument;
import com.example.demo.model.yanyun.*;
import com.example.demo.service.common.GameDataProvider;
import com.example.demo.service.common.TfidfIndexEngine;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 燕云十六声知识库服务
 * 管理结构化数据加载、倒排索引构建、TF-IDF 检索
 * 底层索引基于通用 TfidfIndexEngine
 */
@Slf4j
@Service
public class YanyunKnowledgeBaseService implements GameDataProvider {

    private static final String GAME_KEY = "yanyun";

    // ========== 结构化数据存储 ==========
    private final Map<String, MartialArt> martialArtMap = new LinkedHashMap<>();
    private final Map<String, HeartMethod> heartMethodMap = new LinkedHashMap<>();
    private final Map<String, YanyunEquipment> equipmentMap = new LinkedHashMap<>();
    private final Map<String, Skill> skillMap = new LinkedHashMap<>();
    private final Map<String, Dungeon> dungeonMap = new LinkedHashMap<>();
    private final Map<String, Quest> questMap = new LinkedHashMap<>();

    // ========== RAG 索引 ==========
    private final TfidfIndexEngine indexEngine = new TfidfIndexEngine(3.0, YanyunAssistantConfig.MIN_RELEVANCE_SCORE);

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
                skillMap.size(), dungeonMap.size(), questMap.size(), indexEngine.getTotalDocs());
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

    @Override
    public String getGameKey() {
        return GAME_KEY;
    }

    @Override
    public String getGameName() {
        return "燕云十六声";
    }

    @Override
    public List<Map<String, Object>> listCategories() {
        return List.of(
                Map.of("key", "martialArts", "name", "武学", "count", martialArtMap.size(),
                        "icon", "⚔️", "fields", List.of("name", "weaponType", "faction", "difficulty", "suitFor")),
                Map.of("key", "heartMethods", "name", "心法", "count", heartMethodMap.size(),
                        "icon", "📿", "fields", List.of("name", "type", "rarity")),
                Map.of("key", "equipments", "name", "装备", "count", equipmentMap.size(),
                        "icon", "🛡️", "fields", List.of("name", "slot", "rarity", "setName")),
                Map.of("key", "skills", "name", "奇术", "count", skillMap.size(),
                        "icon", "🔮", "fields", List.of("name", "type", "category")),
                Map.of("key", "dungeons", "name", "副本", "count", dungeonMap.size(),
                        "icon", "🏰", "fields", List.of("name", "type", "difficulty")),
                Map.of("key", "quests", "name", "任务", "count", questMap.size(),
                        "icon", "📜", "fields", List.of("name", "type", "location"))
        );
    }

    public synchronized void saveAllData() {
        saveToFile("martial_arts.json", new ArrayList<>(martialArtMap.values()));
        saveToFile("heart_methods.json", new ArrayList<>(heartMethodMap.values()));
        saveToFile("equipments.json", new ArrayList<>(equipmentMap.values()));
        saveToFile("skills.json", new ArrayList<>(skillMap.values()));
        saveToFile("dungeons.json", new ArrayList<>(dungeonMap.values()));
        saveToFile("quests.json", new ArrayList<>(questMap.values()));
        log.info("[YanyunKB] 所有数据已保存到 {}", externalDataDir);
    }

    @Override
    public void persistAllData() {
        saveAllData();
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

    // ========== GameDataProvider 实现 ==========

    @Override
    public List<?> listItems(String category) {
        return switch (category) {
            case "martialArts" -> new ArrayList<>(martialArtMap.values());
            case "heartMethods" -> new ArrayList<>(heartMethodMap.values());
            case "equipments" -> new ArrayList<>(equipmentMap.values());
            case "skills" -> new ArrayList<>(skillMap.values());
            case "dungeons" -> new ArrayList<>(dungeonMap.values());
            case "quests" -> new ArrayList<>(questMap.values());
            default -> Collections.emptyList();
        };
    }

    @Override
    public Optional<?> getItem(String category, String name) {
        return switch (category) {
            case "martialArts" -> Optional.ofNullable(martialArtMap.get(name));
            case "heartMethods" -> Optional.ofNullable(heartMethodMap.get(name));
            case "equipments" -> Optional.ofNullable(equipmentMap.get(name));
            case "skills" -> Optional.ofNullable(skillMap.get(name));
            case "dungeons" -> Optional.ofNullable(dungeonMap.get(name));
            case "quests" -> Optional.ofNullable(questMap.get(name));
            default -> Optional.empty();
        };
    }

    @Override
    public boolean saveItem(String category, Map<String, Object> data) {
        try {
            switch (category) {
                case "martialArts" -> {
                    MartialArt obj = mapper.convertValue(data, MartialArt.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putMartialArt(obj);
                }
                case "heartMethods" -> {
                    HeartMethod obj = mapper.convertValue(data, HeartMethod.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putHeartMethod(obj);
                }
                case "equipments" -> {
                    YanyunEquipment obj = mapper.convertValue(data, YanyunEquipment.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putEquipment(obj);
                }
                case "skills" -> {
                    Skill obj = mapper.convertValue(data, Skill.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putSkill(obj);
                }
                case "dungeons" -> {
                    Dungeon obj = mapper.convertValue(data, Dungeon.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putDungeon(obj);
                }
                case "quests" -> {
                    Quest obj = mapper.convertValue(data, Quest.class);
                    if (obj.getName() == null || obj.getName().isBlank()) return false;
                    putQuest(obj);
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            log.error("[YanyunKB] 保存失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteItem(String category, String name) {
        return switch (category) {
            case "martialArts" -> { removeMartialArt(name); yield true; }
            case "heartMethods" -> { removeHeartMethod(name); yield true; }
            case "equipments" -> { removeEquipment(name); yield true; }
            case "skills" -> { removeSkill(name); yield true; }
            case "dungeons" -> { removeDungeon(name); yield true; }
            case "quests" -> { removeQuest(name); yield true; }
            default -> false;
        };
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean importItems(String category, String json) {
        try {
            switch (category) {
                case "martialArts" -> {
                    List<MartialArt> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putMartialArt);
                }
                case "heartMethods" -> {
                    List<HeartMethod> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putHeartMethod);
                }
                case "equipments" -> {
                    List<YanyunEquipment> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putEquipment);
                }
                case "skills" -> {
                    List<Skill> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putSkill);
                }
                case "dungeons" -> {
                    List<Dungeon> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putDungeon);
                }
                case "quests" -> {
                    List<Quest> list = mapper.readValue(json, new TypeReference<>() {});
                    list.forEach(this::putQuest);
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            log.error("[YanyunKB] 导入失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String exportItems(String category) {
        try {
            List<?> items = listItems(category);
            return mapper.writeValueAsString(items);
        } catch (Exception e) {
            log.error("[YanyunKB] 导出失败: {}", e.getMessage());
            return "[]";
        }
    }

    // ========== 索引构建 ==========

    public synchronized void buildIndex() {
        List<YanyunDocument> allDocs = new ArrayList<>();
        martialArtMap.values().forEach(a -> allDocs.add(YanyunDocument.fromMartialArt(a)));
        heartMethodMap.values().forEach(h -> allDocs.add(YanyunDocument.fromHeartMethod(h)));
        equipmentMap.values().forEach(e -> allDocs.add(YanyunDocument.fromEquipment(e)));
        skillMap.values().forEach(s -> allDocs.add(YanyunDocument.fromSkill(s)));
        dungeonMap.values().forEach(d -> allDocs.add(YanyunDocument.fromDungeon(d)));
        questMap.values().forEach(q -> allDocs.add(YanyunDocument.fromQuest(q)));

        List<KnowledgeDocument> knowledgeDocs = allDocs.stream()
                .map(this::toKnowledgeDocument)
                .toList();
        indexEngine.buildIndex(knowledgeDocs);
    }

    private KnowledgeDocument toKnowledgeDocument(YanyunDocument doc) {
        return KnowledgeDocument.builder()
                .id(doc.getId())
                .game(GAME_KEY)
                .category(doc.getCategory())
                .title(doc.getTitle())
                .content(doc.getContent())
                .metadata(doc.getMetadata())
                .weight(doc.getWeight())
                .build();
    }

    private YanyunDocument fromKnowledgeDocument(KnowledgeDocument doc) {
        return YanyunDocument.builder()
                .id(doc.getId())
                .category(doc.getCategory())
                .title(doc.getTitle())
                .content(doc.getContent())
                .metadata(doc.getMetadata())
                .weight(doc.getWeight())
                .build();
    }

    // ========== 检索 ==========

    /**
     * 基于关键词的 TF-IDF 检索
     */
    public List<SearchResult> search(String query, int topK) {
        List<TfidfIndexEngine.SearchResult> results = indexEngine.search(query, GAME_KEY, topK);
        return results.stream()
                .map(r -> new SearchResult(fromKnowledgeDocument(r.getDocument()), r.getScore()))
                .toList();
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
        return indexEngine.getTotalDocs();
    }

    // ========== 内部类 ==========

    @Getter
    @AllArgsConstructor
    public static class SearchResult {
        private final YanyunDocument document;
        private final double score;
    }
}
