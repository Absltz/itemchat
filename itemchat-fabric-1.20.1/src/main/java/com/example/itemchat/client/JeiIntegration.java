package com.example.itemchat.client;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;

public final class JeiIntegration {

    private static IJeiRuntime runtime;

    private JeiIntegration() {
    }

    static void setRuntime(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    static void clearRuntime() {
        runtime = null;
    }

    public static boolean hasKeyboardFocus() {
        return runtime != null && runtime.getIngredientListOverlay().hasKeyboardFocus();
    }

    public static boolean isAvailable() {
        return runtime != null;
    }

    public static ItemStack getItemStackUnderMouse() {
        if (runtime == null) {
            return ItemStack.EMPTY;
        }

        ItemStack fromList = runtime.getIngredientListOverlay().getIngredientUnderMouse()
                .flatMap(ITypedIngredient::getItemStack)
                .orElse(ItemStack.EMPTY);
        if (!fromList.isEmpty()) {
            return fromList;
        }

        ItemStack fromRecipe = runtime.getRecipesGui()
                .getIngredientUnderMouse(VanillaTypes.ITEM_STACK)
                .orElse(ItemStack.EMPTY);
        if (!fromRecipe.isEmpty()) {
            return fromRecipe;
        }

        return runtime.getBookmarkOverlay().getIngredientUnderMouse()
                .flatMap(ITypedIngredient::getItemStack)
                .orElse(ItemStack.EMPTY);
    }

    public static void showRecipes(ItemStack stack) {
        if (runtime == null || stack.isEmpty()) {
            return;
        }
        IFocusFactory focusFactory = runtime.getJeiHelpers().getFocusFactory();
        IFocus<ItemStack> focus = focusFactory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack);
        runtime.getRecipesGui().show(focus);
    }
}
