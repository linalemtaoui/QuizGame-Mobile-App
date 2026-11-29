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

public class MysteryQuizActivity extends AppCompatActivity {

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
            "Who created Sherlock Holmes ?",
            "What is Sherlock Holmes' profession ?",
            "Who is Holmes' best friend ?",
            "Where does Sherlock Holmes live ?",
            "Who wrote Hercule Poirot stories ?",
            "What is Hercule Poirot famous for ?",
            "Which detective lives in St Mary Mead ?",
            "What is the name of the famous mystery train ?",
            "Who is Arsene Lupin ?",
            "What type of stories does Stephen King often write ?",
            "What is a detective looking for ?",
            "What is usually solved in a mystery novel ?",
            "Who is Nancy Drew ?",
            "What clue helps solve a mystery ?",
            "Who wrote The Hound of the Baskervilles ?"
    };

    private final String[][] answers = {
            {"J.K. Rowling","Arthur Conan Doyle","Agatha Christie","Stephen King"},
            {"Doctor","Detective","Teacher","Police Officer"},
            {"Ron Weasley","Dr Watson","Poirot","Lupin"},
            {"London","Paris","Rome","Madrid"},
            {"Agatha Christie","Victor Hugo","Jules Verne","Dan Brown"},
            {"Cooking","Detective work","Sports","Medicine"},
            {"Nancy Drew","Miss Marple","Hermione","Luna"},
            {"Orient Express","Eurostar","TGV","Metro"},
            {"A detective","A thief","A doctor","A king"},
            {"Fantasy","Mystery/Horror","Romance","History"},
            {"Treasure","Clues","Money","Animals"},
            {"A crime","A wedding","A holiday","A race"},
            {"A detective","A wizard","A queen","A journalist"},
            {"Evidence","Food","Money","Map"},
            {"Arthur Conan Doyle","Shakespeare","Agatha Christie","Jules Verne"}
    };

    private final int[] correctAnswers = {
            1, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1, 0, 0, 0, 0
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mystery_quiz);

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

        SharedPreferences prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);
        currentQuestion = prefs.getInt("mystery_question", 0);
        lives = prefs.getInt("mystery_lives", 3);

        updateLives();
        loadQuestion();

        btnNext.setOnClickListener(v -> checkAnswer());
        btnReturn.setOnClickListener(v -> finish());

        // Fetch dynamic questions from Firestore
        FirestoreHelper.getQuestionsByCategory("mystery", new FirestoreHelper.OnQuestionsFetchedListener() {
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

        SharedPreferences.Editor editor = getSharedPreferences("QuizApp", MODE_PRIVATE).edit();
        editor.putInt("mystery_question", currentQuestion);
        editor.putInt("mystery_lives", lives);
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
        SharedPreferences.Editor editor = getSharedPreferences("QuizApp", MODE_PRIVATE).edit();
        editor.putInt("mystery_question", 0);
        editor.putInt("mystery_lives", 3);
        editor.apply();

        Intent intent = new Intent(MysteryQuizActivity.this, QuizResultActivity.class);
        intent.putExtra("quiz_title", "Mystery Quiz");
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
