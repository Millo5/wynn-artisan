package millo.wynnartisan.artisan.gui.widgets.crafting;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.api.WynnSkill;
import millo.wynnartisan.api.WynnStat;
import millo.wynnartisan.api.util.WynnStatCategory;
import millo.wynnartisan.artisan.gui.IngredientsScreen;
import millo.wynnartisan.artisan.gui.Style;
import millo.wynnartisan.artisan.gui.widgets.ItemListWidget;
import millo.wynnartisan.artisan.gui.widgets.filters.FilterGroup;
import millo.wynnartisan.artisan.gui.widgets.filters.IdentificationFilter;
import millo.wynnartisan.artisan.gui.widgets.filters.IngredientFilter;
import millo.wynnartisan.artisan.gui.widgets.filters.LevelFilter;
import millo.wynnartisan.artisan.gui.wrappers.IngredientStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;

public class IngredientsFiltersWidget extends ClickableWidget {

    private ItemListWidget<IngredientStackWrapper> itemList;

    private ArrayList<Drawable> elements = new ArrayList<>();
    private TextFieldWidget searchField;

    private String searchText = "";
    private final WynnSkill skill;
    private ArrayList<IngredientFilter> filters = new ArrayList<>();

    private float scrollAmount = 0f;
    private float targetScrollAmount = 0f;
    private float maxScroll = 0f;


    IngredientsScreen screen;
    public IngredientsFiltersWidget(IngredientsScreen ingredientsScreen, int x, int y, int width, int height, ItemListWidget<IngredientStackWrapper> itemList, WynnSkill skill) {
        super(x, y, width, height, Text.literal("Ingredients Filters"));
        this.itemList = itemList;
        this.skill = skill;
        this.screen = ingredientsScreen;

        searchField = new TextFieldWidget(WynnArtisan.MC.textRenderer, getX() + 5, getY() + 5, getWidth() - 10, 20, Text.literal("Search"));
        searchField.setChangedListener((s) -> {
            this.searchText = s.toLowerCase();
            applyFilters();
        });
        searchField.setPlaceholder(Text.literal("Search... (Ctrl+F)").setStyle(Style.COMMENT.getStyle()));
        elements.add(searchField);

        LevelFilter levelFilter = new LevelFilter(this, getWidth());
        filters.add(levelFilter);
        elements.add(levelFilter);

        for (WynnStatCategory category : WynnStatCategory.values()) {
            FilterGroup group = new FilterGroup(this, Text.translatable("wynnartisan.category."+category.name().toLowerCase()), getX(), getY(), getWidth());
            for (WynnStat stat : category.stats) {
                IngredientFilter filter = new IdentificationFilter(this, getWidth(), stat);
                group.addFilter(filter);
                filters.add(filter);
            }
            filters.add(group);
            elements.add(group);
        }

        int yy = getY() + 30;
        for (Drawable filter : elements) {
            if (filter instanceof Widget w) {
                w.setPosition(getX() + 5, yy);
                yy += w.getHeight() + 5;
            }
        }

        maxScroll = Math.max(0, yy - getY() - getHeight());

        setScroll(0f);
        applyFilters();
    }

    public void updateMaxScroll() {
        int yy = getY() + 30;
        for (Drawable filter : elements) {
            if (filter instanceof Widget w) {
                yy += w.getHeight() + 5;
            }
        }
        maxScroll = Math.max(0, yy - getY() - getHeight());
    }

    public void applyFilters() {
        ArrayList<IngredientStackWrapper> ingredients = new ArrayList<>();
        for (WynnIngredient ingredient : WynnItems.INGREDIENTS) {
            if (!ingredient.skill.contains(skill)) continue;
            if (!searchText.isEmpty()) {
                String ingredientName = ingredient.getDisplayStack().getName().getString().toLowerCase();
                if (!ingredientName.contains(searchText)) {
                    continue;
                }
            }

            boolean matched = false;
            for (IngredientFilter filter : filters) {
                if (!filter.test(ingredient)) {
                    matched = true;
                    break;
                }
            }
            if (matched) continue;

            ingredients.add(new IngredientStackWrapper(ingredient));
        }

        // sort ingredients in order of importance, and what direction

        ArrayList<IngredientFilter> sortedFilters = new ArrayList<>(filters);
        sortedFilters.removeIf(filter -> {
            if (filter instanceof IdentificationFilter identificationFilter) {
                return identificationFilter.getImportance() == 0;
            }
            return false;
        });
        // sort by absolute value of importance
        sortedFilters.sort((a, b) -> {
            if (a instanceof IdentificationFilter identificationFilterA && b instanceof IdentificationFilter identificationFilterB) {
                return Integer.compare(Math.abs(identificationFilterB.getImportance()), Math.abs(identificationFilterA.getImportance()));
            }
            return 0;
        });


        ingredients.sort((a, b) -> {
            for (IngredientFilter filter : sortedFilters) {
                if (filter instanceof IdentificationFilter identificationFilter) {
                    if (identificationFilter.getImportance() > 0) {
                        if (identificationFilter.orderByMax(a.getIngredient(), b.getIngredient())) {
                            return -1;
                        } else if (identificationFilter.orderByMax(b.getIngredient(), a.getIngredient())) {
                            return 1;
                        }
                    } else if (identificationFilter.getImportance() < 0) {
                        if (identificationFilter.orderByMin(a.getIngredient(), b.getIngredient())) {
                            return -1;
                        } else if (identificationFilter.orderByMin(b.getIngredient(), a.getIngredient())) {
                            return 1;
                        }
                    }
                }
            }
            return 0;
        });

        itemList.setItems(ingredients);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {

        // Smooth scroll
        updateMaxScroll();
        scrollAmount = MathHelper.lerp(0.2f, scrollAmount, targetScrollAmount);

        context.fill(getX(), getY(), getRight(), getBottom(), 0xCC000000);
        context.drawVerticalLine(getX(), getY(), getBottom(), 0xFFFFFFFF);

        context.enableScissor(getX(), getY(), getRight(), getBottom());

        int y = getY() + 5 - (int) scrollAmount;
        for (Drawable element : elements) {
            if (element instanceof Widget widget) {
                widget.setPosition(getX()+5, y);
                y += widget.getHeight() + 5;
            }

            element.render(context, mouseX, mouseY, delta);
        }

        context.disableScissor();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!isMouseOver(mouseX, mouseY)) return false;

        setScroll(targetScrollAmount - (float) verticalAmount * 50f);
        return true;
    }

    public void setScroll(float scrollAmount) {
        this.targetScrollAmount = Math.clamp(scrollAmount, 0f, maxScroll);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Drawable element : elements) {
            if (element instanceof ClickableWidget widget) {
                if (widget.mouseClicked(mouseX, mouseY, button)) {
                    screen.setFocused(widget);
                    return false;
                }
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 70 && modifiers == 2) {
            screen.setFocused(searchField);
            return true;
        }
        if (keyCode == 257) {
            if (itemList.getCount() == 1) {
                screen.getIngredientSlot().setIngredient(itemList.getItemStacks().getFirst().getIngredient());
                screen.getIngredientSlot().getCrafter().updateResult();
                screen.close();
                return true;
            }
        }

        return false;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

    public void setFocused(Element widget) {
        screen.setFocused(widget);
    }
}
