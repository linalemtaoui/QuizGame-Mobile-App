package com.example.jeuxquiz;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserStatsManager {

    private static final String PREF_NAME = "user_stats_prefs";

    public static class HistoryRecord {
        private String quizTitle;
        private String dateStr;
        private int score;
        private int totalQuestions;

        public HistoryRecord(String quizTitle, String dateStr, int score, int totalQuestions) {
            this.quizTitle = quizTitle;
            this.dateStr = dateStr;
            this.score = score;
            this.totalQuestions = totalQuestions;
        }

        public String getQuizTitle() {
            return quizTitle;
        }

        public String getDateStr() {
            return dateStr;
        }

        public int getScore() {
            return score;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveQuizResult(Context context, String username, String quizTitle, int score, int totalQuestions) {
        if (username == null || username.trim().isEmpty()) {
            username = "Joueur";
        }

        SharedPreferences prefs = getPrefs(context);
        SharedPreferences.Editor editor = prefs.edit();

        // Update Total Played
        int totalPlayed = prefs.getInt(username + "_total_played", 0) + 1;
        editor.putInt(username + "_total_played", totalPlayed);

        // Update Best Score
        int bestScore = prefs.getInt(username + "_best_score", 0);
        if (score > bestScore) {
            editor.putInt(username + "_best_score", score);
        }

        // Add to History JSON Array
        String historyJsonStr = prefs.getString(username + "_history_json", "[]");
        try {
            JSONArray jsonArray = new JSONArray(historyJsonStr);
            JSONObject record = new JSONObject();
            record.put("title", quizTitle);
            record.put("date", new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
            record.put("score", score);
            record.put("total", totalQuestions);

            // Prepend new record
            JSONArray updatedArray = new JSONArray();
            updatedArray.put(record);
            for (int i = 0; i < jsonArray.length(); i++) {
                updatedArray.put(jsonArray.get(i));
            }

            editor.putString(username + "_history_json", updatedArray.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        editor.apply();
    }

    public static int getBestScore(Context context, String username) {
        if (username == null || username.trim().isEmpty()) username = "Joueur";
        return getPrefs(context).getInt(username + "_best_score", 0);
    }

    public static int getTotalPlayed(Context context, String username) {
        if (username == null || username.trim().isEmpty()) username = "Joueur";
        return getPrefs(context).getInt(username + "_total_played", 0);
    }

    public static List<HistoryRecord> getHistoryList(Context context, String username) {
        if (username == null || username.trim().isEmpty()) username = "Joueur";
        List<HistoryRecord> list = new ArrayList<>();
        String jsonStr = getPrefs(context).getString(username + "_history_json", "[]");

        try {
            JSONArray jsonArray = new JSONArray(jsonStr);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                list.add(new HistoryRecord(
                        obj.optString("title", "Quiz"),
                        obj.optString("date", ""),
                        obj.optInt("score", 0),
                        obj.optInt("total", 0)
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return list;
    }
}
