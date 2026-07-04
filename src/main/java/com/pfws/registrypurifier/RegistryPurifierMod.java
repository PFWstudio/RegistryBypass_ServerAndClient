package com.pfws.registrypurifier;

import com.pfws.registrypurifier.config.PurifierConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * RegistrySyncPurifier（RSP）— 主入口。
 * <p>
 * 仅服务端装载，负责初始化配置和日志。
 * 核心净化逻辑见 {@link com.pfws.registrypurifier.mixin.MixinRegistrySyncManager}。
 *
 * <h3>跨版本兼容说明</h3>
 * 此入口类<b>不引用任何 Minecraft 类</b>（{@code net.minecraft.*}），
 * 仅使用 Fabric Loader API。
 * 避免因 Mojang 映射在不同 MC 版本间变化导致 {@link NoClassDefFoundError}。
 *
 * @author PFWs项目组
 * @since 1.0.0
 */
public class RegistryPurifierMod implements ModInitializer {

    public static final String MOD_ID = "pfws_purifier";
    public static final String MOD_NAME = "RegistrySyncPurifier";

    private static PurifierConfig config;

    @Override
    public void onInitialize() {
        RSPLogger.info("========================================");
        RSPLogger.info("  {} v{} 初始化中...", MOD_NAME, getVersion());
        RSPLogger.info("  开发者: PFWs项目组");
        RSPLogger.info("========================================");

        // 加载配置
        config = PurifierConfig.load(FabricLoader.getInstance().getConfigDir());
        RSPLogger.info("配置已加载: enabled={}, filterPolicy={}", config.enabled, config.filterPolicy);

        RSPLogger.info("{} 初始化完成 — 注册表净化已激活", MOD_NAME);
    }

    public static PurifierConfig getConfig() {
        return config;
    }

    private static String getVersion() {
        return FabricLoader.getInstance()
            .getModContainer(MOD_ID)
            .map(m -> m.getMetadata().getVersion().getFriendlyString())
            .orElse("unknown");
    }
}
