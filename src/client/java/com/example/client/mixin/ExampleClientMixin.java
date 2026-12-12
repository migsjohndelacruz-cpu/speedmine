package com.example.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ExampleClientMixin {
    // Lower = faster. 0.7 = block breaks at 70% of normal time. 1.0 = vanilla.
    private static final float BREAK_AT = 0.7f;
    private static final boolean SKIP_DELAY = true;

    @Shadow
    private int destroyDelay;

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
    private void speedmine$skipDelay(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
        if (SKIP_DELAY) {
            destroyDelay = 0;
        }
    }

    @WrapOperation(
        method = {"startDestroyBlock", "continueDestroyBlock"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"
        )
    )
    private float speedmine$scaleProgress(BlockState state, Player player, BlockGetter level, BlockPos pos, Operation<Float> original) {
        float progress = original.call(state, player, level, pos);
        if (progress <= 0f || BREAK_AT >= 1f) {
            return progress;
        }
        return progress / BREAK_AT;
    }
}
