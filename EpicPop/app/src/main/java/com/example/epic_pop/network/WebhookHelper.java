package com.example.epic_pop.network;

import com.example.epic_pop.models.Reto;
import com.google.gson.Gson;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.List;

public class WebhookHelper {
    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public static boolean postStats(String webhookUrl, String username, List<String> addedChallenges, List<DayStatsPayload> statsByDay) {
        Payload payload = new Payload(username, addedChallenges, statsByDay);
        String json = gson.toJson(payload);
        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(webhookUrl)
                .post(body)
                .build();

        try (Response resp = client.newCall(request).execute()) {
            return resp.isSuccessful();
        } catch (IOException e) {
            // Podríamos loggear el error si se desea
            return false;
        }
    }

    // Payload POJOs
    public static class Payload {
        public String username;
        public List<String> addedChallenges;
        public List<DayStatsPayload> statsByDay;

        public Payload(String username, List<String> addedChallenges, List<DayStatsPayload> statsByDay) {
            this.username = username;
            this.addedChallenges = addedChallenges;
            this.statsByDay = statsByDay;
        }
    }

    public static class DayStatsPayload {
        public String date; // YYYY-MM-DD
        public int completed;
        public int pending;
        public int inProgress;

        public DayStatsPayload(String date, int completed, int pending, int inProgress) {
            this.date = date;
            this.completed = completed;
            this.pending = pending;
            this.inProgress = inProgress;
        }
    }
}

