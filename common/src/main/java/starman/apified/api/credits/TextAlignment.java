package starman.apified.api.credits;

@SuppressWarnings("unused")
public enum TextAlignment {
    LEFT,
    CENTER,
    RIGHT;

    public int resolveX(int left, int width, int textWidth) {
        return switch (this) {
            case LEFT -> left;
            case CENTER -> left + (width - textWidth) / 2;
            case RIGHT -> left + Math.max(0, width - textWidth);
        };
    }
}