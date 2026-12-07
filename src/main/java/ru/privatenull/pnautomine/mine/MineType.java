package ru.privatenull.pnautomine.mine;

import org.bukkit.Material;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a mine type with block distribution weights.
 */
public final class MineType {

    private final String id;
    private final String displayName;
    private final Map<Material, Double> blocks;
    private final double totalWeight;
    private final double chance;

    public MineType(String id, String displayName, Map<Material, Double> blocks) {
        this(id, displayName, blocks, 1.0);
    }

    public MineType(String id, String displayName, Map<Material, Double> blocks, double chance) {
        this.id = id;
        this.chance = chance;
        this.displayName = displayName;
        this.blocks = new LinkedHashMap<>(blocks);
        this.totalWeight = blocks.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Relative chance of this type being chosen as the next mine type (0 = never chosen randomly). */
    public double getChance() {
        return chance;
    }

    public Map<Material, Double> getBlocks() {
        return blocks;
    }

    /** Share of this material in the mine in percent (weights are normalised to 100%). */
    public double getPercent(Material material) {
        Double weight = blocks.get(material);
        return weight == null || totalWeight <= 0.0 ? 0.0 : weight * 100.0 / totalWeight;
    }

    /**
     * Picks a random block material based on configured weights.
     */
    public Material randomBlock() {
        if (blocks.isEmpty() || totalWeight <= 0.0) return Material.STONE;
        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        double cumulative = 0.0;
        for (var entry : blocks.entrySet()) {
            cumulative += entry.getValue();
            if (roll < cumulative) {
                return entry.getKey();
            }
        }
        return blocks.keySet().iterator().next();
    }
}
