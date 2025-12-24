package millo.wynnartisan.artisan.gui;

import millo.wynnartisan.artisan.gui.widgets.ContextWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.CraftingGridWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public abstract class ArtisanScreen extends Screen {

    public static final int topPadding = 30;
    private ContextWidget contextWidget;
    private Text title;

    private final int color;
    protected ArtisanScreen(Text title, int color) {
        super(title);
        this.title = title;
        this.color = color;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.fill(0, 0, this.width, topPadding, color);
        context.drawHorizontalLine(0, this.width, topPadding, 0xFFFFFFFF);

        context.drawText(textRenderer, title, width / 2 - textRenderer.getWidth(title) / 2, 10, 0xFFFFFF, true);

        if (this.contextWidget != null) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 400);
            this.contextWidget.render(context, mouseX, mouseY, delta);
            context.getMatrices().pop();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.contextWidget != null) {
            if (!this.contextWidget.isMouseOver(mouseX, mouseY)) {
                closeContext();
                return true;
            }
            this.contextWidget.mouseClicked(mouseX, mouseY, button);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public void openContext(ContextWidget contextWidget) {
        this.contextWidget = contextWidget;
        contextWidget.setScreen(this);
        addSelectableChild(contextWidget);
    }

    public void closeContext() {
        if (this.contextWidget != null) {
            remove(this.contextWidget);
            this.contextWidget = null;
        }
    }

    public void setTitle(Text title) {
        this.title = title;
    }
}
