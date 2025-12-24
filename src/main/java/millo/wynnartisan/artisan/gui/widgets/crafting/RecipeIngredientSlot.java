package millo.wynnartisan.artisan.gui.widgets.crafting;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.IngredientsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class RecipeIngredientSlot extends IngredientSlot {

    private static WynnIngredient clipboardIngredient = null;
    private static RecipeIngredientSlot clipboardSlot = null;

    private CraftingGridWidget crafter;
    private int proficiency = 100; // in %

    public RecipeIngredientSlot(CraftingGridWidget crafterScreen, int x, int y) {
        super(x, y);
        this.crafter = crafterScreen;
    }

    public void setProficiency(int proficiency) {
        this.proficiency = proficiency;
    }

    public int getProficiency() {
        return proficiency;
    }

    public void modifyProficiency(int delta) {
        this.proficiency += delta;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderWidget(context, mouseX, mouseY, delta);

        if (clipboardSlot == this && clipboardIngredient == this.getIngredient()) {
            if (Screen.hasShiftDown()) {
                context.drawBorder(getX(), getY(), width, height, 0xFF22FF22);
            }
        }

        int color = 0xFFFFFF;
        if (proficiency > 100) {
            color = 0x00FF00;
        } else if (proficiency < 100) {
            color = 0xFF0000;
        }


        Text text = Text.literal(proficiency + "%").withColor(color);
        context.drawText(WynnArtisan.MC.textRenderer, text,
                this.getX() + (this.width - WynnArtisan.MC.textRenderer.getWidth(text)) / 2,
                this.getY() + this.height + 2,
                0xFFFFFF, false);

        if (getStack().isEmpty()) {
            context.getMatrices().push();
            context.getMatrices().translate(1, 1, 0);
            context.fill(this.getX() + width / 2 - 1, this.getY() + 5,
                    this.getX() + width / 2, this.getY() + height - 6,
                    0xFF444444);

            context.fill(this.getX() + 5, this.getY() + height / 2 - 1,
                    this.getX() + width - 6, this.getY() + height / 2,
                    0xFF444444);
            context.getMatrices().pop();

            context.fill(this.getX() + width / 2 - 1, this.getY() + 5,
                    this.getX() + width / 2, this.getY() + height - 6,
                    0xFFFFFFFF);
            context.fill(this.getX() + 5, this.getY() + height / 2 - 1,
                    this.getX() + width - 6, this.getY() + height / 2,
                    0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible && this.isMouseOver(mouseX, mouseY)) {
            WynnArtisan.playClickSound();

            if (Screen.hasShiftDown()) {
                if (button == 1) {
                    clipboardIngredient = getIngredient();
                    clipboardSlot = this;
                    return true;
                }
                if (button == 0 && clipboardIngredient != null) {
                    setIngredient(clipboardIngredient);
                    crafter.updateResult();
                    return true;
                }
            }

            if (button == 1) {
                setIngredient(null);
                crafter.updateResult();
                return true;
            }

            if (button == 0) {
                // open ingredient selection GUI
                IngredientsScreen screen = new IngredientsScreen(MinecraftClient.getInstance().currentScreen, this);
                MinecraftClient.getInstance().setScreen(screen);
                return true;
            }
        }
        return false;
    }

    public CraftingGridWidget getCrafter() {
        return crafter;
    }

    @Override
    public void setIngredient(WynnIngredient ingredient) {
        if (ingredient != null) {
            if (crafter.getTargetItem() == null || !ingredient.skill.contains(crafter.getTargetItem().getSkill())) ingredient = null;
        }
        super.setIngredient(ingredient);
    }

    public void update() {
        if (getIngredient() == null) {
            setStack(ItemStack.EMPTY);
            return;
        }
        setStack(getIngredient().getDisplayStack(proficiency));
    }
}
