package millo.wynnartisan.artisan.gui;

public enum Style {

    COMMENT(0xFF888888, true),
    ;


    private final net.minecraft.text.Style style;
    Style(net.minecraft.text.Style style) {
        this.style = style;
    }

    Style(int color, boolean italic) {
        this.style = net.minecraft.text.Style.EMPTY.withColor(color).withItalic(italic);
    }

    public net.minecraft.text.Style getStyle() {
        return style;
    }
}
