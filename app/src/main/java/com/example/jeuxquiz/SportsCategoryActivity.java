package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SportsCategoryActivity extends AppCompatActivity {

    ImageButton btnFootball, btnBasketball, btnVolleyball, btnTennis, btnReturn;
    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sports_category);

        btnFootball = findViewById(R.id.btnFootball);
        btnBasketball = findViewById(R.id.btnBasketball);
        btnVolleyball = findViewById(R.id.btnVolleyball);
        btnTennis = findViewById(R.id.btnTennis);

        btnReturn = findViewById(R.id.btnReturn);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        // Football -> FootballQuizActivity
        btnFootball.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, FootballQuizActivity.class);
            startActivity(intent);
        });

        // Basketball -> DynamicQuizActivity
        btnBasketball.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, DynamicQuizActivity.class);
            intent.putExtra("category_key", "basketball");
            intent.putExtra("category_title", "Basketball Quiz");
            startActivity(intent);
        });

        // Volleyball -> DynamicQuizActivity
        btnVolleyball.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, DynamicQuizActivity.class);
            intent.putExtra("category_key", "volleyball");
            intent.putExtra("category_title", "Volleyball Quiz");
            startActivity(intent);
        });

        // Tennis -> DynamicQuizActivity
        btnTennis.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, DynamicQuizActivity.class);
            intent.putExtra("category_key", "tennis");
            intent.putExtra("category_title", "Tennis Quiz");
            startActivity(intent);
        });

        // Return / Go back
        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(SportsCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        // Resume Football Quiz
        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("FootballQuizApp", MODE_PRIVATE);
            int lastQuestion = prefs.getInt("foot_question", 0);
            if (lastQuestion > 0) {
                Intent intent = new Intent(SportsCategoryActivity.this, FootballQuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
