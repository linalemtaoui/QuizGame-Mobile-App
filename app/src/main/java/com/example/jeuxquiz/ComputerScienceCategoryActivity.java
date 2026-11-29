package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ComputerScienceCategoryActivity extends AppCompatActivity {

    ImageButton btnProgramming, btnDatabases, btnNetworks, btnOS, btnWebDev, btnCyber, btnReturn;
    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_computer_science_category);

        btnProgramming = findViewById(R.id.btnProgramming);
        btnDatabases = findViewById(R.id.btnDatabases);
        btnNetworks = findViewById(R.id.btnNetworks);
        btnOS = findViewById(R.id.btnOS);
        btnWebDev = findViewById(R.id.btnWebDev);
        btnCyber = findViewById(R.id.btnCyber);
        btnReturn = findViewById(R.id.btnReturn);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        btnProgramming.setOnClickListener(v -> {
            Intent intent = new Intent(ComputerScienceCategoryActivity.this, ProgrammingQuizActivity.class);
            startActivity(intent);
        });

        btnDatabases.setOnClickListener(v -> Toast.makeText(this, "Databases Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnNetworks.setOnClickListener(v -> Toast.makeText(this, "Networks Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnOS.setOnClickListener(v -> Toast.makeText(this, "OS Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnWebDev.setOnClickListener(v -> Toast.makeText(this, "Web Dev Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnCyber.setOnClickListener(v -> Toast.makeText(this, "Cybersecurity Quiz - Coming Soon", Toast.LENGTH_SHORT).show());

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(ComputerScienceCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(ComputerScienceCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("ProgrammingQuizApp", MODE_PRIVATE);
            int lastQuestion = prefs.getInt("prog_question", 0);
            if (lastQuestion > 0) {
                Intent intent = new Intent(ComputerScienceCategoryActivity.this, ProgrammingQuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}