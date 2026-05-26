package com.example.demo.service;

import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * RPG 游戏智能助手服务接口
 * 
 * @author Lenovo
 */
public interface GameAssistantService {
    
    /**
     * 攻略问答 - 同步调用
     * 
     * @param gameName 游戏名称
     * @param question 玩家问题
     * @return AI 生成的攻略回答
     */
    String askGameGuide(String gameName, String question);
    
    /**
     * 攻略问答 - 流式响应
     * 
     * @param gameName 游戏名称
     * @param question 玩家问题
     * @return 流式响应
     */
    Flux<ChatResponse> askGameGuideStream(String gameName, String question);
    
    /**
     * 对话生成 - 同步调用
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return AI 生成的 NPC 对话
     */
    String generateGameDialogue(String scenario, String style, String input);
    
    /**
     * 对话生成 - 流式响应
     * 
     * @param scenario 场景类型
     * @param style 对话风格
     * @param input 玩家输入
     * @return 流式响应
     */
    Flux<ChatResponse> generateGameDialogueStream(String scenario, String style, String input);
    
    /**
     * 装备推荐
     * 
     * @param gameName 游戏名称
     * @param profession 职业/角色
     * @param level 等级/阶段
     * @param budget 预算/稀有度
     * @param specialNeeds 特殊需求
     * @return 装备推荐方案
     */
    String recommendEquipment(String gameName, String profession, String level, String budget, String specialNeeds);
    
    /**
     * 角色Build构建建议
     * 
     * @param gameName 游戏名称
     * @param profession 职业/流派
     * @param playstyle 玩法定位
     * @param difficulty 难度偏好
     * @return Build构建方案
     */
    String suggestBuild(String gameName, String profession, String playstyle, String difficulty);
    
    /**
     * 副本攻略
     * 
     * @param gameName 游戏名称
     * @param dungeonName 副本名称
     * @param teamComp 队伍配置
     * @param difficulty 难度等级
     * @return 副本详细攻略
     */
    String getDungeonGuide(String gameName, String dungeonName, String teamComp, String difficulty);
    
    /**
     * 新手引导
     * 
     * @param gameName 游戏名称
     * @param playerBackground 玩家背景
     * @param focusArea 关注重点
     * @return 新手入门指南
     */
    String getBeginnerGuide(String gameName, String playerBackground, String focusArea);
}
