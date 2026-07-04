package com.pfws.registrypurifier.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import com.pfws.registrypurifier.RSPLogger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 净化器配置管理。
 * <p>
 * 配置文件位于 {@code config/pfws/purifier.json}，支持运行时通过 {@code /rsp reload} 重载。
 *
 * @author PFWs项目组
 */
public class PurifierConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** 是否开启注册表净化（默认开启） */
    @SerializedName("enabled")
    public boolean enabled = true;

    /** 日志输出等级: DEBUG, INFO, WARN */
    @SerializedName("log_level")
    public String logLevel = "INFO";

    /**
     * 过滤策略:
     * <ul>
     *   <li>{@code STRICT} — 仅保留 minecraft 命名空间注册表，丢弃所有模组注册表</li>
     *   <li>{@code WHITELIST} — 按 {@code allowedMods} 白名单放行</li>
     * </ul>
     */
    @SerializedName("filter_policy")
    public String filterPolicy = "STRICT";

    /** 白名单模组 ID 列表（仅在 filterPolicy=WHITELIST 时生效） */
    @SerializedName("allowed_mods")
    public String[] allowedMods = new String[0];

    /** 最小客户端协议版本（仅 >= 此版本的客户端执行净化），1.21 = 768 */
    @SerializedName("min_protocol_version")
    public int minProtocolVersion = 768;

    /**
     * 从指定目录加载配置（若文件不存在则创建默认配置）。
     *
     * @param configDir Fabric 配置目录（通常为 {@code config/}）
     * @return 配置实例
     */
    public static PurifierConfig load(Path configDir) {
        Path configPath = configDir.resolve("pfws").resolve("purifier.json");
        PurifierConfig config = new PurifierConfig();

        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                config = GSON.fromJson(reader, PurifierConfig.class);
                if (config == null) {
                    config = new PurifierConfig();
                }
                RSPLogger.debug("已从 {} 加载配置", configPath);
            } catch (IOException e) {
                RSPLogger.error("读取配置文件失败，使用默认配置", e);
            }
        } else {
            // 创建默认配置文件
            save(config, configDir);
            RSPLogger.info("已生成默认配置文件: {}", configPath);
        }

        return config;
    }

    /**
     * 保存配置到指定目录。
     */
    public static void save(PurifierConfig config, Path configDir) {
        Path configPath = configDir.resolve("pfws").resolve("purifier.json");
        try {
            Files.createDirectories(configPath.getParent());
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            RSPLogger.error("保存配置文件失败", e);
        }
    }
}
