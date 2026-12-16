package com.miashs.fluentlyenglish.utils;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ChatbotHelper {

    public interface ChatCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public static void sendMessage(String message, ChatCallback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL("http://192.168.100.34:3000/chat");
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(60000);

                JSONObject json = new JSONObject();
                json.put("message", message);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(json.toString().getBytes("UTF-8"));
                }

                int status = connection.getResponseCode();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                status >= 200 && status < 300
                                        ? connection.getInputStream()
                                        : connection.getErrorStream()
                        )
                );

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                JSONObject response = new JSONObject(result.toString());

                if (status >= 200 && status < 300) {
                    callback.onSuccess(response.getString("reply"));
                } else {
                    callback.onError(response.optString("error", "Server error"));
                }

            } catch (Exception e) {
                callback.onError("Connection error: " + e.getMessage());

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }
}