package millo.wynnartisan.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import millo.wynnartisan.WynnArtisan;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WynnAPI {

    private static final WynnAPI INSTANCE = new WynnAPI();

    private final String BASE_URL = "https://api.wynncraft.com/v3";

    public static WynnAPI get() {
        return INSTANCE;
    }

    private boolean isFetchingItems = false;
    public void fetchItems(Runnable onComplete) {
        if (isFetchingItems) return;

        String URL = BASE_URL + "/item/database?fullResult";
        WynnArtisan.TASK_QUEUE.enqueue(() -> {
            try {
                isFetchingItems = true;
                String jsonString = fetchString(URL);

                JsonObject json = JsonParser.parseString(jsonString).getAsJsonObject();

                WynnItems.loadFromJson(json);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                isFetchingItems = false;
            }

            WynnArtisan.MC.submit(onComplete);
        });
    }

    private JsonObject fetchJsonFromUrl(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } finally {
            conn.disconnect();
        }
    }

    private String fetchString(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        StringBuilder result = new StringBuilder();
        try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
            int read;
            char[] buffer = new char[1024];
            while ((read = reader.read(buffer, 0, buffer.length)) != -1) {
                result.append(buffer, 0, read);
            }
        } finally {
            conn.disconnect();
        }
        return result.toString();
    }

}
