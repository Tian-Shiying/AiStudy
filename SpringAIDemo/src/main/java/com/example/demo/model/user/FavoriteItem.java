package com.example.demo.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户收藏项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteItem {

    /** 唯一ID */
    private String id;

    /** 收藏类型：build / team / equipment / answer / compare 等 */
    private String type;

    /** 标题 */
    private String title;

    /** 收藏内容（JSON字符串或纯文本） */
    private String content;

    /** 来源游戏：yanyun / azur-lane / wuthering / game / common */
    private String sourceGame;

    /** 关联角色/舰船/代理人名称（可选） */
    private String relatedName;

    /** 标签列表（可选），例如 ["Build", "燕云", "PVE"] */
    private List<String> tags;

    /** 创建时间 */
    private long createTime;

    /** 设备ID（匿名用户标识） */
    private String deviceId;
}
