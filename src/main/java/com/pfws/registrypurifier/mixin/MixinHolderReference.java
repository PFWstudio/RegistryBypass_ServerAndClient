package com.pfws.registrypurifier.mixin;

import com.pfws.registrypurifier.RSPLogger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * 客户端 Mixin — 当 {@code Holder$Reference.components()} 中
 * {@code components} 字段为 null 时，返回 {@code DataComponentMap.EMPTY}
 * 而不是抛出 NPE。
 *
 * <p>错误 "Components not bound yet" 发生在组件未绑定时。
 * 返回空 Map 让 Jade 等模组能安全调用 {@code getDefaultInstance()}
 * 等方法而不崩溃。</p>
 */
@Mixin(targets = "net.minecraft.core.Holder$Reference", remap = false)
public class MixinHolderReference {

    /**
     * 包裹 {@code components()} 中对 {@code Objects.requireNonNull} 的调用。
     * 当字段为 null 时返回 {@code DataComponentMap.EMPTY}。
     */
    @WrapOperation(
        method = "components",
        at = @At(value = "INVOKE",
            target = "Ljava/util/Objects;requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;"),
        remap = false
    )
    private Object safeRequireNonNull(Object components, String msg, Operation<Object> original) {
        if (components == null) {
            RSPLogger.debug("RegistrySyncPurifier: components() 返回 EMPTY（组件未绑定）");
            try {
                return Class.forName("net.minecraft.core.component.DataComponentMap")
                    .getField("EMPTY")
                    .get(null);
            } catch (Exception ignored) {
            }
        }
        return original.call(components, msg);
    }
}
