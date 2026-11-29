package com.example.jeuxquiz;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;

public class UserProgressActivity extends AppCompatActivity {

    private TextView txtUserHeader;
    private TextView txtBestScore;
    private TextView txtTotalPlayed;
    private LinearLayout layoutHistoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_progress);

        txtUserHeader = findViewById(R.id.txtUserHeader);
        txtBestScore = findViewById(R.id.txtBestScore);
        txtTotalPlayed = findViewById(R.id.txtTotalPlayed);
        layoutHistoryList = findViewById(R.id.layoutHistoryList);

        ImageButton btnReturn = findViewById(R.id.btnReturn);
        btnReturn.setOnClickListener(v -> finish());

        SharedPreferences userPrefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);
        String username = userPrefs.getString("utilisateur_connecte", "Joueur");

        txtUserHeader.setText("👤 Joueur : " + username);

        int bestScore = UserStatsManager.getBestScore(this, username);
        int totalPlayed = UserStatsManager.getTotalPlayed(this, username);

        txtBestScore.setText(bestScore + " pts");
        txtTotalPlayed.setText(String.valueOf(totalPlayed));

        renderHistory(username);
    }

    private void renderHistory(String username) {
        layoutHistoryList.removeAllViews();

        List<UserStatsManager.HistoryRecord> historyList = UserStatsManager.getHistoryList(this, username);

        if (historyList.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("Aucune partie jouée pour le moment. Lancez votre premier quiz !");
            emptyTv.setTextColor(0xFFCCCCCC);
            emptyTv.setTextSize(14f);
            emptyTv.setPadding(0, 16, 0, 16);
            layoutHistoryList.addView(emptyTv);
            return;
        }

        for (UserStatsManager.HistoryRecord record : historyList) {
            CardView card = createHistoryCard(record);
            layoutHistoryList.addView(card);
        }
    }

    private CardView createHistoryCard(UserStatsManager.HistoryRecord record) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 8, 0, 8);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(0xDD3A3D5D);
        card.setRadius(10f);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 16, 20, 16);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvTitle.setText(record.getQuizTitle());
        tvTitle.setTextColor(0xFFFFFFFF);
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvScore = new TextView(this);
        tvScore.setText("Score : " + record.getScore() + " / " + record.getTotalQuestions());
        tvScore.setTextColor(0xFF32D43C);
        tvScore.setTextSize(15f);
        tvScore.setTypeface(null, android.graphics.Typeface.BOLD);

        topRow.addView(tvTitle);
        topRow.addView(tvScore);

        TextView tvDate = new TextView(this);
        tvDate.setText("📅 " + record.getDateStr());
        tvDate.setTextColor(0xFFAAAAAA);
        tvDate.setTextSize(12f);
        tvDate.setPadding(0, 4, 0, 0);

        layout.addView(topRow);
        layout.addView(tvDate);

        card.addView(layout);
        return card;
    }
}
