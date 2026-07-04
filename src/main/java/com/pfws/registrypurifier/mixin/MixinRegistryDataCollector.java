package com.pfws.registrypurifier.mixin;

import com.pfws.registrypurifier.RSPLogger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * 客户端 Mixin — 包裹 {@code RegistryDataCollector.collectGameRegistries}
 * 中对 {@code updateComponents} 的调用。
 *
 * <p>当 {@code updateComponents} 因服务端缺少模组注册表条目
 * （如 {@code eternalnether:wither_waltz}）抛出异常时，
 * 捕获异常并记录警告，让连接正常继续。</p>
 *
 * <p>组件未绑定的后续 NPE 由 {@link MixinHolderReference} 处理。</p>
 */
@Mixin(targets = "net.minecraft.client.multiplayer.RegistryDataCollector", remap = false)
public class MixinRegistryDataCollector {

    /**
     * 包裹 {@code collectGameRegistries} 中对
     * {@code updateComponents(RegistryAccess$Frozen, boolean)} 的调用。
     * 当调用抛出异常时吞下异常，让配置流程正常完成。
     */
    @WrapOperation(
        method = "collectGameRegistries",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/RegistryDataCollector;updateComponents(Lnet/minecraft/core/RegistryAccess$Frozen;Z)V"),
        remap = false
    )
    private static void safeUpdateComponents(@Coerce Object frozen, boolean bl, Operation<Void> original) {
        try {
            original.call(frozen, bl);
        } catch (Exception e) {
            RSPLogger.warn("RegistrySyncPurifier: updateComponents 已跳过 — " + e.getMessage());
        }
    }
}
