package com.impact.realisticfood.food;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Food's own foods with values of their own (each one a config value under {@code foods.<name>}, with these as
 * defaults), as opposed to pieces and styled foods, whose values follow another food. Soups are bowl foods: they stack
 * to 1 and give the bowl back.
 */
public enum FixedFood {
    COOKED_TROPICAL_FISH("cooked_tropical_fish", "Cooked Tropical Fish", Defaults.of(4, 0.6).meat()),
    COOKED_ROTTEN_FLESH("cooked_rotten_flesh", "Cooked Rotten Flesh", Defaults.of(3, 0.3).meat().effect(() -> MobEffects.HUNGER, 0.1, 600)),
    COOKED_PUFFERFISH("cooked_pufferfish", "Cooked Pufferfish", Defaults.of(3, 0.4).cookedLookOf("pufferfish")),
    BAKED_POISONOUS_POTATO("baked_poisonous_potato", "Baked Poisonous Potato", Defaults.of(4, 0.4).cookedLookOf("poisonous_potato")),
    COOKED_SPIDER_EYE("cooked_spider_eye", "Cooked Spider Eye", Defaults.of(3, 0.4).meat().cookedLookOf("spider_eye")),
    FRIED_EGG("fried_egg", "Fried Egg", Defaults.of(3, 0.6)),
    BOILED_EGG("boiled_egg", "Boiled Egg", Defaults.of(4, 0.6)),
    DOUGH_BUN("dough_bun", "Dough Bun", Defaults.of(3, 0.6)),
    FLATBREAD("flatbread", "Flatbread", Defaults.of(4, 0.6)),
    DUMPLING("dumpling", "Dumpling", Defaults.of(4, 0.6)),
    BURNT_FOOD("burnt_food", "Burnt Scraps", Defaults.of(1, 0.1).effect(() -> MobEffects.CONFUSION, 0.5, 100)),
    MUSH("mush", "Mushy Glob", Defaults.of(2, 0.2).eatTicks(16)),
    BONE_BROTH("bone_broth", "Bone Broth", Defaults.of(3, 0.6).bowl().effect(() -> MobEffects.REGENERATION, 1.0, 100)),
    HEARTY_STEW("hearty_stew", "Hearty Stew", Defaults.of(8, 0.6).bowl()),
    FISH_SOUP("fish_soup", "Fish Soup", Defaults.of(6, 0.6).bowl()),
    PORRIDGE("porridge", "Porridge", Defaults.of(5, 0.6).bowl()),
    WATERY_SOUP("watery_soup", "Watery Soup", Defaults.of(2, 0.1).bowl()),
    ROTTEN_FOOD("rotten_food", "Rotten Food", Defaults.of(1, 0.1).effect(() -> MobEffects.HUNGER, 0.8, 600)),
    SPOILED_STEW("spoiled_stew", "Spoiled Stew", Defaults.of(2, 0.1).bowl().effect(() -> MobEffects.HUNGER, 0.8, 600));

    public final String itemPath;
    public final String displayName;
    public final Defaults defaults;

    FixedFood(String itemPath, String displayName, Defaults defaults) {
        this.itemPath = itemPath;
        this.displayName = displayName;
        this.defaults = defaults;
    }

    /** The config section name: the item path in camel case, such as {@code boiledEgg}. */
    public String configKey() {
        StringBuilder key = new StringBuilder();
        boolean isWordStart = false;
        for (char character : itemPath.toCharArray()) {
            if (character == '_') {
                isWordStart = true;
                continue;
            }
            key.append(isWordStart ? Character.toUpperCase(character) : character);
            isWordStart = false;
        }
        return key.toString();
    }

    /** A food's default values. Each one is a config value; these are the spec's numbers. */
    public record Defaults(int hunger, double saturation, boolean isMeat, int eatTicks, boolean isBowlFood, Optional<Effect> effect,
                           Optional<String> cookedLookOf) {
        private static final int VANILLA_EAT_TICKS = 32;

        static Defaults of(int hunger, double saturation) {
            return new Defaults(hunger, saturation, false, VANILLA_EAT_TICKS, false, Optional.empty(), Optional.empty());
        }

        Defaults meat() {
            return new Defaults(hunger, saturation, true, eatTicks, isBowlFood, effect, cookedLookOf);
        }

        Defaults eatTicks(int ticks) {
            return new Defaults(hunger, saturation, isMeat, ticks, isBowlFood, effect, cookedLookOf);
        }

        Defaults bowl() {
            return new Defaults(hunger, saturation, isMeat, eatTicks, true, effect, cookedLookOf);
        }

        Defaults effect(Supplier<MobEffect> type, double chance, int ticks) {
            return new Defaults(hunger, saturation, isMeat, eatTicks, isBowlFood, Optional.of(new Effect(type, chance, ticks)), cookedLookOf);
        }

        /** Drawn as a vanilla item's texture with cooked marks over it, instead of a texture of its own. */
        Defaults cookedLookOf(String vanillaItemPath) {
            return new Defaults(hunger, saturation, isMeat, eatTicks, isBowlFood, effect, Optional.of(vanillaItemPath));
        }
    }

    /** An effect eating the food can give: Burnt Food's Nausea, Bone Broth's Regeneration. */
    public record Effect(Supplier<MobEffect> type, double defaultChance, int defaultTicks) {
    }
}
