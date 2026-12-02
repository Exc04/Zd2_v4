package com.example.zd2_v4;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Получение ближайшего праздника с публичного API date.nager.at.
 * Ответ приходит в формате JSON, названия праздников — на русском.
 */
public class HolidayApi {

    public interface Callback {
        void onSuccess(String text);

        void onError(String message);
    }

    private static final String ENDPOINT =
            "https://date.nager.at/api/v3/NextPublicHolidays/RU";
    private static final String ERROR_MESSAGE =
            "Не удалось загрузить праздники. Проверьте интернет.";
    private static final String TAG = "HolidayApi";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void fetch(final Callback callback) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONArray holidays = new JSONArray(request(ENDPOINT));
                    if (holidays.length() == 0) {
                        throw new IllegalStateException("Пустой ответ API");
                    }

                    JSONObject first = holidays.getJSONObject(0);
                    String name = first.optString("localName", "").trim();
                    if (name.isEmpty()) {
                        throw new IllegalStateException("Нет названия праздника");
                    }
                    final String text = name + " — " + formatDate(first.optString("date", ""));

                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(text);
                        }
                    });
                } catch (final Exception exception) {
                    Log.e(TAG, "Не удалось получить праздники", exception);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(ERROR_MESSAGE);
                        }
                    });
                }
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private String formatDate(String isoDate) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("dd.MM.yyyy", Locale.US);
            return output.format(input.parse(isoDate));
        } catch (Exception exception) {
            return isoDate;
        }
    }

    private String request(String address) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cache-Control", "no-cache");
            connection.setRequestProperty("User-Agent", "OrganizerApp/1.0 (Android)");

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + code);
            }

            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
            }
            return builder.toString();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
