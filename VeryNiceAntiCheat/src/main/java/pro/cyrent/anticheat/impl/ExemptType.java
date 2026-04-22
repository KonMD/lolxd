package pro.cyrent.anticheat.impl;

public enum ExemptType {
    VEHICLE(false),
    VELOCITY(false),
    PISTON(false),
    TELEPORT(false),
    BOAT(false),
    FLIGHT(false),
    SLIME(false),
    CHUNK(false);

    private final boolean enabled;

    ExemptType(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public static boolean isExempt(ExemptType type) {
        return type.isEnabled();
    }
}