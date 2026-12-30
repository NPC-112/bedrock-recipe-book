package dev.bedrockrecipebook.compat.controlify;

import dev.bedrockrecipebook.client.BedrockCraftingRecipeBookComponent;
import dev.isxander.controlify.api.ControlifyEntrypoint;
import dev.isxander.controlify.api.screenop.ElementBehaviour;
import dev.isxander.controlify.api.screenop.ElementKeyboardBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.api.screenop.ScreenopEvents;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;

/** Loaded only by Controlify, through the "controlify" entrypoint. */
public final class ControlifyCompat implements ControlifyEntrypoint {
	@Override
	public void onControlifyInitialize() {
		ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribe(registry -> registry.register(
			AbstractRecipeBookScreen.class, 50, BedrockRecipeBookControls::behaviour));
		// The panel holds focus, so it offers its nested search box to the on-screen keyboard.
		ScreenopEvents.REGISTER_ELEMENT_BEHAVIOURS.subscribe(event -> event.registry().register(
			BedrockCraftingRecipeBookComponent.class, 300, book -> new ElementBehaviour() {
				@Override
				public Optional<ElementKeyboardBehaviour> keyboardBehaviour(ScreenContext<?> context) {
					return book.isSearchInputFocused()
						? context.elementBehaviour(book.searchBoxForController()).keyboardBehaviour(context)
						: Optional.empty();
				}
			}));
	}
}
