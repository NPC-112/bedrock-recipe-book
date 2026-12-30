package dev.bedrockrecipebook.mixin.controlify;

import dev.bedrockrecipebook.compat.controlify.BedrockRecipeBookControls;
import dev.isxander.controlify.api.controller.Controller;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Never click the hidden vanilla book controls; later slot handling still runs. */
@Pseudo
@Mixin(targets = "dev.isxander.controlify.impl.screenop.behaviours.vanilla.RecipeBookScreenBehaviour", remap = false)
public abstract class ControlifyRecipeProcessorMixin {
	@Inject(method = "handleInteraction", at = @At("HEAD"), cancellable = true)
	private void bedrockRecipeBook$skipVanillaBook(Controller controller, Runnable next, CallbackInfo ci) {
		if (BedrockRecipeBookControls.component(Minecraft.getInstance().gui.screen()) != null) {
			next.run();
			ci.cancel();
		}
	}
}
