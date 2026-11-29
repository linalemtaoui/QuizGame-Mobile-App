package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GeneralKnowledgeCategoryActivity extends AppCompatActivity {

    ImageButton btnHistory, btnGeography, btnScience, btnArts, btnSports, btnMusic, btnReturn;
    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_general_knowledge_category);

        btnHistory = findViewById(R.id.btnHistory);
        btnGeography = findViewById(R.id.btnGeography);
        btnScience = findViewById(R.id.btnScience);
        btnArts = findViewById(R.id.btnArts);
        btnSports = findViewById(R.id.btnSports);
        btnMusic = findViewById(R.id.btnMusic);
        btnReturn = findViewById(R.id.btnReturn);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(GeneralKnowledgeCategoryActivity.this, HistoryQuizActivity.class);
            startActivity(intent);
        });

        btnGeography.setOnClickListener(v -> Toast.makeText(this, "Geography Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnScience.setOnClickListener(v -> Toast.makeText(this, "Science Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnArts.setOnClickListener(v -> Toast.makeText(this, "Arts Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnSports.setOnClickListener(v -> {
            Intent intent = new Intent(GeneralKnowledgeCategoryActivity.this, SportsCategoryActivity.class);
            startActivity(intent);
        });
        btnMusic.setOnClickListener(v -> Toast.makeText(this, "Music Quiz - Coming Soon", Toast.LENGTH_SHORT).show());

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(GeneralKnowledgeCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(GeneralKnowledgeCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("HistoryQuizApp", MODE_PRIVATE);
            int lastQuestion = prefs.getInt("hist_question", 0);
            if (lastQuestion > 0) {
                Intent intent = new Intent(GeneralKnowledgeCategoryActivity.this, HistoryQuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}