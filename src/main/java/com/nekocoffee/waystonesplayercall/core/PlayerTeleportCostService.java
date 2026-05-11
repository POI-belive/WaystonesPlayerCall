package com.nekocoffee.waystonesplayercall.core;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class PlayerTeleportCostService {
    private static final float SAME_DIMENSION_DISTANCE_SCALE = 0.01f;
    private static final int INTERDIMENSIONAL_COST = 27;
    private static final int MIN_COST = 0;
    private static final int MAX_COST = 27;

    public static int calculateExperienceCost(ServerPlayer sourcePlayer, ServerPlayer targetPlayer) {
        if (!sourcePlayer.level().dimension().equals(targetPlayer.level().dimension())) {
            return INTERDIMENSIONAL_COST;
        }

        double distance = sourcePlayer.position().distanceTo(targetPlayer.position());
        return clampCost((int) (distance * SAME_DIMENSION_DISTANCE_SCALE));
    }

    public static int calculateExperienceCost(Player sourcePlayer, PlayerSelectionTarget target) {
        if (!sourcePlayer.level().dimension().identifier().equals(target.dimension())) {
            return INTERDIMENSIONAL_COST;
        }

        double distance = sourcePlayer.position().distanceTo(target.position().getCenter());
        return clampCost((int) (distance * SAME_DIMENSION_DISTANCE_SCALE));
    }

    public static boolean canAfford(Player player, int cost) {
        return player.getAbilities().instabuild || player.totalExperience >= cost;
    }

    public static void consume(ServerPlayer player, int cost) {
        if (cost > 0 && !player.getAbilities().instabuild) {
            player.giveExperiencePoints(-cost);
        }
    }

    public static int calculateLevelCostFromExperiencePoints(Player player, int cost) {
        if (cost <= 0) {
            return 0;
        }

        return Math.max(1, player.experienceLevel - calculateLevelMinusExperiencePoints(player.experienceLevel, cost));
    }

    private static int clampCost(int cost) {
        return Mth.clamp(cost, MIN_COST, MAX_COST);
    }

    private static int calculateLevelMinusExperiencePoints(int currentLevel, int xpLoss) {
        int remainingXp = getCumulativeXpNeededForLevel(currentLevel) - xpLoss;

        int newLevel = 0;
        int newCumulativeXp = 0;
        for (int level = 0; level <= currentLevel; level++) {
            newCumulativeXp += getXpNeededForNextLevel(level);
            if (remainingXp < newCumulativeXp) {
                newLevel = level;
                break;
            }
        }

        return newLevel;
    }

    private static int getXpNeededForNextLevel(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }

        return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
    }

    private static int getCumulativeXpNeededForLevel(int targetLevel) {
        int cumulativeXp = 0;
        for (int level = 0; level < targetLevel; level++) {
            cumulativeXp += getXpNeededForNextLevel(level);
        }

        return cumulativeXp;
    }
}
