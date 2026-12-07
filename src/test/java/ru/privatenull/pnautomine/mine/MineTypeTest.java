package ru.privatenull.pnautomine.mine;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MineTypeTest {

    @Test
    void blockSpawnFollowsConfiguredPercentages() {
        Map<Material, Double> blocks = new LinkedHashMap<>();
        blocks.put(Material.STONE, 87.5);
        blocks.put(Material.DIAMOND_ORE, 12.5);
        MineType type = new MineType("t", "T", blocks);

        assertEquals(12.5, type.getPercent(Material.DIAMOND_ORE), 1e-9);
        assertEquals(0.0, type.getPercent(Material.GOLD_ORE), 1e-9);

        int diamonds = 0, rolls = 200_000;
        for (int i = 0; i < rolls; i++) {
            if (type.randomBlock() == Material.DIAMOND_ORE) diamonds++;
        }
        assertEquals(0.125, diamonds / (double) rolls, 0.005);
    }
}
