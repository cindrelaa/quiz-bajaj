package org.example;

import java.net.http.*;
import java.net.URI;
import java.util.*;
import com.google.gson.Gson;

public class Main {

    // 🔁 PUT YOUR ACTUAL REG NO HERE
    static String REG_NO = "RA2311003010816";

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();
        Gson gson = new Gson();

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        int i = 0;

        // 🔁 MUST COMPLETE ALL 10 POLLS (0–9)
        while (i < 10) {

            String url = "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/messages?regNo="
                    + REG_NO + "&poll=" + i;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            String body = response.body();

            System.out.println("RAW RESPONSE: " + body);

            // ✅ Only proceed if valid JSON
            if (body != null && body.startsWith("{")) {

                ApiResponse apiResponse = gson.fromJson(body, ApiResponse.class);

                for (Event e : apiResponse.events) {

                    String key = e.roundId + "_" + e.participant;

                    if (!seen.contains(key)) {
                        seen.add(key);

                        scores.put(e.participant,
                                scores.getOrDefault(e.participant, 0) + e.score);
                    }
                }

                i++; // ✅ move to next poll ONLY if success

            } else {
                System.out.println("⚠ Retrying poll " + i + "...");
            }

            // ⏳ Mandatory delay (increase for stability)
            Thread.sleep(8000);
        }

        // 🏆 Build leaderboard
        List<Map.Entry<String, Integer>> leaderboard =
                new ArrayList<>(scores.entrySet());

        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        // ➕ Total score
        int total = scores.values().stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("Total Score: " + total);

        // 🧾 Convert leaderboard to JSON
        StringBuilder json = new StringBuilder();
        json.append("{\"regNo\":\"").append(REG_NO).append("\",");
        json.append("\"leaderboard\":[");

        for (int j = 0; j < leaderboard.size(); j++) {
            Map.Entry<String, Integer> entry = leaderboard.get(j);

            json.append("{\"participant\":\"")
                    .append(entry.getKey())
                    .append("\",\"totalScore\":")
                    .append(entry.getValue())
                    .append("}");

            if (j < leaderboard.size() - 1) json.append(",");
        }

        json.append("]}");

        // 📤 Submit result
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        HttpResponse<String> postResponse =
                client.send(postRequest, HttpResponse.BodyHandlers.ofString());

        System.out.println("FINAL RESPONSE: " + postResponse.body());
    }
}