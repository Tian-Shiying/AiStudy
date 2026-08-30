package com.example.demo.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户反馈项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackItem {

    /** 唯一ID */
    private String id;

    /** 设备ID（匿名用户标识） */
    private String deviceId;

    /** 反馈类型：like / dislike / report / suggestion 等 */
    private String type;

    /** 反馈内容 */
    private String content;

    /** 关联对象ID（如收藏ID、历史ID） */
    private String relatedId;

    /** 反馈时间戳 */
    private long timestamp;
}
