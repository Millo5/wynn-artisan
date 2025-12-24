package millo.wynnartisan.artisan.gui.widgets;

import millo.wynnartisan.WynnArtisan;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public abstract class ArtisanClickableWidget extends ClickableWidget {
    public ArtisanClickableWidget(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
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



    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
}
