package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MovieCategoryActivity extends AppCompatActivity {

    ImageButton btnHarryPotter, btnMazeRunner, btnScaryMovie, btnSciFi, btnMarvel, btnDisney, btnReturn;
    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_category);

        btnHarryPotter = findViewById(R.id.btnHarryPotter);
        btnMazeRunner = findViewById(R.id.btnMazeRunner);
        btnScaryMovie = findViewById(R.id.btnScaryMovie);
        btnSciFi = findViewById(R.id.btnSciFi);
        btnMarvel = findViewById(R.id.btnMarvel);
        btnDisney = findViewById(R.id.btnDisney);

        btnReturn = findViewById(R.id.btnReturn);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        // Harry Potter
        btnHarryPotter.setOnClickListener(v -> {
            Intent intent = new Intent(MovieCategoryActivity.this, HarryPotterQuizActivity.class);
            startActivity(intent);
        });

        // Maze Runner
        btnMazeRunner.setOnClickListener(v -> {
            Intent intent = new Intent(MovieCategoryActivity.this, MazeRunnerQuizActivity.class);
            startActivity(intent);
        });

        // Other themes -> Toast
        btnScaryMovie.setOnClickListener(v -> Toast.makeText(this, "Scary Movie Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnSciFi.setOnClickListener(v -> Toast.makeText(this, "Sci-Fi Movies Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnMarvel.setOnClickListener(v -> Toast.makeText(this, "Marvel Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnDisney.setOnClickListener(v -> Toast.makeText(this, "Disney Quiz - Coming Soon", Toast.LENGTH_SHORT).show());

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(MovieCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(MovieCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("MazeRunnerQuizApp", MODE_PRIVATE);
            int mrLast = prefs.getInt("mr_question", 0);

            SharedPreferences hpPrefs = getSharedPreferences("QuizApp", MODE_PRIVATE);
            int hpLast = hpPrefs.getInt("hp_question", 0);

            if (mrLast > 0) {
                Intent intent = new Intent(MovieCategoryActivity.this, MazeRunnerQuizActivity.class);
                startActivity(intent);
            } else if (hpLast > 0) {
                Intent intent = new Intent(MovieCategoryActivity.this, HarryPotterQuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
