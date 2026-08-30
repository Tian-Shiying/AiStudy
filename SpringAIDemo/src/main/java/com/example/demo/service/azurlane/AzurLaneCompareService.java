package com.example.demo.service.azurlane;

import com.example.demo.model.wiki.*;
import com.example.demo.service.wiki.ShipDatabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 舰船对比器服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AzurLaneCompareService {

    private final ShipDatabaseService shipDb;

    public ShipComparison compare(String leftName, String rightName) {
        Optional<ShipInfo> leftOpt = shipDb.findByName(leftName);
        Optional<ShipInfo> rightOpt = shipDb.findByName(rightName);

        if (leftOpt.isEmpty() || rightOpt.isEmpty()) {
            return null;
        }

        ShipInfo left = leftOpt.get();
        ShipInfo right = rightOpt.get();

        List<String> leftAdvantages = new ArrayList<>();
        List<String> rightAdvantages = new ArrayList<>();

        // 稀有度对比
        String rarityVerdict;
        if (left.getRarity().getTier() > right.getRarity().getTier()) {
            rarityVerdict = left.getName() + " 稀有度更高（" + left.getRarity().getDisplayName() + " vs " + right.getRarity().getDisplayName() + "）";
            leftAdvantages.add("稀有度更高");
        } else if (left.getRarity().getTier() < right.getRarity().getTier()) {
            rarityVerdict = right.getName() + " 稀有度更高（" + right.getRarity().getDisplayName() + " vs " + left.getRarity().getDisplayName() + "）";
            rightAdvantages.add("稀有度更高");
        } else {
            rarityVerdict = "两船稀有度相同（" + left.getRarity().getDisplayName() + "）";
        }

        // 舰种对比
        String typeVerdict;
        if (left.getType() == right.getType()) {
            typeVerdict = "两船舰种相同（" + left.getType().getDisplayName() + "）";
        } else {
            typeVerdict = left.getName() + " 为 " + left.getType().getDisplayName()
                    + "，" + right.getName() + " 为 " + right.getType().getDisplayName();
        }

        // 定位对比
        String roleVerdict;
        if (left.getRole().equals(right.getRole())) {
            roleVerdict = "两船定位相同（" + left.getRole() + "）";
        } else {
            roleVerdict = left.getName() + "：" + left.getRole() + "；" + right.getName() + "：" + right.getRole();
        }

        // 获取方式对比
        String obtainVerdict;
        boolean leftBuildable = left.getObtainMethod().contains("建造");
        boolean rightBuildable = right.getObtainMethod().contains("建造");
        if (leftBuildable && !rightBuildable) {
            obtainVerdict = left.getName() + "可通过建造获取，更容易入手";
            leftAdvantages.add("可通过建造获取");
        } else if (!leftBuildable && rightBuildable) {
            obtainVerdict = right.getName() + "可通过建造获取，更容易入手";
            rightAdvantages.add("可通过建造获取");
        } else {
            obtainVerdict = left.getName() + "：" + left.getObtainMethod() + "；" + right.getName() + "：" + right.getObtainMethod();
        }

        // 改造/科研/META
        if (left.isRetrofittable() && !right.isRetrofittable()) {
            leftAdvantages.add("可改造");
        } else if (!left.isRetrofittable() && right.isRetrofittable()) {
            rightAdvantages.add("可改造");
        }
        if (left.isResearch() && !right.isResearch()) {
            leftAdvantages.add("科研船");
        } else if (!left.isResearch() && right.isResearch()) {
            rightAdvantages.add("科研船");
        }
        if (left.isMeta() && !right.isMeta()) {
            leftAdvantages.add("META船");
        } else if (!left.isMeta() && right.isMeta()) {
            rightAdvantages.add("META船");
        }

        // 综合结论
        StringBuilder verdict = new StringBuilder();
        if (left.getRarity().getTier() > right.getRarity().getTier()) {
            verdict.append(left.getName()).append("在稀有度和综合性能上更有优势。");
        } else if (left.getRarity().getTier() < right.getRarity().getTier()) {
            verdict.append(right.getName()).append("在稀有度和综合性能上更有优势。");
        } else {
            verdict.append("两船综合水平相近，请根据具体需求选择。");
        }
        if (left.isRetrofittable()) {
            verdict.append(left.getName()).append("可通过改造提升性能。");
        }
        if (right.isRetrofittable()) {
            verdict.append(right.getName()).append("可通过改造提升性能。");
        }

        return ShipComparison.builder()
                .left(left)
                .right(right)
                .rarityVerdict(rarityVerdict)
                .typeVerdict(typeVerdict)
                .roleVerdict(roleVerdict)
                .obtainVerdict(obtainVerdict)
                .leftSkillCount(left.getSkills() != null ? left.getSkills().size() : 0)
                .rightSkillCount(right.getSkills() != null ? right.getSkills().size() : 0)
                .verdict(verdict.toString())
                .leftAdvantages(leftAdvantages)
                .rightAdvantages(rightAdvantages)
                .build();
    }
}
