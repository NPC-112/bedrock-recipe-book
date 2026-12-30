package dev.bedrockrecipebook.compat.controlify;

import dev.bedrockrecipebook.client.BedrockCraftingRecipeBookComponent;
import dev.bedrockrecipebook.mixin.client.RecipeBookScreenAccessor;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.BuiltinActions;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.impl.action.ControlifyActions;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;

/** Controller handling layered onto Controlify's own recipe-book screen behaviours. */
public final class BedrockRecipeBookControls {
	private BedrockRecipeBookControls() {
	}

	public static BedrockCraftingRecipeBookComponent component(Screen screen) {
		if (!(screen instanceof AbstractRecipeBookScreen<?>)) {
			return null;
		}
		var component = ((RecipeBookScreenAccessor) screen).bedrockRecipeBook$getRecipeBookComponent();
		return component instanceof BedrockCraftingRecipeBookComponent custom && custom.isVisible()
			? custom : null;
	}

	private static final List<ActionAccessor> DIRECTIONS = List.of(
		ControlifyActions.VMOUSE_SNAP_UP, ControlifyActions.VMOUSE_SNAP_DOWN,
		BuiltinActions.GUI_NAVI_UP, BuiltinActions.GUI_NAVI_DOWN,
		BuiltinActions.GUI_NAVI_LEFT, BuiltinActions.GUI_NAVI_RIGHT);
	private static final List<ActionAccessor> BUTTONS = List.of(
		BuiltinActions.GUI_PRESS, BuiltinActions.GUI_BACK,
		BuiltinActions.GUI_ABSTRACT_ACTION_1, BuiltinActions.GUI_ABSTRACT_ACTION_2);

	/** Buttons that were already down on the previous tick, to tell a new press from a hold. */
	private static final Set<ActionAccessor> HELD = new HashSet<>();

	public static boolean isSnapUpHeld() {
		return HELD.contains(ControlifyActions.VMOUSE_SNAP_UP);
	}

	public static boolean isSnapDownHeld() {
		return HELD.contains(ControlifyActions.VMOUSE_SNAP_DOWN);
	}

	/**
	 * Runs after cursor movement and before Controlify's container and default controls.
	 * With the virtual mouse off, not calling {@code next} replaces the default controls.
	 */
	static ScreenBehaviour behaviour(ScreenContext<?> context) {
		return new ScreenBehaviour() {
			@Override
			public void handleNavigation(Controller controller, Runnable next) {
				var book = component(context.screen());
				if (book == null) {
					HELD.clear();
					next.run();
					return;
				}
				tabs(book, controller);
				if (context.isVirtualMouseEnabled()) {
					next.run();
				} else {
					navigate(book, controller);
				}
				remember(controller, DIRECTIONS);
			}

			@Override
			public void handleInteraction(Controller controller, Runnable next) {
				var book = component(context.screen());
				if (book == null || context.isVirtualMouseEnabled()) {
					next.run();
					return;
				}
				buttons(book, controller, context);
				remember(controller, BUTTONS);
			}
		};
	}

	// Kept apart: navigation runs before interaction in the same tick, so recording a
	// button there would make a new press look like a hold.
	private static void remember(Controller controller, List<ActionAccessor> actions) {
		for (ActionAccessor action : actions) {
			if (action.on(controller).latch().isLatchActive()) {
				HELD.add(action);
			} else {
				HELD.remove(action);
			}
		}
	}

	private static boolean justPressed(Controller controller, ActionAccessor action) {
		return action.on(controller).pulse().consumePulse() && !HELD.contains(action);
	}

	private static void navigate(BedrockCraftingRecipeBookComponent book, Controller controller) {
		boolean up = justPressed(controller, BuiltinActions.GUI_NAVI_UP);
		boolean down = justPressed(controller, BuiltinActions.GUI_NAVI_DOWN);
		boolean left = justPressed(controller, BuiltinActions.GUI_NAVI_LEFT);
		boolean right = justPressed(controller, BuiltinActions.GUI_NAVI_RIGHT);
		if (book.isSearchInputFocused()) {
			if (up) {
				book.controllerExitSearchUp();
			} else if (down) {
				book.controllerExitSearchDown();
			}
			return;
		}
		if (up && book.isSearchTabSelected() && book.isSelectionAtTopOfRecipeList()) {
			book.controllerFocusSearch();
		} else if (left) {
			book.controllerMoveSelection(-1, 0);
		} else if (right) {
			book.controllerMoveSelection(1, 0);
		} else if (up) {
			book.controllerMoveSelection(0, -1);
		} else if (down) {
			book.controllerMoveSelection(0, 1);
		}
	}

	private static void buttons(
		BedrockCraftingRecipeBookComponent book, Controller controller, ScreenContext<?> context
	) {
		if (justPressed(controller, BuiltinActions.GUI_PRESS)) {
			if (book.isSearchInputFocused()) {
				book.controllerFocusSearch();
				context.tryOpenKeyboard(controller, book.searchBoxForController());
			} else {
				book.controllerActivateSelected();
			}
		}
		if (justPressed(controller, BuiltinActions.GUI_BACK)) {
			if (book.isSearchInputFocused()) {
				book.controllerBlurSearch();
			} else if (context.screen().shouldCloseOnEsc()) {
				context.screen().onClose();
			}
		}
		if (justPressed(controller, BuiltinActions.GUI_ABSTRACT_ACTION_1)) {
			book.controllerToggleCraftableFilter();
		}
		if (justPressed(controller, BuiltinActions.GUI_ABSTRACT_ACTION_2)) {
			book.controllerToggleActivationMode();
		}
	}

	private static void tabs(BedrockCraftingRecipeBookComponent book, Controller controller) {
		// Inventory screens use virtual-mouse bindings; regular GUI bindings cover focus mode.
		// Every pulse is consumed here so Controlify's own recipe-book handling never sees it.
		boolean next = ControlifyActions.VMOUSE_PAGE_NEXT.on(controller).pulse().consumePulse()
			| BuiltinActions.GUI_NEXT_TAB.on(controller).pulse().consumePulse();
		boolean previous = ControlifyActions.VMOUSE_PAGE_PREV.on(controller).pulse().consumePulse()
			| BuiltinActions.GUI_PREV_TAB.on(controller).pulse().consumePulse();
		if (next != previous) {
			book.controllerNextCategory(next ? 1 : -1);
		}
	}
}
