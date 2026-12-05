package com.minersdream.recipe;

import com.minersdream.MinersDream;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.Recipe;

public final class ModRecipes {
    public static final RecipeType<DecanterRecipe> DECANTER_TYPE = type("block_teste");
    public static final RecipeType<MinerRecipe> MINER_TYPE = type("miner_mk1");
    public static final RecipeType<SmelterRecipe> SMELTER_TYPE = type("smelter");

    public static final RecipeSerializer<DecanterRecipe> DECANTER_SERIALIZER = new RecipeSerializer<>(
            SingleItemRecipe.simpleMapCodec(DecanterRecipe::new), SingleItemRecipe.simpleStreamCodec(DecanterRecipe::new));
    public static final RecipeSerializer<MinerRecipe> MINER_SERIALIZER = new RecipeSerializer<>(
            SingleItemRecipe.simpleMapCodec(MinerRecipe::new), SingleItemRecipe.simpleStreamCodec(MinerRecipe::new));
    public static final RecipeSerializer<SmelterRecipe> SMELTER_SERIALIZER = new RecipeSerializer<>(
            SingleItemRecipe.simpleMapCodec(SmelterRecipe::new), SingleItemRecipe.simpleStreamCodec(SmelterRecipe::new));

    private ModRecipes() {}

    private static <T extends Recipe<?>> RecipeType<T> type(String id) {
        return Registry.register(BuiltInRegistries.RECIPE_TYPE, MinersDream.id(id), new RecipeType<>() {
            @Override public String toString() { return MinersDream.MOD_ID + ":" + id; }
        });
    }

    public static void register() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, MinersDream.id("block_teste"), DECANTER_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, MinersDream.id("miner_mk1"), MINER_SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, MinersDream.id("smelter"), SMELTER_SERIALIZER);
    }

    public static final class DecanterRecipe extends SingleItemRecipe {
        public DecanterRecipe(Recipe.CommonInfo commonInfo, Ingredient input, ItemStackTemplate result) { super(commonInfo, input, result); }
        @Override public RecipeSerializer<DecanterRecipe> getSerializer() { return DECANTER_SERIALIZER; }
        @Override public RecipeType<DecanterRecipe> getType() { return DECANTER_TYPE; }
        @Override public String group() { return ""; }
        @Override public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
        public net.minecraft.world.item.ItemStack resultItem() { return result().create(); }
    }

    public static final class MinerRecipe extends SingleItemRecipe {
        public MinerRecipe(Recipe.CommonInfo commonInfo, Ingredient input, ItemStackTemplate result) { super(commonInfo, input, result); }
        @Override public RecipeSerializer<MinerRecipe> getSerializer() { return MINER_SERIALIZER; }
        @Override public RecipeType<MinerRecipe> getType() { return MINER_TYPE; }
        @Override public String group() { return ""; }
        @Override public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
        public net.minecraft.world.item.ItemStack resultItem() { return result().create(); }
    }

    public static final class SmelterRecipe extends SingleItemRecipe {
        public SmelterRecipe(Recipe.CommonInfo commonInfo, Ingredient input, ItemStackTemplate result) { super(commonInfo, input, result); }
        @Override public RecipeSerializer<SmelterRecipe> getSerializer() { return SMELTER_SERIALIZER; }
        @Override public RecipeType<SmelterRecipe> getType() { return SMELTER_TYPE; }
        @Override public String group() { return ""; }
        @Override public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.FURNACE_MISC; }
        public net.minecraft.world.item.ItemStack resultItem() { return result().create(); }
    }
}
