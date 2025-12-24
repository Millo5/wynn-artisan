package millo.wynnartisan.artisan.gui.widgets;

import millo.wynnartisan.artisan.gui.ArtisanScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class ContextWidget extends ArtisanClickableWidget {

    private final ButtonWidget[] buttons;
    private ArtisanScreen screen;

    public ContextWidget(int x, int y, int width, ButtonWidget... buttons) {
        super(x, y, width, 20 * buttons.length, Text.literal("Context Widget"));
        this.buttons = buttons;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }
        for (ButtonWidget btn : buttons) {
            if (btn.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        for (ButtonWidget button : buttons) {
            button.render(context, mouseX, mouseY, delta);
        }
    }

    public void setScreen(ArtisanScreen screen) {
        this.screen = screen;
    }

    public ArtisanScreen getScreen() {
        return screen;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int width = 100;
        private final ArrayList<ButtonWidget> buttons = new ArrayList<>();

        public Builder setWidth(int width) {
            this.width = width;
            return this;
        }

        public Builder addButton(Text message, ButtonWidget.PressAction onPress) {
            this.buttons.add(ArtisanButtonWidget.builder(message, onPress).build());
            return this;
        }

        public ContextWidget build(int x, int y) {
            ButtonWidget[] buttons = new ButtonWidget[this.buttons.size()];

            ArrayList<ButtonWidget> buttonWidgets = this.buttons;
            for (int i = 0, buttonWidgetsSize = buttonWidgets.size(); i < buttonWidgetsSize; i++) {
                ButtonWidget button = buttonWidgets.get(i);
                button.setDimensionsAndPosition(this.width, 20, x, y + i * 20);
                buttons[i] = button;
            }
            return new ContextWidget(x, y, this.width, buttons);
        }

    }

}
