package com.enderdevelopment.plugin;

import org.bukkit.Material;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * The six permanent races. Each race carries its icon, description and
 * the permanent potion effects applied to the player.
 */
public enum Race {
    WOLF("Wolf", Material.BONE, "Swift pack hunter",
            "+15% melee damage, Speed II",
            List.of(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 1, true, false, true))),
    FOX("Fox", Material.SWEET_BERRIES, "Clever scavenger",
            "Night vision, no fall damage, luck",
            List.of(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.LUCK, PotionEffect.INFINITE_DURATION, 0, true, false, true))),
    BEAR("Bear", Material.HONEYCOMB, "Mountain giant",
            "Strength, Resistance I, +4 hearts",
            List.of(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.HEALTH_BOOST, PotionEffect.INFINITE_DURATION, 1, true, false, true))),
    RABBIT("Rabbit", Material.RABBIT_FOOT, "Meadow jumper",
            "Jump Boost II, Speed I, no fall damage",
            List.of(new PotionEffect(PotionEffectType.JUMP_BOOST, PotionEffect.INFINITE_DURATION, 1, true, false, true),
                    new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 0, true, false, true))),
    TURTLE("Turtle", Material.TURTLE_SCUTE, "Coastal guardian",
            "Water breathing, Resistance I, slow but tough",
            List.of(new PotionEffect(PotionEffectType.WATER_BREATHING, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.SLOWNESS, PotionEffect.INFINITE_DURATION, 0, true, false, true))),
    PARROT("Parrot", Material.FEATHER, "Sky companion",
            "Slow falling, no fall damage, Jump Boost I",
            List.of(new PotionEffect(PotionEffectType.SLOW_FALLING, PotionEffect.INFINITE_DURATION, 0, true, false, true),
                    new PotionEffect(PotionEffectType.JUMP_BOOST, PotionEffect.INFINITE_DURATION, 0, true, false, true)));

    private final String displayName;
    private final Material icon;
    private final String role;
    private final String ability;
    private final List<PotionEffect> effects;

    Race(String displayName, Material icon, String role, String ability, List<PotionEffect> effects) {
        this.displayName = displayName;
        this.icon = icon;
        this.role = role;
        this.ability = ability;
        this.effects = effects;
    }

    public String displayName() { return displayName; }
    public Material icon() { return icon; }
    public String role() { return role; }
    public String ability() { return ability; }
    public List<PotionEffect> effects() { return effects; }

    /** True when this race cancels fall damage entirely. */
    public boolean ignoresFallDamage() {
        return this == FOX || this == RABBIT || this == PARROT;
    }

    /** Extra melee damage dealt by this race. */
    public double bonusMeleeDamage() {
        return this == WOLF ? 2.0 : 0.0;
    }

    /** Extra max health in hearts granted beyond potion effects. */
    public double bonusHealth() {
        return this == BEAR ? 0.0 : 0.0;
    }

    public static Race fromName(String name) {
        if (name == null) return null;
        for (Race race : values()) {
            if (race.name().equalsIgnoreCase(name) || race.displayName.equalsIgnoreCase(name)) return race;
        }
        return null;
    }
}
