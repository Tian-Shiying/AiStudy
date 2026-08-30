package com.example.demo.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户问答历史项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistoryItem {

    /** 唯一ID */
    private String id;

    /** 游戏/助手标识 */
    private String game;

    /** 问题 */
    private String question;

    /** 回答内容 */
    private String answer;

    /** 时间戳 */
    private long timestamp;

    /** 设备ID（匿名用户标识） */
    private String deviceId;
}
