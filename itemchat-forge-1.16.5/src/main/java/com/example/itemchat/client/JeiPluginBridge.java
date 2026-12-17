package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

@JeiPlugin
public final class JeiPluginBridge implements IModPlugin {
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(ItemChat.ID, "jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jei) {
        runtime = jei;
    }

    static boolean typing() {
        return runtime != null && runtime.getIngredientListOverlay().hasKeyboardFocus();
    }

    static ItemStack hovered() {
        if (runtime == null) return ItemStack.EMPTY;
        Object item = runtime.getIngredientListOverlay().getIngredientUnderMouse();
        if (!(item instanceof ItemStack)) item = runtime.getRecipesGui().getIngredientUnderMouse();
        if (!(item instanceof ItemStack)) item = runtime.getBookmarkOverlay().getIngredientUnderMouse();
        return item instanceof ItemStack ? (ItemStack) item : ItemStack.EMPTY;
    }

    static void show(ItemStack stack) {
        if (runtime != null) {
            runtime.getRecipesGui().show(runtime.getRecipeManager().createFocus(IFocus.Mode.OUTPUT, stack));
        }
    }
}
