package com.pfws.registrypurifier.mixin;

import com.pfws.registrypurifier.RegistryPurifierMod;
import com.pfws.registrypurifier.RSPLogger;
import net.fabricmc.fabric.impl.registry.sync.RegistrySyncManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * 核心净化 Mixin — 拦截 Fabric API 的注册表同步流程。
 *
 * <h3>策略</h3>
 * 不直接拦截 {@code configureClient()}（其参数类型随 MC 版本变化），
 * 而是拦截无参数的 {@code createAndPopulateRegistryMap()}。
 * 返回 {@code null} 后，{@code configureClient()} 会自然跳过同步。
 * 此策略兼容 1.21.1 到 26.x 所有版本。
 *
 * <h3>目标</h3>
 * <ul>
 *   <li><b>目标类</b>：{@link RegistrySyncManager}（Fabric API 内部实现）</li>
 *   <li><b>注入方法</b>：{@code createAndPopulateRegistryMap()} — 静态无参方法</li>
 *   <li><b>remap = false</b>：目标为 Fabric API 自有类，不使用原版混淆映射</li>
 * </ul>
 *
 * <h3>工作原理</h3>
 * <ol>
 *   <li>{@code configureClient} 调用 {@code createAndPopulateRegistryMap()} 获取注册表映射</li>
 *   <li>若返回 {@code null}，{@code configureClient} 认为无需同步，直接返回</li>
 *   <li>客户端收到空同步结果后正常进入 PLAY 阶段</li>
 * </ol>
 *
 * @author PFWs项目组
 * @since 1.0.0
 */
@Mixin(
    value = RegistrySyncManager.class,
    remap = false
)
public abstract class MixinRegistrySyncManager {

    /**
     * 拦截 {@code createAndPopulateRegistryMap()}。
     * <p>
     * 此方法无参数，避免了跨版本参数类型不匹配的问题。
     * 当净化启用时返回 {@code null}，
     * 使 {@code configureClient()} 认为无需同步注册表数据。
     */
    @Inject(
        method = "createAndPopulateRegistryMap",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void onPreCreateRegistryMap(CallbackInfoReturnable<Map> cir) {
        if (!RegistryPurifierMod.getConfig().enabled) {
            return;
        }

        RSPLogger.info("注册表同步净化已激活 — 跳过注册表映射构建");
        cir.setReturnValue(null);
    }
}
