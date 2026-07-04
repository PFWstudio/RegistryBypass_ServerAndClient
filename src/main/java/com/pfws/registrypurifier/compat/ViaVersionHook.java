package com.pfws.registrypurifier.compat;

import com.pfws.registrypurifier.RSPLogger;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;

/**
 * ViaVersion 兼容层（预留 — 当前版本未激活）。
 * <p>
 * 通过反射访问 ViaVersion API，避免硬依赖导致 {@link NoClassDefFoundError}。
 * 若未安装 ViaVersion，则优雅降级 — 仅使用原生协议号判断。
 *
 * <h3>跨版本兼容说明</h3>
 * 此类<b>不引用任何 Minecraft 类</b>（{@code net.minecraft.*}），
 * 所有玩家参数使用 {@link Object} 传递，避免 Mojang 映射问题。
 *
 * @author PFWs项目组
 */
public class ViaVersionHook {

    private static final String VIA_API_CLASS = "com.viaversion.viaversion.api.Via";
    private static final String VIA_PROTOCOL_CLASS = "com.viaversion.viaversion.api.protocol.version.ProtocolVersion";

    private final boolean available;
    private String version = "N/A";

    // 缓存反射方法
    private Method getApiMethod;
    private Method getPlayerVersionMethod;
    private Method getVersionMethod;
    private Object viaApiInstance;

    public ViaVersionHook() {
        boolean detected = false;
        try {
            // 检查 ViaVersion 是否已加载
            if (FabricLoader.getInstance().isModLoaded("viaversion")) {
                // 反射获取 Via API
                Class<?> viaClass = Class.forName(VIA_API_CLASS);
                getApiMethod = viaClass.getMethod("getAPI");
                viaApiInstance = getApiMethod.invoke(null);

                // 反射获取 getPlayerVersion 方法
                Class<?> viaApiClass = viaApiInstance.getClass();
                getPlayerVersionMethod = viaApiClass.getMethod("getPlayerVersion", Object.class);

                // 获取版本号
                Class<?> protocolVersionClass = Class.forName(VIA_PROTOCOL_CLASS);
                getVersionMethod = protocolVersionClass.getMethod("getVersion");

                // 尝试获取 ViaVersion 版本字符串
                try {
                    version = (String) viaApiClass.getMethod("getVersion").invoke(viaApiInstance);
                } catch (Exception ignored) {
                    version = "detected";
                }

                detected = true;
                RSPLogger.debug("ViaVersion 反射绑定成功");
            }
        } catch (Exception e) {
            RSPLogger.warn("ViaVersion 反射绑定失败: {}", e.getMessage());
        }
        this.available = detected;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getVersion() {
        return version;
    }

    /**
     * 获取指定玩家的协议版本号。
     * <p>
     * 若 ViaVersion 不可用，回退到原版协议版本常量。
     *
     * @param player 目标玩家（{@code Object} 类型以兼容所有 MC 版本）
     * @return 协议版本号（如 768 = 1.21），失败时返回 -1
     */
    public int getPlayerProtocolVersion(Object player) {
        if (!available || getPlayerVersionMethod == null || viaApiInstance == null) {
            // 回退：Minecraft 1.21.1 原生协议版本
            return 768;
        }

        try {
            Object protocolInfo = getPlayerVersionMethod.invoke(viaApiInstance, player);
            if (protocolInfo != null && getVersionMethod != null) {
                return (int) getVersionMethod.invoke(protocolInfo);
            }
        } catch (Exception e) {
            RSPLogger.debug("获取玩家协议版本失败: {}", e.getMessage());
        }
        return 768; // 默认回退到 1.21.1
    }
}
