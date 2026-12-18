package com.judgementhammer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;

/** A real mace (all smash-attack logic is inherited) with a right-click "Judge" ability. */
public class JudgementHammerItem extends MaceItem {
    private static final int COOLDOWN_TICKS = 20 * 25; // 25 seconds

    public JudgementHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
            if (Judgement.tryJudge(serverLevel, sp)) {
                ItemStack stack = player.getItemInHand(hand);
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }
}
