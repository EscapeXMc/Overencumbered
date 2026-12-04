package com.xryloth.overencumbered.weight;

public enum Tier {
    LIGHT,
    OVERBURDENED,
    CRUSHED;


    public static Tier of(double ratio, double overburdenedThreshold, double crushedThreshold) {
        if (ratio >= crushedThreshold) {
            return CRUSHED;
        }
        if (ratio >= overburdenedThreshold) {
            return OVERBURDENED;
        }
        return LIGHT;
    }

    public String label() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "Light";
            case 1 -> "Overburdened";
            case 2 -> "Crushed";
        };
    }

    public String color() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "&a";
            case 1 -> "&e";
            case 2 -> "&c";
        };
    }
}

