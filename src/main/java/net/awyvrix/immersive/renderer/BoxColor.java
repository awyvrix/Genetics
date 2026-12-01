package net.awyvrix.immersive.renderer;

public record BoxColor(
        float r,
        float g,
        float b
) {

    public static BoxColor cycle(int tick) {
        float hue = (tick & 15) / 16.0f;
        return hsv(hue, 1.0f, 1.0f);
    }

    private static BoxColor hsv(float h, float s, float v) {
        int rgb = java.awt.Color.HSBtoRGB(h, s, v);

        return new BoxColor(
                ((rgb >> 16) & 0xFF) / 255.0f,
                ((rgb >> 8) & 0xFF) / 255.0f,
                (rgb & 0xFF) / 255.0f
        );
    }
}