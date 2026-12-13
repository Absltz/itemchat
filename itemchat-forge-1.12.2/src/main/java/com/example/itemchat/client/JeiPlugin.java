package com.example.itemchat.client;

import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IFocus;
import net.minecraft.item.ItemStack;

@JEIPlugin
public final class JeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;

    @Override public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    static boolean typing() {
        return runtime != null && runtime.getIngredientListOverlay().hasKeyboardFocus();
    }

    static ItemStack hovered() {
        if (runtime == null) return ItemStack.EMPTY;
        Object ingredient = runtime.getIngredientListOverlay().getIngredientUnderMouse();
        if (!(ingredient instanceof ItemStack)) ingredient = runtime.getRecipesGui().getIngredientUnderMouse();
        if (!(ingredient instanceof ItemStack)) ingredient = runtime.getBookmarkOverlay().getIngredientUnderMouse();
        return ingredient instanceof ItemStack ? (ItemStack) ingredient : ItemStack.EMPTY;
    }

    static boolean open(ItemStack stack) {
        if (runtime == null) return false;
        runtime.getRecipesGui().show(runtime.getRecipeRegistry().createFocus(IFocus.Mode.OUTPUT, stack));
        return true;
    }
}
