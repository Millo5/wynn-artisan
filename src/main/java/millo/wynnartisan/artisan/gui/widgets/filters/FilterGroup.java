package millo.wynnartisan.artisan.gui.widgets.filters;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.widgets.ArtisanButtonWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientsFiltersWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;

public class FilterGroup extends IngredientFilter {

    ArrayList<IngredientFilter> filters = new ArrayList<>();

    ArtisanButtonWidget button;

    private boolean expanded = false;
    private float totalExpandedHeight = 0f;
    private float expandedHeight = 0f;

    public FilterGroup(IngredientsFiltersWidget screen, Text title, int x, int y, int width) {
        super(screen, x, y, width, 20);

        button = ArtisanButtonWidget.builder(title, b -> {
            expanded = !expanded;
        })
                .dimensions(x + 5, y, width - 10, 20)
                .build();
    }

    public void addFilter(IngredientFilter filter) {
        filters.add(filter);
        totalExpandedHeight += filter.getHeight() + 5;
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        button.setY(y);

        int currentY = y + 25;
        for (IngredientFilter filter : filters) {
            filter.setY(currentY);
            currentY += filter.getHeight() + 5;
        }
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        button.setX(x);
        for (IngredientFilter filter : filters) {
            filter.setX(x);
        }
    }

    @Override
    public int getHeight() {
        return super.getHeight() + (int)expandedHeight;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.button.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (expandedHeight > 0 && mouseY >= getY() + 20 && mouseY <= getY() + 20 + expandedHeight) {
            for (IngredientFilter filter : filters) {
                if (filter.mouseClicked(mouseX, mouseY, button)) {
                    return false;
                }
            }
        }
        return false;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        expandedHeight = MathHelper.lerp(delta, expandedHeight, expanded ? totalExpandedHeight : 0f);

        button.render(context, mouseX, mouseY, delta);

        if (expandedHeight > 0.1f) {
            context.enableScissor(getX(), getY(), getRight(), getBottom() + 5);
            for (IngredientFilter filter : filters) {
                filter.render(context, mouseX, mouseY, delta);
            }
            context.disableScissor();
        }
    }

    @Override
    public boolean test(WynnIngredient ingredient) {
        for (IngredientFilter filter : filters) {
            if (!filter.test(ingredient)) {
                return false;
            }
        }
        return true;
    }

}
