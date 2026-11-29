package com.example.jeuxquiz;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.List;

public class QuizResultActivity extends AppCompatActivity {

    private TextView txtHeaderTitle;
    private TextView txtResultSubtitle;
    private TextView txtScore;
    private TextView txtCorrectCount;
    private TextView txtIncorrectCount;
    private LinearLayout layoutCorrectionsList;

    private String quizTitle = "Quiz";
    private int score = 0;
    private int total = 0;
    private ArrayList<QuizResultItem> resultItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        txtHeaderTitle = findViewById(R.id.txtHeaderTitle);
        txtResultSubtitle = findViewById(R.id.txtResultSubtitle);
        txtScore = findViewById(R.id.txtScore);
        txtCorrectCount = findViewById(R.id.txtCorrectCount);
        txtIncorrectCount = findViewById(R.id.txtIncorrectCount);
        layoutCorrectionsList = findViewById(R.id.layoutCorrectionsList);

        ImageButton btnReturn = findViewById(R.id.btnReturn);
        Button btnReplay = findViewById(R.id.btnReplay);
        Button btnHome = findViewById(R.id.btnHome);

        if (getIntent() != null) {
            if (getIntent().hasExtra("quiz_title")) quizTitle = getIntent().getStringExtra("quiz_title");
            if (getIntent().hasExtra("score")) score = getIntent().getIntExtra("score", 0);
            if (getIntent().hasExtra("total")) total = getIntent().getIntExtra("total", 0);
            if (getIntent().hasExtra("result_items")) {
                List<?> list = (List<?>) getIntent().getSerializableExtra("result_items");
                if (list != null) {
                    for (Object obj : list) {
                        if (obj instanceof QuizResultItem) {
                            resultItems.add((QuizResultItem) obj);
                        }
                    }
                }
            }
        }

        txtHeaderTitle.setText("RÉSULTAT : " + quizTitle.toUpperCase());

        int percentage = (total > 0) ? (score * 100 / total) : 0;
        txtScore.setText(score + " / " + total + " (" + percentage + "%)");

        int correct = score;
        int incorrect = Math.max(0, total - score);
        txtCorrectCount.setText("✅ " + correct + " Bonnes");
        txtIncorrectCount.setText("❌ " + incorrect + " Mauvaises");

        if (percentage >= 80) {
            txtResultSubtitle.setText("🎉 Excellent travail !");
        } else if (percentage >= 50) {
            txtResultSubtitle.setText("👍 Bien joué !");
        } else {
            txtResultSubtitle.setText("💪 Continuez vos efforts !");
        }

        // Save result in user's persistent stats
        SharedPreferences userPrefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);
        String username = userPrefs.getString("utilisateur_connecte", "Joueur");
        UserStatsManager.saveQuizResult(this, username, quizTitle, score, total);

        // Display corrections list
        renderCorrectionsList();

        btnReturn.setOnClickListener(v -> finish());
        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnReplay.setOnClickListener(v -> finish());
    }

    private void renderCorrectionsList() {
        layoutCorrectionsList.removeAllViews();

        if (resultItems.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("Aucun détail disponible pour ce quiz.");
            emptyTv.setTextColor(0xFFCCCCCC);
            emptyTv.setPadding(0, 16, 0, 16);
            layoutCorrectionsList.addView(emptyTv);
            return;
        }

        for (int i = 0; i < resultItems.size(); i++) {
            QuizResultItem item = resultItems.get(i);
            CardView card = createCorrectionCard(item, i + 1);
            layoutCorrectionsList.addView(card);
        }
    }

    private CardView createCorrectionCard(QuizResultItem item, int index) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 8, 0, 8);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(item.isCorrect() ? 0xDD254B33 : 0xDD562C2C);
        card.setRadius(12f);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);

        // Question Title
        TextView tvQuestion = new TextView(this);
        tvQuestion.setText(index + ". " + item.getQuestionText());
        tvQuestion.setTextColor(0xFFFFFFFF);
        tvQuestion.setTextSize(16f);
        tvQuestion.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(tvQuestion);

        // User Choice
        TextView tvUserChoice = new TextView(this);
        if (item.isCorrect()) {
            tvUserChoice.setText("Votre réponse : " + item.getUserAnswer() + " (Correcte ✅)");
            tvUserChoice.setTextColor(0xFF32D43C);
        } else {
            tvUserChoice.setText("Votre réponse : " + (item.getUserAnswer().isEmpty() ? "Aucune réponse" : item.getUserAnswer()) + " (Incorrecte ❌)");
            tvUserChoice.setTextColor(0xFFFF5722);
        }
        tvUserChoice.setTextSize(14f);
        tvUserChoice.setPadding(0, 8, 0, 4);
        layout.addView(tvUserChoice);

        // Correct Answer if user was wrong
        if (!item.isCorrect()) {
            TextView tvCorrect = new TextView(this);
            tvCorrect.setText("Bonne réponse : " + item.getCorrectAnswer());
            tvCorrect.setTextColor(0xFF32D43C);
            tvCorrect.setTextSize(14f);
            tvCorrect.setTypeface(null, android.graphics.Typeface.BOLD);
            tvCorrect.setPadding(0, 0, 0, 4);
            layout.addView(tvCorrect);
        }

        // Explanation / Correction note
        if (item.getExplanation() != null && !item.getExplanation().isEmpty()) {
            TextView tvExplain = new TextView(this);
            tvExplain.setText("💡 Correction / Explication : " + item.getExplanation());
            tvExplain.setTextColor(0xFFE0E0E0);
            tvExplain.setTextSize(13f);
            tvExplain.setPadding(0, 4, 0, 0);
            layout.addView(tvExplain);
        }

        card.addView(layout);
        return card;
    }
}
