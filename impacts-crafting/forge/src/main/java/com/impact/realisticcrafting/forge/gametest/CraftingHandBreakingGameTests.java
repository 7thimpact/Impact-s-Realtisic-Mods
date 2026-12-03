package com.impact.realisticcrafting.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.gametest.ConfigOverrides;
import com.impact.lib.gametest.MockPlayers;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.item.UsesDurability;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.breaking.HandBreaking;
import com.impact.realisticcrafting.config.CraftingServerConfig;
import com.impact.realisticcrafting.item.BucketMold;
import com.impact.realisticcrafting.recipe.RecipeUnlocks;
import com.impact.realisticcrafting.registry.CraftingItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** The fourth playtest: slower bare-hand breaking, splintering wood, recipe-book unlocks and the cool Bucket Mold. */
@GameTestHolder(CraftingMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CraftingHandBreakingGameTests {
    private static final String LIB_NAMESPACE = CraftingSkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = CraftingSkeletonGameTests.EMPTY_TEMPLATE;
    private static final float VANILLA_SPEED = 1.0F;
    private static final float FULL_HEALTH = 20.0F;
    private static final float NEARLY_FLOOR_HEALTH = 2.5F;

    private CraftingHandBreakingGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void bareHandsBreakAtHalfSpeed(GameTestHelper helper) {
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        withPlayer(helper, player -> {
            helper.assertTrue(HandBreaking.breakSpeed(player, dirt, VANILLA_SPEED) == 0.5F, "A bare hand breaks dirt at half speed");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CraftingItems.stonePebble()));
            helper.assertTrue(HandBreaking.breakSpeed(player, dirt, VANILLA_SPEED) == VANILLA_SPEED, "A pebble gives vanilla speed");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_SHOVEL));
            helper.assertTrue(HandBreaking.breakSpeed(player, dirt, VANILLA_SPEED) == VANILLA_SPEED, "A real tool is left alone");
            helper.assertTrue(HandBreaking.breakSpeed(player, Blocks.STONE.defaultBlockState(), VANILLA_SPEED) == VANILLA_SPEED,
                    "Blocks a hand can't harvest are left alone");
        });
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void pebblesWearLikeTools(GameTestHelper helper) {
        ItemStack pebble = new ItemStack(CraftingItems.stonePebble());
        helper.assertTrue(pebble.is(Tags.Items.TOOLS), "A pebble is in forge:tools");
        withPlayer(helper, player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, pebble);
            HandBreaking.onBlockBroken(player, Blocks.DIRT.defaultBlockState());
            helper.assertTrue(UsesDurability.usesSpent(player.getMainHandItem()) == 1, "Breaking a block wears the pebble by one use");
        });
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void woodSplintersBareHands(GameTestHelper helper) {
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        ConfigOverrides.withValue(CraftingServerConfig.get().handBreaking.woodDamageIntervalTicks, 1, () -> {
            withPlayer(helper, player -> {
                player.setHealth(FULL_HEALTH);
                HandBreaking.onBreakingTick(player, log);
                helper.assertTrue(player.getHealth() == FULL_HEALTH - 1.0F, "Breaking wood bare-handed costs half a heart: " + player.getHealth());
            });
            withPlayer(helper, player -> {
                player.setHealth(NEARLY_FLOOR_HEALTH);
                HandBreaking.onBreakingTick(player, log);
                helper.assertTrue(player.getHealth() == NEARLY_FLOOR_HEALTH, "Wood never takes a player below 1 heart");
            });
            withPlayer(helper, player -> {
                player.setHealth(FULL_HEALTH);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CraftingItems.stonePebble()));
                HandBreaking.onBreakingTick(player, log);
                helper.assertTrue(player.getHealth() == FULL_HEALTH, "A pebble spares the hand");
            });
        });
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void materialsUnlockTheirRecipes(GameTestHelper helper) {
        ResourceLocation trimmedOak = ResourceIds.of(CraftingMod.MOD_ID, "trimmed_oak_planks");
        ResourceLocation shapedStone = ResourceIds.of(CraftingMod.MOD_ID, "shaped_stone");
        RecipeUnlocks.rebuild(helper.getLevel().getRecipeManager());
        helper.assertTrue(RecipeUnlocks.recipesMadeFrom(Items.OAK_PLANKS).contains(trimmedOak), "Oak planks go into Trimmed Oak Planks");
        withPlayer(helper, player -> {
            RecipeUnlocks.onItemObtained(player, new ItemStack(CraftingItems.stonePebble()));
            helper.assertTrue(player.getRecipeBook().contains(shapedStone), "Picking up a pebble unlocks Shaped Stone");
        });
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void bucketMoldIsNeverHot(GameTestHelper helper) {
        for (BucketMold mold : BucketMold.values()) {
            helper.assertTrue(!new ItemStack(CraftingItems.bucketMold(mold)).is(Gloves.HOT_ITEMS), mold + " bucket mold isn't a hot item");
        }
        helper.succeed();
    }

    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> check) {
        ServerPlayer player = MockPlayers.joinWorld(helper.getLevel());
        MockPlayers.endSpawnProtection(player);
        try {
            check.accept(player);
        } finally {
            HandBreaking.forget(player);
            MockPlayers.leaveWorld(player);
        }
    }
}
