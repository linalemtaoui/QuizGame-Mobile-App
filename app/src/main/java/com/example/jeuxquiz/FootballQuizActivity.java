package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class FootballQuizActivity extends AppCompatActivity {

    private TextView txtLife;
    private TextView txtQuestion;
    private TextView txtQuestionNumber;

    private RadioGroup radioGroup;
    private RadioButton rb1, rb2, rb3, rb4;

    private int currentQuestion = 0;
    private int lives = 3;
    private int score = 0;

    private List<QuestionModel> firestoreQuestions = new ArrayList<>();
    private ArrayList<QuizResultItem> resultItems = new ArrayList<>();

    private final String[] questions = {
            "How many players are on the field for one football team?",
            "Which country won the 2018 FIFA World Cup?",
            "How long is a standard football match (excluding extra time)?",
            "Who has won the most Ballon d'Or awards in history?",
            "Which country has won the most FIFA World Cups?",
            "What card does the referee show to expel a player from the match?",
            "Which club has won the most UEFA Champions League titles?",
            "Which country hosted the 2022 FIFA World Cup?",
            "What is the maximum number of substitutions allowed in regular time for official matches today?",
            "Who is known as 'The King of Football' (O Rei)?"
    };

    private final String[][] answers = {
            {"9", "11", "10", "12"},
            {"Brazil", "Germany", "France", "Argentina"},
            {"80 minutes", "90 minutes", "100 minutes", "60 minutes"},
            {"Cristiano Ronaldo", "Lionel Messi", "Zinedine Zidane", "Pele"},
            {"Germany", "Italy", "Brazil", "Argentina"},
            {"Yellow card", "Red card", "Green card", "Blue card"},
            {"FC Barcelona", "Real Madrid", "Liverpool", "Bayern Munich"},
            {"Qatar", "Russia", "Brazil", "South Africa"},
            {"3", "5", "6", "4"},
            {"Maradona", "Pele", "Cruyff", "Eusebio"}
    };

    private final int[] correctAnswers = {
            1, 2, 1, 1, 2, 1, 1, 0, 1, 1
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_football_quiz);

        txtLife = findViewById(R.id.txtLife);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtQuestionNumber = findViewById(R.id.txtQuestionNumber);

        ImageButton btnReturn = findViewById(R.id.btnReturn);
        Button btnNext = findViewById(R.id.btnNext);

        radioGroup = findViewById(R.id.radioGroup);

        rb1 = findViewById(R.id.rb1);
        rb2 = findViewById(R.id.rb2);
        rb3 = findViewById(R.id.rb3);
        rb4 = findViewById(R.id.rb4);

        SharedPreferences prefs = getSharedPreferences("FootballQuizApp", MODE_PRIVATE);
        currentQuestion = prefs.getInt("foot_question", 0);
        lives = prefs.getInt("foot_lives", 3);

        updateLives();
        loadQuestion();

        btnNext.setOnClickListener(v -> checkAnswer());
        btnReturn.setOnClickListener(v -> finish());

        // Fetch dynamic questions from Firestore
        FirestoreHelper.getQuestionsByCategory("football", new FirestoreHelper.OnQuestionsFetchedListener() {
            @Override
            public void onSuccess(List<QuestionModel> list) {
                if (list != null && !list.isEmpty()) {
                    firestoreQuestions = list;
                    loadQuestion();
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Keep local fallback
            }
        });
    }

    private int getQuestionsCount() {
        return !firestoreQuestions.isEmpty() ? firestoreQuestions.size() : questions.length;
    }

    private void loadQuestion() {
        int totalQuestions = getQuestionsCount();
        if (currentQuestion >= totalQuestions) {
            finishQuizAndShowResults();
            return;
        }

        txtQuestionNumber.setText("Question " + (currentQuestion + 1) + " / " + totalQuestions);

        if (!firestoreQuestions.isEmpty()) {
            QuestionModel q = firestoreQuestions.get(currentQuestion);
            txtQuestion.setText(q.getQuestionText());
            rb1.setText(q.getOptionA());
            rb2.setText(q.getOptionB());
            rb3.setText(q.getOptionC());
            rb4.setText(q.getOptionD());
        } else {
            txtQuestion.setText(questions[currentQuestion]);
            rb1.setText(answers[currentQuestion][0]);
            rb2.setText(answers[currentQuestion][1]);
            rb3.setText(answers[currentQuestion][2]);
            rb4.setText(answers[currentQuestion][3]);
        }

        radioGroup.clearCheck();
    }

    private void checkAnswer() {
        if (radioGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Veuillez choisir une réponse", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedAnswer = radioGroup.indexOfChild(findViewById(radioGroup.getCheckedRadioButtonId()));
        int correctAnswerIndex = !firestoreQuestions.isEmpty()
                ? firestoreQuestions.get(currentQuestion).getCorrectAnswerIndex()
                : correctAnswers[currentQuestion];

        boolean isCorrect = (selectedAnswer == correctAnswerIndex);

        String qText = !firestoreQuestions.isEmpty() ? firestoreQuestions.get(currentQuestion).getQuestionText() : questions[currentQuestion];
        String userAns = getOptionText(currentQuestion, selectedAnswer);
        String correctAns = getOptionText(currentQuestion, correctAnswerIndex);

        if (isCorrect) {
            score++;
        } else {
            lives--;
            updateLives();
        }

        resultItems.add(new QuizResultItem(
                qText,
                userAns,
                correctAns,
                isCorrect,
                isCorrect ? "Bravo !" : "La bonne réponse est : " + correctAns
        ));

        if (lives == 0) {
            finishQuizAndShowResults();
            return;
        }

        currentQuestion++;

        SharedPreferences.Editor editor = getSharedPreferences("FootballQuizApp", MODE_PRIVATE).edit();
        editor.putInt("foot_question", currentQuestion);
        editor.putInt("foot_lives", lives);
        editor.apply();

        loadQuestion();
    }

    private String getOptionText(int qIdx, int optionIdx) {
        if (!firestoreQuestions.isEmpty()) {
            QuestionModel q = firestoreQuestions.get(qIdx);
            switch (optionIdx) {
                case 0: return q.getOptionA();
                case 1: return q.getOptionB();
                case 2: return q.getOptionC();
                case 3: return q.getOptionD();
                default: return "";
            }
        } else {
            if (qIdx < answers.length && optionIdx < answers[qIdx].length) {
                return answers[qIdx][optionIdx];
            }
            return "";
        }
    }

    private void finishQuizAndShowResults() {
        SharedPreferences.Editor editor = getSharedPreferences("FootballQuizApp", MODE_PRIVATE).edit();
        editor.putInt("foot_question", 0);
        editor.putInt("foot_lives", 3);
        editor.apply();

        Intent intent = new Intent(FootballQuizActivity.this, QuizResultActivity.class);
        intent.putExtra("quiz_title", "Football Quiz");
        intent.putExtra("score", score);
        intent.putExtra("total", getQuestionsCount());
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
