package millo.wynnartisan.api;

public enum WynnSkill {
    SCRIBING,
    JEWELING,
    ALCHEMISM,
    COOKING,
    WEAPONSMITHING,
    TAILORING,
    WOODWORKING,
    ARMOURING;

    public static WynnSkill fromString(String skillName) {
        return switch (skillName.toLowerCase()) {
            case "scribing" -> SCRIBING;
            case "jeweling" -> JEWELING;
            case "alchemism" -> ALCHEMISM;
            case "cooking" -> COOKING;
            case "weaponsmithing" -> WEAPONSMITHING;
            case "tailoring" -> TAILORING;
            case "woodworking" -> WOODWORKING;
            case "armouring" -> ARMOURING;
            default -> throw new IllegalArgumentException("Unknown skill name: " + skillName);
        };
    }
}
