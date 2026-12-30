package dev.bedrockrecipebook.mixin.client;

import dev.bedrockrecipebook.client.BedrockCraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives our panel first use of the keys and the mouse wheel, even when it is not focused. */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class RecipeBookScreenInputMixin extends Screen {
	private RecipeBookScreenInputMixin(Component title) {
		super(title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void bedrockRecipeBook$keys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (((RecipeBookScreenAccessor) this).bedrockRecipeBook$getRecipeBookComponent()
			instanceof BedrockCraftingRecipeBookComponent custom
			&& this.minecraft.player != null && !this.minecraft.player.isSpectator()
			&& custom.keyPressed(event)) {
			cir.setReturnValue(true);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (((RecipeBookScreenAccessor) this).bedrockRecipeBook$getRecipeBookComponent()
			instanceof BedrockCraftingRecipeBookComponent custom
			&& custom.mouseScrolled(mouseX, mouseY, horizontal, vertical)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}
}
