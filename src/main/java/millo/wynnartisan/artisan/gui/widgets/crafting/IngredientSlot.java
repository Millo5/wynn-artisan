package millo.wynnartisan.artisan.gui.widgets.crafting;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.widgets.ItemSlotWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class IngredientSlot extends ItemSlotWidget {

    private WynnIngredient ingredient;

    public IngredientSlot(int x, int y) {
        super(x, y);
    }

    public void setIngredient(WynnIngredient ingredient) {
        this.ingredient = ingredient;
        setStack(ingredient == null ? ItemStack.EMPTY : ingredient.getDisplayStack());
    }

    public WynnIngredient getIngredient() {
        return ingredient;
    }

    @Override
    protected void drawBackground(DrawContext context) {
        int color = 0xCC333333;

        if (ingredient != null) {
            color = ingredient.getTierColor();
        }

        context.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), color);
    }
}
