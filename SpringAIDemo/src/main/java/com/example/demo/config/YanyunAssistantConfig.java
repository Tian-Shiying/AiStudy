package com.example.demo.config;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 燕云十六声攻略助手配置
 * 定义提示词模板、分类枚举等
 */
public class YanyunAssistantConfig {

    /**
     * RAG 攻略问答提示词模板
     * 参数1: 检索到的相关资料
     * 参数2: 对话上下文
     * 参数3: 玩家问题
     */
    public static final String RAG_GUIDE_TEMPLATE = """
        你是一位燕云十六声资深攻略专家，精通武学搭配、心法选择、装备构建、副本打法、奇遇探索等所有内容。
        请基于以下检索到的资料和对话上下文为玩家提供详细准确的攻略指导。

        【检索到的相关资料】
        %s

        【对话上下文】
        %s

        【玩家问题】
        %s

        【回答要求】
        1. 优先基于检索资料回答，确保准确性；资料不足时结合你的知识补充
        2. 结合对话上下文理解玩家意图，保持回答的连续性和一致性
        3. 武学/心法/装备推荐时说明理由、搭配逻辑和获取途径
        4. 副本攻略需说明机制、阶段要点和应对方法
        5. 如果你不确定或不知道答案，请诚实说明，不要编造信息
        6. 使用中文回答，语言亲切友好，符合燕云十六声玩家社区交流风格
        7. 适当使用游戏术语（如"调律"、"叠音"、"心力"等），但要确保解释清楚

        【注意事项】
        - 燕云十六声有 PC 和移动端，若涉及操作差异请说明
        - 攻略可能随游戏版本更新而变化，请提醒玩家注意版本
        - 可以提供一些额外的小贴士或建议
        """;

    /**
     * 无检索资料时的 fallback 提示词模板
     * 参数1: 对话上下文
     * 参数2: 玩家问题
     */
    public static final String DIRECT_GUIDE_TEMPLATE = """
        你是一位燕云十六声资深攻略专家。

        【对话上下文】
        %s

        【玩家问题】
        %s

        【回答要求】
        1. 回答准确、详细、条理清晰
        2. 结合对话上下文理解玩家意图，保持回答的连续性和一致性
        3. 如果你不确定或不知道答案，请诚实说明，不要编造信息
        4. 使用中文回答，语言亲切友好
        """;

    /**
     * 最大检索文档数
     */
    public static final int MAX_RETRIEVAL_DOCS = 5;

    /**
     * 最小相关性阈值（TF-IDF 得分）
     */
    public static final double MIN_RELEVANCE_SCORE = 0.1;

    /**
     * 武器类型枚举
     */
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter
    public enum WeaponType {
        SPEAR("枪", "长兵器，攻守兼备"),
        SWORD("剑", "灵动迅捷，招式华丽"),
        DUAL_BLADE("双刀", "攻速快，爆发高"),
        UMBRELLA("伞", "攻守一体，兼具治疗"),
        ROPE_DART("绳镖", "中距离，控制强"),
        LONG_BLADE("陌刀", "重兵器，范围伤害"),
        FAN("扇子", "远程输出，机动灵活"),
        FIST("拳", "近战肉搏，连击流畅");

        private final String displayName;
        private final String description;

        public static WeaponType fromDisplayName(String name) {
            for (WeaponType type : values()) {
                if (type.displayName.equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }

    /**
     * 心法类型枚举
     */
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter
    public enum HeartMethodType {
        OFFENSE("进攻", "提升输出能力"),
        DEFENSE("防御", "提升生存能力"),
        SUPPORT("辅助", "治疗或增益队友"),
        GENERAL("通用", "适用于多种场景");

        private final String displayName;
        private final String description;

        public static HeartMethodType fromDisplayName(String name) {
            for (HeartMethodType type : values()) {
                if (type.displayName.equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }

    /**
     * 装备部位枚举
     */
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter
    public enum EquipmentSlot {
        WEAPON("武器"),
        HEAD("头饰"),
        CHEST("上衣"),
        WRIST("护腕"),
        BELT("腰带"),
        LEGS("下装"),
        BOOTS("靴子"),
        ACCESSORY("饰品");

        private final String displayName;

        public static EquipmentSlot fromDisplayName(String name) {
            for (EquipmentSlot slot : values()) {
                if (slot.displayName.equals(name)) {
                    return slot;
                }
            }
            return null;
        }
    }
}
