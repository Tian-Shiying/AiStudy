package com.example.demo.model.wiki;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 装备推荐结果
 */
@Data
@Builder
public class EquipmentRecommendation {

    /** 目标舰船 */
    private ShipInfo targetShip;

    /** 推荐主炮 */
    private List<EquipmentInfo> mainGuns;

    /** 推荐鱼雷/副炮 */
    private List<EquipmentInfo> secondaryWeapons;

    /** 推荐防空炮 */
    private List<EquipmentInfo> antiAirGuns;

    /** 推荐飞机 */
    private List<EquipmentInfo> aircrafts;

    /** 推荐设备 */
    private List<EquipmentInfo> devices;

    /** 推荐思路 */
    private String strategy;
}
