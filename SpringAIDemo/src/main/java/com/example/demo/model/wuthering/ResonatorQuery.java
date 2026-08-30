package com.example.demo.model.wuthering;

import lombok.Data;

/**
 * 鸣潮角色查询筛选 DTO
 */
@Data
public class ResonatorQuery {

    private String keyword;
    private Element element;
    private WeaponType weaponType;
    private Role role;
    private Integer rarity;
    private Boolean limited;
    private String sortBy = "rarity";
}
