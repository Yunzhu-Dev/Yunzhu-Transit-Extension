package top.xfunny.mod.lift;

public enum LiftCabinDoorType {
    CENTER, SIDE_LEFT, SIDE_RIGHT, CENTER_TELESCOPIC;

    public LiftCabinDoorType next() { return values()[(ordinal() + 1) % values().length]; }

    public String getTranslationKey() {
        return "gui.yte.lift_cabin_door_type_" + name().toLowerCase(java.util.Locale.ROOT);
    }

    public static LiftCabinDoorType fromSerializedName(String value) {
        for (LiftCabinDoorType type : values()) if (type.name().equals(value)) return type;
        return CENTER;
    }
}
