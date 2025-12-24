package millo.wynnartisan;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import millo.wynnartisan.api.WynnAPI;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.system.Queue;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.resource.ResourceManager;
import net.minecraft.sound.SoundEvents;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Map;

public class WynnArtisan implements ModInitializer {

    public static final Gson GSON = new Gson();

    public static final MinecraftClient MC = MinecraftClient.getInstance();
    public static final Queue TASK_QUEUE = new Queue();

    public static void playClickSound() {
        MC.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, 1.0f));
    }

    @Override
    public void onInitialize() {
        WynnItems.loadLegacyResources(getClass());

        WynnAPI.get().fetchItems(() -> {});
    }


}
