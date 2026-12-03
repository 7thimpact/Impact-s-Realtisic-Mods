package com.impact.realisticfood.food;

import com.impact.lib.ResourceIds;
import com.impact.realisticfood.FoodMod;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Optional;

/**
 * The textures a styled food's two-layer model uses: its base food's own texture, and an overlay sprite the client
 * makes from the style's shared overlay (see the client's {@code StyledOverlaySource}).
 */
public final class StyledTextures {
    private static final String MINECRAFT_NAMESPACE = "minecraft";
    private static final String ITEM_FOLDER = "item/";
    private static final String OVERLAY_FOLDER = "item/overlay/";
    private static final String STYLED_FOLDER = "item/styled/";

    private StyledTextures() {
    }

    /**
     * The base item's texture: {@code minecraft:item/cooked_beef}, or Food's own {@code impactsfood:item/cooked_beef_cut}.
     * Foods drawn over a vanilla texture (Cooked Pufferfish) use that vanilla texture.
     */
    public static ResourceLocation baseTexture(FoodBase base) {
        Optional<String> vanillaLook = cookedLookOf(base.path);
        if (vanillaLook.isPresent()) {
            return ResourceIds.of(MINECRAFT_NAMESPACE, ITEM_FOLDER + vanillaLook.get());
        }
        return itemTexture(base);
    }

    /** The vanilla texture a fixed food is drawn over, with the cooked overlay on top. */
    public static ResourceLocation vanillaLookTexture(FixedFood food) {
        return ResourceIds.of(MINECRAFT_NAMESPACE, ITEM_FOLDER + food.defaults.cookedLookOf().orElseThrow());
    }

    /** The sprite the client makes for a food drawn over a vanilla texture: {@code impactsfood:item/styled/cooked_pufferfish}. */
    public static ResourceLocation cookedLookSprite(FixedFood food) {
        return ResourceIds.of(FoodMod.MOD_ID, STYLED_FOLDER + food.itemPath);
    }

    /** The overlay that marks a vanilla texture as cooked: the roasted style's toast marks. */
    public static ResourceLocation cookedLookOverlay() {
        return styleOverlay(FoodStyle.TOASTED);
    }

    private static ResourceLocation itemTexture(FoodBase base) {
        ResourceLocation baseId = ResourceIds.itemId(base.baseItem());
        return ResourceIds.of(baseId.getNamespace(), ITEM_FOLDER + baseId.getPath());
    }

    private static Optional<String> cookedLookOf(String itemPath) {
        return Arrays.stream(FixedFood.values()).filter(food -> food.itemPath.equals(itemPath)).findFirst().flatMap(food -> food.defaults.cookedLookOf());
    }

    /** The style's shared overlay, a texture file: {@code impactsfood:item/overlay/dried}. */
    public static ResourceLocation styleOverlay(FoodStyle style) {
        return ResourceIds.of(FoodMod.MOD_ID, OVERLAY_FOLDER + style.prefix);
    }

    /** The sprite the client makes for one styled food: {@code impactsfood:item/styled/toasted_cooked_beef}. */
    public static ResourceLocation overlaySprite(FoodBase base, FoodStyle style) {
        return ResourceIds.of(FoodMod.MOD_ID, STYLED_FOLDER + style.itemPath(base));
    }
}
