package millo.wynnartisan.artisan.gui.widgets;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.api.WynnSkill;
import millo.wynnartisan.artisan.gui.wrappers.IngredientStackWrapper;
import millo.wynnartisan.artisan.gui.wrappers.ItemStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ContainerWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ItemListWidget<E extends ItemStackWrapper> extends ContainerWidget {

    private final ArrayList<E> itemStacks = new ArrayList<>();
    private final List<Widget> items;

    private Consumer<E> onClickListener;

    public ItemListWidget(int x, int y, int w, int h) {
        super(x, y, w, h, Text.literal("Item List"));

        items = new ArrayList<>();
    }

    public void setItems(List<E> newItems) {
        itemStacks.clear();
        itemStacks.addAll(newItems);
        items.clear();

        int currentX = getX();
        int currentY = getY();
        int itemSize = 20;

        for (ItemStackWrapper stack : itemStacks) {
            Widget itemWidget = stack.createWidget(currentX, currentY);
            items.add(itemWidget);

            currentX += itemWidget.getWidth() + 2;
            if (currentX + itemSize > getX() + getWidth()) {
                currentX = getX();
                currentY += itemWidget.getHeight() + 2;
            }
        }

        this.refreshScroll();
    }


    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean bl = this.checkScrollbarDragged(mouseX, mouseY, button);

        for (int i = 0; i < items.size(); i++) {
            Widget item = items.get(i);
            if (item instanceof ClickableWidget widget) {
                if (widget.isMouseOver(mouseX, mouseY)) {
                    if (onClickListener != null) {
                        onClickListener.accept(itemStacks.get(i));
                    }
                    return true;
                }
            }
        }

        return bl;
    }

    @Override
    public List<? extends Element> children() {
        return List.of();
    }

    @Override
    protected int getContentsHeightWithPadding() {
        int height = 0;
        for (Widget item : items) {
            height += item.getHeight();
        }
        return height;
    }

    @Override
    protected double getDeltaYPerScroll() {
        return 4;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Widget item : items) {
            if (item instanceof Drawable widget) {
                widget.render(context, mouseX, mouseY, delta);
            }
        }
    }


    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

    public void setOnClickListener(Consumer<E> onClickListener) {
        this.onClickListener = onClickListener;
    }

    public int getCount() {
        return itemStacks.size();
    }

    public ArrayList<E> getItemStacks() {
        return itemStacks;
    }
}
