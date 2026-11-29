package com.example.jeuxquiz;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;

public class SubjectActivity extends AppCompatActivity {

    private ImageButton imgMovie;
    private ImageButton imgBook;
    private ImageButton imgCultureGen;
    private ImageButton imgInformatique;
    private ImageButton imgSports;
    private ImageButton imgMusic;

    private GridLayout gridSubjects;
    private Button btnResume;
    private Button btnProgressRecords;
    private ImageButton btnReturn;

    private SharedPreferences adminPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        adminPrefs = getSharedPreferences("admin_panel_prefs", Context.MODE_PRIVATE);

        imgMovie = findViewById(R.id.imgMovie);
        imgBook = findViewById(R.id.imgBook);
        imgCultureGen = findViewById(R.id.imgCultureGen);
        imgInformatique = findViewById(R.id.imgInformatique);
        imgSports = findViewById(R.id.imgSports);
        imgMusic = findViewById(R.id.imgMusic);

        gridSubjects = findViewById(R.id.gridSubjects);
        btnResume = findViewById(R.id.btnResume);
        btnProgressRecords = findViewById(R.id.btnProgressRecords);
        btnReturn = findViewById(R.id.btnReturn);

        // Movies
        imgMovie.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, MovieCategoryActivity.class);
            startActivity(intent);
        });

        // Books
        imgBook.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, BookCategoryActivity.class);
            startActivity(intent);
        });

        // General Knowledge
        imgCultureGen.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, GeneralKnowledgeCategoryActivity.class);
            startActivity(intent);
        });

        // Computer Science
        imgInformatique.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, ComputerScienceCategoryActivity.class);
            startActivity(intent);
        });

        // Sports
        imgSports.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, SportsCategoryActivity.class);
            startActivity(intent);
        });

        // Music
        imgMusic.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, DynamicQuizActivity.class);
            intent.putExtra("category_key", "music");
            intent.putExtra("category_title", "Music Quiz");
            startActivity(intent);
        });

        btnReturn.setOnClickListener(v -> finish());

        btnResume.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, HarryPotterQuizActivity.class);
            startActivity(intent);
        });

        // Progression & Records
        btnProgressRecords.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectActivity.this, UserProgressActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomThemes();
    }

    private void loadCustomThemes() {
        // Remove existing dynamic views if any (keep the 6 default static children)
        while (gridSubjects.getChildCount() > 6) {
            gridSubjects.removeViewAt(6);
        }

        Set<String> customThemes = adminPrefs.getStringSet("custom_themes", new HashSet<>());
        for (String themeKey : customThemes) {
            String themeTitle = formatThemeTitle(themeKey);

            LinearLayout container = new LinearLayout(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(12, 12, 12, 12);
            container.setLayoutParams(params);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(Gravity.CENTER);

            ImageButton btn = new ImageButton(this);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    dpToPx(110),
                    dpToPx(110)
            );
            btn.setLayoutParams(btnParams);
            btn.setBackgroundColor(Color.TRANSPARENT);
            btn.setImageResource(R.drawable.sports); // Default icon for custom themes
            btn.setScaleType(ImageButton.ScaleType.CENTER_CROP);

            TextView tv = new TextView(this);
            tv.setText(themeTitle);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(16f);
            tv.setTypeface(null, Typeface.BOLD);
            tv.setGravity(Gravity.CENTER);

            btn.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectActivity.this, DynamicQuizActivity.class);
                intent.putExtra("category_key", themeKey);
                intent.putExtra("category_title", themeTitle);
                startActivity(intent);
            });

            container.addView(btn);
            container.addView(tv);

            gridSubjects.addView(container);
        }
    }

    private String formatThemeTitle(String key) {
        if (key == null || key.isEmpty()) return "Quiz";
        String formatted = key.replaceAll("_", " ");
        return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}
