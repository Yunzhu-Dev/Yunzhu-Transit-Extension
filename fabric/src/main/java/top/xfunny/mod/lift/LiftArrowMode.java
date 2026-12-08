package top.xfunny.mod.lift;

public enum LiftArrowMode {
    STANDARD("gui.yte.lift_arrow_mode_standard", DisplayDirectionMode.LATCH_UNTIL_DOOR_CLOSE),
    OFF_ON_ARRIVAL("gui.yte.lift_arrow_mode_off_on_arrival", DisplayDirectionMode.MTR_DEFAULT),
    OFF_WHEN_BRAKING("gui.yte.lift_arrow_mode_off_when_braking", DisplayDirectionMode.OFF_WHEN_BRAKING);

    private final String translationKey;
    private final DisplayDirectionMode directionMode;

    LiftArrowMode(String translationKey, DisplayDirectionMode directionMode) {
        this.translationKey = translationKey;
        this.directionMode = directionMode;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public LiftArrowMode next() {
        final LiftArrowMode[] modes = values();
        return modes[(ordinal() + 1) % modes.length];
    }

    public DisplayDirectionMode getDirectionMode() {
        return directionMode;
    }

    public static LiftArrowMode fromSerializedName(String name) {
        try {
            return name == null ? STANDARD : valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return STANDARD;
        }
    }
}
