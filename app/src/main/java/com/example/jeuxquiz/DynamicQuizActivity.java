package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class DynamicQuizActivity extends AppCompatActivity {

    private TextView txtLife;
    private TextView txtQuestion;
    private TextView txtQuestionNumber;

    private RadioGroup radioGroup;
    private RadioButton rb1, rb2, rb3, rb4;
    private Button btnNext;

    private String categoryKey = "general";
    private String categoryTitle = "QUIZ";

    private int currentQuestion = 0;
    private int lives = 3;
    private int score = 0;

    private List<QuestionModel> questionsList = new ArrayList<>();
    private ArrayList<QuizResultItem> resultItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dynamic_quiz);

        if (getIntent() != null) {
            if (getIntent().hasExtra("category_key")) {
                categoryKey = getIntent().getStringExtra("category_key");
            }
            if (getIntent().hasExtra("category_title")) {
                categoryTitle = getIntent().getStringExtra("category_title");
            }
        }

        TextView txtQuizTitle = findViewById(R.id.txtQuizTitle);
        txtLife = findViewById(R.id.txtLife);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtQuestionNumber = findViewById(R.id.txtQuestionNumber);

        ImageButton btnReturn = findViewById(R.id.btnReturn);
        btnNext = findViewById(R.id.btnNext);

        radioGroup = findViewById(R.id.radioGroup);

        rb1 = findViewById(R.id.rb1);
        rb2 = findViewById(R.id.rb2);
        rb3 = findViewById(R.id.rb3);
        rb4 = findViewById(R.id.rb4);

        txtQuizTitle.setText(categoryTitle.toUpperCase());

        SharedPreferences prefs = getSharedPreferences("DynamicQuizPrefs_" + categoryKey, MODE_PRIVATE);
        currentQuestion = prefs.getInt("q_index", 0);
        lives = prefs.getInt("q_lives", 3);

        updateLives();

        btnNext.setOnClickListener(v -> checkAnswer());
        btnReturn.setOnClickListener(v -> finish());

        // Fetch questions from Firestore for this category
        fetchQuestionsFromFirestore();
    }

    private void fetchQuestionsFromFirestore() {
        txtQuestionNumber.setText("Chargement du quiz...");
        txtQuestion.setText("Veuillez patienter...");

        FirestoreHelper.getQuestionsByCategory(categoryKey, new FirestoreHelper.OnQuestionsFetchedListener() {
            @Override
            public void onSuccess(List<QuestionModel> list) {
                if (list != null && !list.isEmpty()) {
                    questionsList = list;
                    loadQuestion();
                } else {
                    txtQuestionNumber.setText("0 Question");
                    txtQuestion.setText("Aucune question n'a été ajoutée par le gérant pour le thème '" + categoryTitle + "'.\nRevenez bientôt !");
                    radioGroup.setVisibility(View.GONE);
                    btnNext.setEnabled(false);
                }
            }

            @Override
            public void onFailure(Exception e) {
                txtQuestionNumber.setText("Erreur de connexion");
                txtQuestion.setText("Impossible de charger le quiz. Vérifiez votre connexion.");
                radioGroup.setVisibility(View.GONE);
                btnNext.setEnabled(false);
            }
        });
    }

    private void loadQuestion() {
        radioGroup.setVisibility(View.VISIBLE);
        btnNext.setEnabled(true);

        if (currentQuestion >= questionsList.size()) {
            finishQuizAndShowResults();
            return;
        }

        txtQuestionNumber.setText("Question " + (currentQuestion + 1) + " / " + questionsList.size());

        QuestionModel q = questionsList.get(currentQuestion);
        txtQuestion.setText(q.getQuestionText());
        rb1.setText(q.getOptionA());
        rb2.setText(q.getOptionB());
        rb3.setText(q.getOptionC());
        rb4.setText(q.getOptionD());

        radioGroup.clearCheck();
    }

    private void checkAnswer() {
        if (questionsList.isEmpty() || currentQuestion >= questionsList.size()) {
            return;
        }

        if (radioGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Veuillez sélectionner une réponse", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedAnswer = radioGroup.indexOfChild(findViewById(radioGroup.getCheckedRadioButtonId()));
        QuestionModel q = questionsList.get(currentQuestion);
        boolean isCorrect = (selectedAnswer == q.getCorrectAnswerIndex());

        String userChoiceText = getOptionText(q, selectedAnswer);
        String correctChoiceText = getOptionText(q, q.getCorrectAnswerIndex());

        if (isCorrect) {
            score++;
        } else {
            lives--;
            updateLives();
        }

        QuizResultItem item = new QuizResultItem(
                q.getQuestionText(),
                userChoiceText,
                correctChoiceText,
                isCorrect,
                isCorrect ? "Excellente réponse !" : "La bonne réponse était : " + correctChoiceText
        );
        resultItems.add(item);

        if (lives == 0) {
            finishQuizAndShowResults();
            return;
        }

        currentQuestion++;

        SharedPreferences.Editor editor = getSharedPreferences("DynamicQuizPrefs_" + categoryKey, MODE_PRIVATE).edit();
        editor.putInt("q_index", currentQuestion);
        editor.putInt("q_lives", lives);
        editor.apply();

        loadQuestion();
    }

    private String getOptionText(QuestionModel q, int index) {
        switch (index) {
            case 0: return q.getOptionA();
            case 1: return q.getOptionB();
            case 2: return q.getOptionC();
            case 3: return q.getOptionD();
            default: return "";
        }
    }

    private void finishQuizAndShowResults() {
        // Reset saved progress
        SharedPreferences.Editor editor = getSharedPreferences("DynamicQuizPrefs_" + categoryKey, MODE_PRIVATE).edit();
        editor.putInt("q_index", 0);
        editor.putInt("q_lives", 3);
        editor.apply();

        Intent intent = new Intent(DynamicQuizActivity.this, QuizResultActivity.class);
        intent.putExtra("quiz_title", categoryTitle);
        intent.putExtra("score", score);
        intent.putExtra("total", questionsList.size());
        intent.putExtra("result_items", resultItems);
        startActivity(intent);
        finish();
    }

    private void updateLives() {
        switch (lives) {
            case 3:
                txtLife.setText("❤ ❤ ❤");
                break;
            case 2:
                txtLife.setText("❤ ❤");
                break;
            case 1:
                txtLife.setText("❤");
                break;
            default:
                txtLife.setText("");
                break;
        }
    }
}
