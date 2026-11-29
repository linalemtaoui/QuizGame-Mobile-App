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

public class HistoryQuizActivity extends AppCompatActivity {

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
            "In what year did World War II end?",
            "Who was the first President of the United States?",
            "The ancient city of Rome was built on how many hills?",
            "Who was known as the Maid of Orléans?",
            "In which year did the Titanic sink?",
            "Who was the leader of Nazi Germany during World War II?",
            "The French Revolution began in which year?",
            "Who painted the Mona Lisa?",
            "Which empire built the Colosseum in Rome?",
            "Who was the first man to step on the Moon?"
    };

    private final String[][] answers = {
            {"1943", "1945", "1950", "1939"},
            {"Abraham Lincoln", "Thomas Jefferson", "George Washington", "John Adams"},
            {"5", "7", "10", "12"},
            {"Marie Antoinette", "Joan of Arc", "Cleopatra", "Queen Victoria"},
            {"1912", "1905", "1920", "1898"},
            {"Joseph Stalin", "Benito Mussolini", "Adolf Hitler", "Winston Churchill"},
            {"1789", "1812", "1776", "1804"},
            {"Vincent van Gogh", "Pablo Picasso", "Leonardo da Vinci", "Michelangelo"},
            {"Greek Empire", "Roman Empire", "Ottoman Empire", "Persian Empire"},
            {"Buzz Aldrin", "Yuri Gagarin", "Neil Armstrong", "Michael Collins"}
    };

    private final int[] correctAnswers = {
            1, 2, 1, 1, 0, 2, 0, 2, 1, 2
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_quiz);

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

        SharedPreferences prefs = getSharedPreferences("HistoryQuizApp", MODE_PRIVATE);
        currentQuestion = prefs.getInt("hist_question", 0);
        lives = prefs.getInt("hist_lives", 3);

        updateLives();
        loadQuestion();

        btnNext.setOnClickListener(v -> checkAnswer());
        btnReturn.setOnClickListener(v -> finish());

        // Fetch dynamic questions from Firestore
        FirestoreHelper.getQuestionsByCategory("history", new FirestoreHelper.OnQuestionsFetchedListener() {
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

        SharedPreferences.Editor editor = getSharedPreferences("HistoryQuizApp", MODE_PRIVATE).edit();
        editor.putInt("hist_question", currentQuestion);
        editor.putInt("hist_lives", lives);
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
        SharedPreferences.Editor editor = getSharedPreferences("HistoryQuizApp", MODE_PRIVATE).edit();
        editor.putInt("hist_question", 0);
        editor.putInt("hist_lives", 3);
        editor.apply();

        Intent intent = new Intent(HistoryQuizActivity.this, QuizResultActivity.class);
        intent.putExtra("quiz_title", "History Quiz");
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
