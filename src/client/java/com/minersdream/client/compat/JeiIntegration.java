package com.minersdream.client.compat;

import com.minersdream.MinersDream;
import com.minersdream.block.ModContent;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;

@JeiPlugin
public final class JeiIntegration implements IModPlugin {
    private static final IRecipeType<DisplayRecipe> MINER_TYPE = new mezz.jei.api.recipe.RecipeType<>(MinersDream.id("miner_mk1"), DisplayRecipe.class);
    private static final IRecipeType<DisplayRecipe> SMELTER_TYPE = new mezz.jei.api.recipe.RecipeType<>(MinersDream.id("smelter"), DisplayRecipe.class);
    private static final Identifier MINER_BACKGROUND = MinersDream.id("textures/gui/jei_miner_mk1_gui.png");
    private static final Identifier SMELTER_BACKGROUND = MinersDream.id("textures/gui/jei_furnace_gui.png");

    @Override public Identifier getPluginUid() { return MinersDream.id("jei_plugin"); }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MachineRecipeCategory(MINER_TYPE, Component.translatable("jei.minersdream.miner"),
                gui.createDrawable(MINER_BACKGROUND, 0, 0, 176, 134), gui.createDrawableItemLike(ModContent.block("miner_mk1")), false));
        registration.addRecipeCategories(new MachineRecipeCategory(SMELTER_TYPE, Component.translatable("jei.minersdream.smelter"),
                gui.createDrawable(SMELTER_BACKGROUND, 0, 0, 176, 134), gui.createDrawableItemLike(ModContent.block("furnace_smelter")), true));
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MINER_TYPE, List.of(
                entry("coal_resource_node", Items.COAL), entry("copper_resource_node", Items.RAW_COPPER),
                entry("diamond_resource_node", Items.DIAMOND), entry("emerald_resource_node", Items.EMERALD),
                entry("flint_resource_node", Items.FLINT), entry("glowstone_resource_node", Items.GLOWSTONE_DUST),
                entry("gold_resource_node", Items.RAW_GOLD), entry("iron_resource_node", Items.RAW_IRON),
                entry("ancient_debris_resource_node", Items.NETHERITE_SCRAP), entry("quartz_resource_node", Items.QUARTZ),
                entry("redstone_resource_node", Items.REDSTONE)));
        registration.addRecipes(SMELTER_TYPE, List.of(new DisplayRecipe(Ingredient.of(Items.RAW_IRON), new ItemStack(Items.IRON_INGOT))));
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModContent.block("miner_mk1"), MINER_TYPE);
        registration.addRecipeCatalyst(ModContent.block("furnace_smelter"), SMELTER_TYPE);
    }

    private static DisplayRecipe entry(String input, net.minecraft.world.item.Item output) {
        return new DisplayRecipe(Ingredient.of(ModContent.item(input)), new ItemStack(output));
    }

    private record DisplayRecipe(Ingredient input, ItemStack output) {}

    private static final class MachineRecipeCategory implements IRecipeCategory<DisplayRecipe> {
        private final IRecipeType<DisplayRecipe> type;
        private final Component title;
        private final IDrawable background;
        private final IDrawable icon;
        private final boolean smelter;

        private MachineRecipeCategory(IRecipeType<DisplayRecipe> type, Component title, IDrawable background, IDrawable icon, boolean smelter) {
            this.type = type;
            this.title = title;
            this.background = background;
            this.icon = icon;
            this.smelter = smelter;
        }

        @Override public IRecipeType<DisplayRecipe> getRecipeType() { return type; }
        @Override public Component getTitle() { return title; }
        @Override public int getWidth() { return 176; }
        @Override public int getHeight() { return 134; }
        @Override public IDrawable getIcon() { return icon; }

        @Override public void setRecipe(IRecipeLayoutBuilder builder, DisplayRecipe recipe, IFocusGroup focuses) {
            int inputX = smelter ? 97 : 81;
            int inputY = smelter ? 22 : 48;
            int outputX = smelter ? 61 : 81;
            int outputY = smelter ? 22 : 12;
            builder.addInputSlot(inputX, inputY).add(recipe.input());
            builder.addOutputSlot(outputX, outputY).add(recipe.output());
            builder.addInputSlot(73, 89).add(ModContent.item("overclock"));
            builder.addInputSlot(107, 89).add(ModContent.item("overclock"));
            builder.addInputSlot(141, 89).add(ModContent.item("overclock"));
        }

        @Override public void draw(DisplayRecipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            background.draw(graphics, 0, 0);
        }
    }
}
