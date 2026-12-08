package top.xfunny.mod.lift;

/** Java 8-compatible test patterns for all supported Minecraft versions. */
final class DotTestData {
    private DotTestData() { }

    static String repeat(String value, int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) result.append(value);
        return result.toString();
    }
}
