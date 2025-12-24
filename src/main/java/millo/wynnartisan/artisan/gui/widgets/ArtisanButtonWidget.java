package millo.wynnartisan.artisan.gui.widgets;

import millo.wynnartisan.WynnArtisan;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ArtisanButtonWidget extends ButtonWidget {

    protected ArtisanButtonWidget(int x, int y, int width, int height, Text message, PressAction onPress, NarrationSupplier narrationSupplier) {
        super(x, y, width, height, message, onPress, narrationSupplier);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible) {
            if (this.isValidClickButton(button)) {
                boolean bl = this.isMouseOver(mouseX, mouseY);
                if (bl) {
                    WynnArtisan.playClickSound();
                    this.onClick(mouseX, mouseY);
                    return true;
                }
            }

        }
        return false;
    }

    public static Builder builder(Text message, PressAction onPress) {
        return new Builder(message, onPress);
    }

    public static class Builder extends ButtonWidget.Builder {
        private final PressAction onPress;
        public Builder(Text message, PressAction onPress) {
            super(message, onPress);
            this.onPress = onPress;
        }

        @Override
        public Builder dimensions(int x, int y, int width, int height) {
            super.dimensions(x, y, width, height);
            return this;
        }

        public ArtisanButtonWidget build() {
            ButtonWidget button = super.build();
            ArtisanButtonWidget buttonWidget = new ArtisanButtonWidget(
                    button.getX(),
                    button.getY(),
                    button.getWidth(),
                    button.getHeight(),
                    button.getMessage(),
                    this.onPress,
                    DEFAULT_NARRATION_SUPPLIER
            );
            buttonWidget.setTooltip(button.getTooltip());
            return buttonWidget;
        }
    }

}

