package millo.wynnartisan.artisan.gui.widgets.crafting;

import millo.wynnartisan.api.WynnCraftableItem;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.api.WynnStat;
import millo.wynnartisan.artisan.gui.ArtisanScreen;
import millo.wynnartisan.artisan.gui.CrafterScreen;
import millo.wynnartisan.artisan.gui.widgets.ArtisanClickableWidget;
import millo.wynnartisan.artisan.gui.widgets.ContextWidget;
import millo.wynnartisan.artisan.gui.widgets.ItemSlotWidget;
import millo.wynnartisan.artisan.gui.widgets.tabs.TabBarWidget;
import millo.wynnartisan.artisan.gui.widgets.tabs.TabElement;
import millo.wynnartisan.system.ValueRange;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CraftingGridWidget extends ArtisanClickableWidget implements TabElement {

    private WynnCraftableItem targetItem = WynnCraftableItem.RING;

    private final RecipeIngredientSlot[] ingredients = new RecipeIngredientSlot[6];
    private final ItemSlotWidget resultSlot;
    private final TargetCraftItemWidget targetItemSlot;
    private int targetCraftLevel = 1;

    private ArtisanScreen screen;

    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public CraftingGridWidget(ArtisanScreen screen, int x, int y) {
        super(x, y, 90, 150, Text.literal("Crafting Grid"));
        this.screen = screen;

        for (int i = 0; i < ingredients.length; i++) {
            int col = i % 2;
            int row = i / 2;
            ingredients[i] = new RecipeIngredientSlot(this, x + col * 30, y + 25 + row * 40);
        }

        targetItem = WynnCraftableItem.WAND;

        resultSlot = new ItemSlotWidget(x + 90, y + 100);
        targetItemSlot = new TargetCraftItemWidget(this, targetItem, x + 90, y + 30);
        targetItemSlot.setStack(targetItem.getItemStack());

    }

    public void init() {
        int x = Math.clamp(getX(), TabBarWidget.TAB_BAR_WIDTH, screen.width - 95);
        int y = Math.clamp(getY(), ArtisanScreen.topPadding, screen.height - 120);
        setDimensionsAndPosition(95, 120, x, y);

        y += 5;
        x += 5;

        for (int i = 0; i < ingredients.length; i++) {
            int col = i % 2;
            int row = i / 2;
            ingredients[i].setPosition(x + col * 30, y + row * 40);
        }

        resultSlot.setPosition(x + 60, y + 40);
        targetItemSlot.setPosition(x + 60, y);

    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(getX(), getY(), getRight(), getBottom(), 0x50000000);
        context.drawBorder(getX(), getY(), width, height, 0xFFFFFFFF);

        targetItemSlot.render(context, mouseX, mouseY, delta);
        for (RecipeIngredientSlot ingredientSlot : ingredients) {
            ingredientSlot.render(context, mouseX, mouseY, delta);
        }
        resultSlot.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (targetItemSlot.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        for (RecipeIngredientSlot ingredientSlot : ingredients) {
            if (ingredientSlot.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        if (resultSlot.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (isMouseOver(mouseX, mouseY)) {
            if (button == 0) {
                dragging = true;
                dragOffsetX = (int) mouseX - getX();
                dragOffsetY = (int) mouseY - getY();
                return true;
            }
            if (button == 1) {
                screen.openContext(ContextWidget.builder()
                        .addButton(Text.literal("Copy"), btn -> {
                            CrafterScreen.copyCraftingGrid(this);
                            screen.closeContext();
                        })
                        .addButton(Text.literal("Paste"), btn -> {
                            CrafterScreen.getClipboard().ifPresent(clipboard -> {
                                for (int i = 0; i < ingredients.length; i++) {
                                    putIngredient(clipboard[i], i);
                                }
                                updateResult();
                            });
                            screen.closeContext();
                        })
                        .addButton(Text.literal("Duplicate"), btn -> {
                            ((CrafterScreen) screen).addCraftingGridCopy(this);
                            screen.closeContext();
                        })
                        .addButton(Text.literal("Show Result"), btn -> {
                            resultSlot.setAlwaysShowTooltip(!resultSlot.isTooltipAlwaysShown());
                            screen.closeContext();
                        })
                        .addButton(Text.literal("Delete"), btn -> {
                            ((CrafterScreen) screen).removeCraftingGrid(this);
                            screen.closeContext();
                        })
                        .build((int) mouseX + 1, (int) mouseY)
                );
                return true;
            }
        }

        return false;
    }

    public void putIngredient(WynnIngredient ingredient, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= ingredients.length) return;
        if (ingredient != null && !ingredient.skill.contains(targetItem.getSkill())) return;
        ingredients[slotIndex].setIngredient(ingredient);
        updateResult();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            int newX = (int) mouseX - dragOffsetX;
            int newY = (int) mouseY - dragOffsetY;
            setPosition(newX, newY);
            init();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging) {
            dragging = false;
            return true;
        }
        return false;
    }

    public void updateResult() {

        Map<Short, ValueRange> combinedStats = getCombinedStats();

        ArrayList<Text> lines = new ArrayList<>();
        for (Map.Entry<Short, ValueRange> entry : combinedStats.entrySet()) {
            String statName = WynnItems.getStatNameByIndex(entry.getKey());

            WynnStat.fromString(statName).ifPresentOrElse(
                    rule -> {
                        if (!rule.hideInResult()) {
                            lines.add(rule.getDisplayName(entry.getValue()));
                        }
                    },
                    () -> lines.add(Text.literal(statName + ": " + entry.getValue().toString()))
            );
        }
        ItemStack resultStack = new ItemStack(net.minecraft.item.Items.PAPER);
        resultStack.set(DataComponentTypes.LORE, new LoreComponent(lines));

        resultSlot.setStack(resultStack);
    }


    private @NotNull Map<Short, ValueRange> getCombinedStats() {
        calculateProficiencies();

        Map<Short, ValueRange> combinedStats = new HashMap<>();

        for (RecipeIngredientSlot ingredientSlot : ingredients) {
            WynnIngredient ingredient = ingredientSlot.getIngredient();
            if (ingredient == null) continue;

            for (int i = 0; i < ingredient.idIndices.length; i++) {
                short id = ingredient.idIndices[i];
                ValueRange value = new ValueRange(ingredient.idValuesMin[i], ingredient.idValuesMax[i]);


                WynnStat statRule = WynnStat.fromIndex(id).orElse(null);
                if (statRule == null || statRule.affectedByProficiency()) {
                    value.multiply(ingredientSlot.getProficiency() / 100.0);
                }

                combinedStats.merge(id, value, ValueRange::add);
            }
        }
        return combinedStats;
    }



    private void calculateProficiencies() {
        for (RecipeIngredientSlot ingredient : ingredients) {
            ingredient.setProficiency(100);
        }

        int touchingIndex = WynnItems.getStatIndex("m_touching");
        int notTouchingIndex = WynnItems.getStatIndex("m_not_touching");
        int aboveIndex = WynnItems.getStatIndex("m_above");
        int underIndex = WynnItems.getStatIndex("m_under");
        int leftIndex = WynnItems.getStatIndex("m_left");
        int rightIndex = WynnItems.getStatIndex("m_right");

        for (int i = 0; i < ingredients.length; i++) {
            RecipeIngredientSlot ingredientSlot = ingredients[i];
            int col = i % 2;
            int row = i / 2;

            WynnIngredient ingredient = ingredientSlot.getIngredient();
            if (ingredient == null) continue;

            for (int j = 0; j < ingredient.idIndices.length; j++) {
                short id = ingredient.idIndices[j];
                int value = ingredient.idValuesMax[j];

                if (id == leftIndex && col == 1) {
                    ingredients[i - 1].modifyProficiency(value);
                }
                if (id == rightIndex && col == 0) {
                    ingredients[i + 1].modifyProficiency(value);
                }
                if (id == aboveIndex) {
                    if (row > 0) ingredients[i - 2].modifyProficiency(value);
                    if (row > 1) ingredients[i - 4].modifyProficiency(value);
                }
                if (id == underIndex) {
                    if (row < 2) ingredients[i + 2].modifyProficiency(value);
                    if (row < 1) ingredients[i + 4].modifyProficiency(value);
                }
                if (id == touchingIndex) {
                    if (col == 0) ingredients[i + 1].modifyProficiency(value);
                    if (col == 1) ingredients[i - 1].modifyProficiency(value);
                    if (row > 0) ingredients[i - 2].modifyProficiency(value);
                    if (row < 2) ingredients[i + 2].modifyProficiency(value);
                }
                if (id == notTouchingIndex) {
                    if (row == 0) {
                        ingredients[4].modifyProficiency(value);
                        ingredients[5].modifyProficiency(value);
                        if (col == 0) ingredients[3].modifyProficiency(value);
                        if (col == 1) ingredients[2].modifyProficiency(value);
                    }
                    if (row == 1) {
                        int oppositeCol = col == 0 ? 1 : 0;
                        ingredients[oppositeCol].modifyProficiency(value);
                        ingredients[oppositeCol + 4].modifyProficiency(value);
                    }
                    if (row == 2) {
                        ingredients[0].modifyProficiency(value);
                        ingredients[1].modifyProficiency(value);
                        if (col == 0) ingredients[3].modifyProficiency(value);
                        if (col == 1) ingredients[2].modifyProficiency(value);
                    }
                }
            }
        }

        for (RecipeIngredientSlot ingredient : ingredients) {
            ingredient.update(); // update item tooltips
        }
    }

    public WynnCraftableItem getTargetItem() {
        return targetItem;
    }

    public RecipeIngredientSlot[] getIngredients() {
        return ingredients;
    }

    public void setTargetItem(WynnCraftableItem target) {
        this.targetItem = target;
        targetItemSlot.setTarget(target);
        targetItemSlot.setStack(target.getItemStack());
    }

    public void copyFrom(CraftingGridWidget craftingGridWidget) {
        this.setTargetItem(craftingGridWidget.getTargetItem());
        RecipeIngredientSlot[] otherIngredients = craftingGridWidget.getIngredients();
        for (int i = 0; i < this.ingredients.length; i++) {
            this.putIngredient(otherIngredients[i].getIngredient(), i);
        }
        this.updateResult();
    }

    public void setScreen(CrafterScreen screen) {
        this.screen = screen;
    }
}
