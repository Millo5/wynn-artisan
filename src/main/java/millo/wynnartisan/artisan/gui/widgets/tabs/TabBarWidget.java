package millo.wynnartisan.artisan.gui.widgets.tabs;

import millo.wynnartisan.artisan.gui.ArtisanScreen;
import millo.wynnartisan.artisan.gui.widgets.ArtisanClickableWidget;
import millo.wynnartisan.artisan.gui.widgets.ItemSlotWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class TabBarWidget extends ArtisanClickableWidget {

    private final ArrayList<Tab> tabs = new ArrayList<>();
    private int selectedTabIndex = 0;

    ArrayList<ItemSlotWidget> tabSelectionSlots = new ArrayList<>();

    public static final int TAB_BAR_WIDTH = 26;

    public TabBarWidget(ArtisanScreen screen) {
        super(0, 0, screen.width, screen.height, Text.literal("Tab Bar"));
    }

    public void addTab(Tab tab) {
        tabs.add(tab);
    }

    public void init() {
        getSelectedTab().init();

        tabSelectionSlots.clear();
        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            ItemSlotWidget slot = new ItemSlotWidget(2, ArtisanScreen.topPadding + 4 + i * (22 + 4));
            slot.setStack(tab.getIcon());
            final int tabIndex = i;
            slot.setOnClick(() -> selectTab(tabIndex));
            tabSelectionSlots.add(slot);
        }
    }

    public void selectTab(int index) {
        if (index < 0 || index >= tabs.size()) {
            return;
        }

        selectedTabIndex = index;
        getSelectedTab().onSelect();
        init();
    }

    public void selectTab(Tab tab) {
        int index = tabs.indexOf(tab);
        if (index != -1) {
            selectTab(index);
        }
    }

    public Tab getSelectedTab() {
        return tabs.get(selectedTabIndex);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, ArtisanScreen.topPadding+1, TAB_BAR_WIDTH, height, 0xCC000000);
        context.drawVerticalLine(TAB_BAR_WIDTH, ArtisanScreen.topPadding, this.height, 0xFFFFFFFF);

        int index = 0;
        for (ItemSlotWidget slot : tabSelectionSlots) {
            slot.render(context, mouseX, mouseY, delta);
            if (index++ == selectedTabIndex) {
                context.drawBorder(slot.getX(), slot.getY(), slot.getWidth(), slot.getHeight(), 0xFF44FF88);
            }
        }

        getSelectedTab().render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (ItemSlotWidget slot : tabSelectionSlots) {
            if (slot.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return getSelectedTab().mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return getSelectedTab().mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return getSelectedTab().mouseReleased(mouseX, mouseY, button);
    }
}
