package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BookCategoryActivity extends AppCompatActivity {

    ImageButton btnFantasy, btnRomance, btnMystery,
            btnScienceFiction, btnHorror, btnAdventure, btnReturn;

    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_category);

        btnFantasy = findViewById(R.id.btnFantasy);
        btnRomance = findViewById(R.id.btnRomance);
        btnMystery = findViewById(R.id.btnMystery);
        btnScienceFiction = findViewById(R.id.btnScienceFiction);
        btnHorror = findViewById(R.id.btnHorror);
        btnAdventure = findViewById(R.id.btnAdventure);

        btnReturn = findViewById(R.id.btnReturn);

        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        // Fantasy
        btnFantasy.setOnClickListener(v ->
                Toast.makeText(this, "Fantasy Quiz - Coming Soon", Toast.LENGTH_SHORT).show()
        );

        // Romance
        btnRomance.setOnClickListener(v ->
                Toast.makeText(this, "Romance Quiz - Coming Soon", Toast.LENGTH_SHORT).show()
        );

        // Mystery
        btnMystery.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BookCategoryActivity.this,
                    MysteryQuizActivity.class
            );
            startActivity(intent);
        });

        // Science Fiction
        btnScienceFiction.setOnClickListener(v ->
                Toast.makeText(this, "Sci-Fi Quiz - Coming Soon", Toast.LENGTH_SHORT).show()
        );

        // Horror
        btnHorror.setOnClickListener(v ->
                Toast.makeText(this, "Horror Quiz - Coming Soon", Toast.LENGTH_SHORT).show()
        );

        // Adventure
        btnAdventure.setOnClickListener(v ->
                Toast.makeText(this, "Adventure Quiz - Coming Soon", Toast.LENGTH_SHORT).show()
        );

        // Retour arrière
        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(BookCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(BookCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        // Resume
        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("QuizApp", MODE_PRIVATE);
            int lastQuestion = prefs.getInt("mystery_question", 0);
            if (lastQuestion > 0) {
                Intent intent = new Intent(
                        BookCategoryActivity.this,
                        MysteryQuizActivity.class
                );
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
