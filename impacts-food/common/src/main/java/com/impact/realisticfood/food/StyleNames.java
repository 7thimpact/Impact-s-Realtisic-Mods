package com.impact.realisticfood.food;

import java.util.Optional;

/**
 * The display names of one base food's styled versions. Most follow the base's short name ("Roasted Beef", "Seared
 * Beef"); the table overrides the ones with names of their own ("Beef Jerky", "Poached Cod").
 */
public record StyleNames(String shortName, Optional<String> driedName, Optional<String> bakedName, Optional<String> boiledName,
                         boolean hasDried) {
    static StyleNames of(String shortName) {
        return new StyleNames(shortName, Optional.empty(), Optional.empty(), Optional.empty(), true);
    }

    StyleNames dried(String name) {
        return new StyleNames(shortName, Optional.of(name), bakedName, boiledName, hasDried);
    }

    StyleNames baked(String name) {
        return new StyleNames(shortName, driedName, Optional.of(name), boiledName, hasDried);
    }

    StyleNames boiled(String name) {
        return new StyleNames(shortName, driedName, bakedName, Optional.of(name), hasDried);
    }

    StyleNames withoutDried() {
        return new StyleNames(shortName, driedName, bakedName, boiledName, false);
    }

    /** The styled version's name, or empty when the base has no version in that style (dried kelp has no dried version). */
    public Optional<String> of(FoodStyle style) {
        return switch (style) {
            case TOASTED -> Optional.of("Roasted " + shortName);
            case BAKED -> Optional.of(bakedName.orElse("Baked " + shortName));
            case SEARED -> Optional.of("Seared " + shortName);
            case DRIED -> hasDried ? Optional.of(driedName.orElse("Dried " + shortName)) : Optional.empty();
            case BOILED -> Optional.of(boiledName.orElse("Boiled " + shortName));
        };
    }
}
