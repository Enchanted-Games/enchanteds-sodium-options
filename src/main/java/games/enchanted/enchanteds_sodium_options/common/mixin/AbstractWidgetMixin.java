package games.enchanted.enchanteds_sodium_options.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import games.enchanted.enchanteds_sodium_options.common.gui.tooltip.AbstractWidgetPreventTooltipRender;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @WrapOperation(
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
        method = "extractRenderState"
    )
    private void preventTooltipRender(AbstractWidget instance, GuiGraphicsExtractor graphics, Operation<Void> original) {
        if(((Object) this) instanceof AbstractWidgetPreventTooltipRender extension && extension.enchanteds_sodium_options$preventTooltipRender()) {
            return;
        }
        original.call(instance, graphics);
    }
}
