package millo.wynnartisan.artisan.gui.widgets.filters;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.api.WynnStat;
import millo.wynnartisan.artisan.gui.widgets.ArtisanButtonWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientsFiltersWidget;
import millo.wynnartisan.system.ValueRange;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.Optional;

public class IdentificationFilter extends IngredientFilter {

    private int importance = 0;
    private int idIndex = 0;

    private ArtisanButtonWidget importanceButton;
    private Text idName;

    public IdentificationFilter(IngredientsFiltersWidget screen, int width, WynnStat stat) {
        super(screen, 0, 0, width, 20);

        idIndex = WynnItems.getStatIndex(stat.name().toLowerCase());
        idName = stat.getDisplayName();

        importanceButton = ArtisanButtonWidget.builder(Text.literal("0"), button -> {})
                .dimensions(5, 5, 20, 20)
                .build();
    }


    @Override
    public boolean test(WynnIngredient ingredient) {
        if (importance == 0) return true;

        return ingredient.get(idIndex).isPresent();
    }

    public boolean orderByMax(WynnIngredient ingredient, WynnIngredient other) {
        Optional<ValueRange> id = ingredient.get(idIndex);
        if (id.isEmpty()) return false;
        Optional<ValueRange> otherId = other.get(idIndex);
        return otherId.filter(valueRange -> id.get().getMax() > valueRange.getMax()).isPresent();
    }

    public boolean orderByMin(WynnIngredient ingredient, WynnIngredient other) {
        Optional<ValueRange> id = ingredient.get(idIndex);
        if (id.isEmpty()) return false;
        Optional<ValueRange> otherId = other.get(idIndex);
        return otherId.filter(valueRange -> id.get().getMin() < valueRange.getMin()).isPresent();
    }

    public int getImportance() {
        return importance;
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        importanceButton.setX(x);
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        importanceButton.setY(y);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (importanceButton.isMouseOver(mouseX, mouseY)) {
            WynnArtisan.playClickSound();

            if (button == 0) importance++;
            else if (button == 1) importance--;
            importance = Math.max(-9, Math.min(9, importance));

            int color;
            if (importance > 0) {
                color = 0x00FF00;
            } else if (importance < 0) {
                color = 0xFF0000;
            } else {
                color = 0xFFFFFF;
            }

            importanceButton.setMessage(Text.literal((importance > 0 ? "+" : "") + importance).styled(style -> style.withColor(color)));
            getFilterWidget().applyFilters();
            return false;
        }
        return false;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        importanceButton.render(context, mouseX, mouseY, delta);

        context.drawText(
                WynnArtisan.MC.textRenderer,
                idName,
                getX() + 25,
                getY() + 5,
                0xFFFFFF,
                true
        );
    }


}
