package com.example.jeuxquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CarsCategoryActivity extends AppCompatActivity {

    ImageButton btnPorsche, btnBmw, btnMercedes, btnAudi, btnToyota, btnTesla, btnReturn;
    Button btnGoBack, btnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cars_category);

        btnPorsche = findViewById(R.id.btnPorsche);
        btnBmw = findViewById(R.id.btnBmw);
        btnMercedes = findViewById(R.id.btnMercedes);
        btnAudi = findViewById(R.id.btnAudi);
        btnToyota = findViewById(R.id.btnToyota);
        btnTesla = findViewById(R.id.btnTesla);

        btnReturn = findViewById(R.id.btnReturn);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnResume = findViewById(R.id.btnResume);

        // Toyota -> ToyotaQuizActivity
        btnToyota.setOnClickListener(v -> {
            Intent intent = new Intent(CarsCategoryActivity.this, ToyotaQuizActivity.class);
            startActivity(intent);
        });

        // Other brands -> Toast
        btnPorsche.setOnClickListener(v -> Toast.makeText(this, "Porsche Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnBmw.setOnClickListener(v -> Toast.makeText(this, "BMW Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnMercedes.setOnClickListener(v -> Toast.makeText(this, "Mercedes-Benz Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnAudi.setOnClickListener(v -> Toast.makeText(this, "Audi Quiz - Coming Soon", Toast.LENGTH_SHORT).show());
        btnTesla.setOnClickListener(v -> Toast.makeText(this, "Tesla Quiz - Coming Soon", Toast.LENGTH_SHORT).show());

        // Return / Go back
        btnReturn.setOnClickListener(v -> {
            Intent intent = new Intent(CarsCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        btnGoBack.setOnClickListener(v -> {
            Intent intent = new Intent(CarsCategoryActivity.this, SubjectActivity.class);
            startActivity(intent);
            finish();
        });

        // Resume Toyota Quiz
        btnResume.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("ToyotaQuizApp", MODE_PRIVATE);
            int lastQuestion = prefs.getInt("toyota_question", 0);
            if (lastQuestion > 0) {
                Intent intent = new Intent(CarsCategoryActivity.this, ToyotaQuizActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No saved game to resume", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
