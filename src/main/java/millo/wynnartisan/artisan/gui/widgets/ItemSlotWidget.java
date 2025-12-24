package millo.wynnartisan.artisan.gui.widgets;

import millo.wynnartisan.WynnArtisan;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class ItemSlotWidget extends ArtisanClickableWidget {

    private ItemStack stack = ItemStack.EMPTY;
    private boolean alwaysShowTooltip = false;
    private Runnable onClick = null;

    public ItemSlotWidget(int x, int y) {
        super(x, y, 22, 22, Text.literal(""));
    }

    public void setAlwaysShowTooltip(boolean alwaysShowTooltip) {
        this.alwaysShowTooltip = alwaysShowTooltip;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean isHovered = isMouseOver(mouseX, mouseY);

        drawBackground(context);

        int borderColor = isHovered ? 0xFFFFFFFF : 0xFFAAAAAA;
        context.drawBorder(this.getX(), this.getY(), this.width, this.height, borderColor);

        if (!stack.isEmpty()) {
            context.drawItemWithoutEntity(stack, this.getX() + 3, this.getY() + 3);

            if (isHovered && !alwaysShowTooltip) {
                context.drawItemTooltip(WynnArtisan.MC.textRenderer, stack, mouseX, mouseY);
            }
            if (alwaysShowTooltip) {
                context.drawItemTooltip(WynnArtisan.MC.textRenderer, stack, this.getX() + this.width + 2, this.getY());
            }
        }
    }

    protected void drawBackground(DrawContext context) {
        context.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), 0xCC000000);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}


    public ItemStack getStack() {
        return stack;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
    }

    public boolean isTooltipAlwaysShown() {
        return alwaysShowTooltip;
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (onClick != null) {
            onClick.run();
        }
    }
}
