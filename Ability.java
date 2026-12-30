package dev.greekgods;

/** Six per god, in order: five normal abilities, then the ultimate. */
public enum Ability {
    SOUL_REAPER(God.HADES, 8), SOUL_CHAINS(God.HADES, 14), UNDERWORLD_ARMY(God.HADES, 30), DEATHS_GRASP(God.HADES, 12), SHADOW_TELEPORT(God.HADES, 10), ETERNAL_DEATH(God.HADES, 60),
    DIVINE_LIGHTNING(God.ZEUS, 6), THUNDERSTORM(God.ZEUS, 18), SKY_JUDGMENT(God.ZEUS, 14), WIND_OF_OLYMPUS(God.ZEUS, 12), THUNDER_SPEAR(God.ZEUS, 9), WRATH_OF_OLYMPUS(God.ZEUS, 60),
    TIDAL_CRUSH(God.POSEIDON, 12), TRIDENT_STORM(God.POSEIDON, 9), OCEAN_PRISON(God.POSEIDON, 16), SEAQUAKE(God.POSEIDON, 14), LEVIATHAN_SUMMON(God.POSEIDON, 20), WRATH_OF_THE_DEEP(God.POSEIDON, 60),
    BLOOD_RAGE(God.ARES, 25), WAR_CRY(God.ARES, 12), DIVINE_CLEAVE(God.ARES, 8), ARMY_OF_WAR(God.ARES, 30), BERSERKER_CHARGE(God.ARES, 10), GOD_OF_WAR(God.ARES, 60),
    DIVINE_COUNTER(God.ATHENA, 16), SPEAR_OF_WISDOM(God.ATHENA, 7), TACTICAL_TRAP(God.ATHENA, 18), GOLDEN_GUARDIANS(God.ATHENA, 30), WAR_STRATEGY(God.ATHENA, 12), DIVINE_CONQUEST(God.ATHENA, 60),
    SOLAR_ARROW(God.APOLLO, 7), SUNBURST(God.APOLLO, 11), SOLAR_RAIN(God.APOLLO, 14), LIGHT_DASH(God.APOLLO, 10), SOLAR_PRISON(God.APOLLO, 16), SUPERNOVA(God.APOLLO, 60);

    public final God god;
    public final int cooldown;

    Ability(God god, int cooldown) { this.god = god; this.cooldown = cooldown; }

    public int slot() { return ordinal() % 6; }
    public boolean ultimate() { return slot() == 5; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

    public String display() {
        if (this == DEATHS_GRASP) return "Death's Grasp";
        StringBuilder out = new StringBuilder();
        for (String word : id().split("_")) {
            if (out.length() > 0) out.append(' ');
            boolean minor = out.length() > 0 && (word.equals("of") || word.equals("the"));
            out.append(minor ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return out.toString();
    }
}
