package millo.wynnartisan.artisan.gui.widgets.tabs;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.artisan.gui.ArtisanScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class Tab {

    private final ArrayList<Element> children = new ArrayList<>();


    private final Text title;
    private final ItemStack icon;

    public Tab(Text title, Item icon) {
        this.title = title;
        this.icon = new ItemStack(icon);
        this.icon.set(DataComponentTypes.CUSTOM_NAME, title);
    }

    public ItemStack getIcon() {
        return icon;
    }

    public void add(Element element) {
        getChildren().add(element);
    }

    public void init() {
        for (Element child : getChildren()) {
            if (child instanceof TabElement tabElement) {
                tabElement.init();
            }
        }
    }

    public void onSelect() {
        if (WynnArtisan.MC.currentScreen instanceof ArtisanScreen screen) {
            screen.setTitle(title);
        }
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Element child : getChildren()) {
            if (child instanceof Drawable drawable) {
                drawable.render(context, mouseX, mouseY, delta);
            }
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Element child : getChildren()) {
            if (child.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        for (Element child : getChildren()) {
            if (child.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
                return true;
            }
        }
        return false;
    }


    public ArrayList<Element> getChildren() {
        return children;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Element child : getChildren()) {
            if (child.mouseReleased(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

}
