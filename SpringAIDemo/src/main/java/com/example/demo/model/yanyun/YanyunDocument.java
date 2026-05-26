package com.example.demo.model.yanyun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * RAG 检索文档块
 * 用于知识库索引和检索增强生成
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YanyunDocument {

    /** 唯一标识，如 "martial-九曲惊神枪" */
    private String id;

    /** 文档标题 */
    private String title;

    /** 文档分类：武学、心法、装备、攻略 */
    private String category;

    /** 完整文本内容（用于检索和上下文注入） */
    private String content;

    /** 元数据 */
    private Map<String, String> metadata;

    /** 文档权重（标题匹配时提升） */
    @Builder.Default
    private double weight = 1.0;

    /**
     * 从武学创建文档
     */
    public static YanyunDocument fromMartialArt(MartialArt art) {
        return YanyunDocument.builder()
                .id("martial-" + art.getName())
                .title(art.getName())
                .category("武学")
                .content(art.toDocumentText())
                .metadata(Map.of(
                        "weaponType", art.getWeaponType() != null ? art.getWeaponType() : "",
                        "faction", art.getFaction() != null ? art.getFaction() : "",
                        "difficulty", art.getDifficulty() != null ? art.getDifficulty() : ""
                ))
                .weight(1.0)
                .build();
    }

    /**
     * 从心法创建文档
     */
    public static YanyunDocument fromHeartMethod(HeartMethod hm) {
        return YanyunDocument.builder()
                .id("heart-" + hm.getName())
                .title(hm.getName())
                .category("心法")
                .content(hm.toDocumentText())
                .metadata(Map.of(
                        "type", hm.getType() != null ? hm.getType() : "",
                        "rarity", hm.getRarity() != null ? hm.getRarity() : ""
                ))
                .weight(1.0)
                .build();
    }

    /**
     * 从装备创建文档
     */
    public static YanyunDocument fromEquipment(YanyunEquipment eq) {
        return YanyunDocument.builder()
                .id("equip-" + eq.getName())
                .title(eq.getName())
                .category("装备")
                .content(eq.toDocumentText())
                .metadata(Map.of(
                        "slot", eq.getSlot() != null ? eq.getSlot() : "",
                        "rarity", eq.getRarity() != null ? eq.getRarity() : "",
                        "setName", eq.getSetName() != null ? eq.getSetName() : ""
                ))
                .weight(1.0)
                .build();
    }

    /**
     * 从奇术创建文档
     */
    public static YanyunDocument fromSkill(Skill skill) {
        return YanyunDocument.builder()
                .id("skill-" + skill.getName())
                .title(skill.getName())
                .category("奇术")
                .content(skill.toDocumentText())
                .metadata(Map.of(
                        "type", skill.getType() != null ? skill.getType() : "",
                        "category", skill.getCategory() != null ? skill.getCategory() : ""
                ))
                .weight(1.0)
                .build();
    }

    /**
     * 从副本创建文档
     */
    public static YanyunDocument fromDungeon(Dungeon dungeon) {
        return YanyunDocument.builder()
                .id("dungeon-" + dungeon.getName())
                .title(dungeon.getName())
                .category("副本")
                .content(dungeon.toDocumentText())
                .metadata(Map.of(
                        "type", dungeon.getType() != null ? dungeon.getType() : "",
                        "difficulty", dungeon.getDifficulty() != null ? dungeon.getDifficulty() : ""
                ))
                .weight(1.0)
                .build();
    }

    /**
     * 从任务创建文档
     */
    public static YanyunDocument fromQuest(Quest quest) {
        return YanyunDocument.builder()
                .id("quest-" + quest.getName())
                .title(quest.getName())
                .category("任务")
                .content(quest.toDocumentText())
                .metadata(Map.of(
                        "type", quest.getType() != null ? quest.getType() : "",
                        "location", quest.getLocation() != null ? quest.getLocation() : ""
                ))
                .weight(1.0)
                .build();
    }
}
