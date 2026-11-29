package com.example.jeuxquiz;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AdminPanelActivity extends AppCompatActivity {

    private Spinner spinnerCategories;
    private Spinner spinnerCorrectOption;

    private EditText edtNewTheme;
    private EditText edtQuestionText;
    private EditText edtOptionA;
    private EditText edtOptionB;
    private EditText edtOptionC;
    private EditText edtOptionD;

    private TextView txtFormTitle;
    private TextView txtQuestionCount;

    private LinearLayout layoutQuestionsList;

    private List<String> categoriesList = new ArrayList<>();
    private ArrayAdapter<String> catAdapter;

    private final String[] defaultCategories = {
            "maze_runner", "harry_potter", "scary_movie", "scifi", "marvel", "disney",
            "football", "toyota", "history", "mystery", "programming",
            "porsche", "bmw", "mercedes", "audi", "tesla",
            "geography", "science", "arts", "sports", "music",
            "fantasy", "romance", "nourriture"
    };

    private final String[] optionsLabels = {"Option 1 (Choix A)", "Option 2 (Choix B)", "Option 3 (Choix C)", "Option 4 (Choix D)"};

    private String selectedCategory = "maze_runner";
    private QuestionModel currentEditingQuestion = null;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        prefs = getSharedPreferences("admin_panel_prefs", Context.MODE_PRIVATE);

        spinnerCategories = findViewById(R.id.spinnerCategories);
        spinnerCorrectOption = findViewById(R.id.spinnerCorrectOption);

        edtNewTheme = findViewById(R.id.edtNewTheme);
        edtQuestionText = findViewById(R.id.edtQuestionText);
        edtOptionA = findViewById(R.id.edtOptionA);
        edtOptionB = findViewById(R.id.edtOptionB);
        edtOptionC = findViewById(R.id.edtOptionC);
        edtOptionD = findViewById(R.id.edtOptionD);

        txtFormTitle = findViewById(R.id.txtFormTitle);
        txtQuestionCount = findViewById(R.id.txtQuestionCount);

        Button btnAddTheme = findViewById(R.id.btnAddTheme);
        Button btnSaveQuestion = findViewById(R.id.btnSaveQuestion);
        Button btnClearForm = findViewById(R.id.btnClearForm);
        ImageButton btnReturn = findViewById(R.id.btnReturn);

        layoutQuestionsList = findViewById(R.id.layoutQuestionsList);

        btnReturn.setOnClickListener(v -> finish());

        // Load Categories List (default + saved custom themes)
        loadCategories();

        catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoriesList);
        spinnerCategories.setAdapter(catAdapter);
        spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = categoriesList.get(position);
                clearForm();
                loadQuestionsForCategory();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Add Custom Theme
        btnAddTheme.setOnClickListener(v -> addCustomTheme());

        // Setup Correct Options Spinner
        ArrayAdapter<String> optAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, optionsLabels);
        spinnerCorrectOption.setAdapter(optAdapter);

        // Buttons
        btnSaveQuestion.setOnClickListener(v -> saveQuestion());
        btnClearForm.setOnClickListener(v -> clearForm());
    }

    private void loadCategories() {
        categoriesList.clear();
        categoriesList.addAll(Arrays.asList(defaultCategories));

        Set<String> savedCustom = prefs.getStringSet("custom_themes", new HashSet<>());
        for (String theme : savedCustom) {
            if (!categoriesList.contains(theme)) {
                categoriesList.add(theme);
            }
        }
    }

    private void addCustomTheme() {
        String newTheme = edtNewTheme.getText().toString().trim().toLowerCase().replaceAll("\\s+", "_");

        if (newTheme.isEmpty()) {
            edtNewTheme.setError("Saisissez un nom de thème (ex: Nourriture)");
            return;
        }

        if (categoriesList.contains(newTheme)) {
            Toast.makeText(this, "Ce thème existe déjà dans la liste !", Toast.LENGTH_SHORT).show();
            return;
        }

        categoriesList.add(newTheme);
        catAdapter.notifyDataSetChanged();

        // Save to SharedPreferences
        Set<String> savedCustom = new HashSet<>(prefs.getStringSet("custom_themes", new HashSet<>()));
        savedCustom.add(newTheme);
        prefs.edit().putStringSet("custom_themes", savedCustom).apply();

        // Select the newly added theme
        int index = categoriesList.indexOf(newTheme);
        if (index >= 0) {
            spinnerCategories.setSelection(index);
        }

        edtNewTheme.setText("");
        Toast.makeText(this, "Nouveau thème '" + newTheme + "' ajouté !", Toast.LENGTH_SHORT).show();
    }

    private void clearForm() {
        currentEditingQuestion = null;
        txtFormTitle.setText("Créer une nouvelle Question (" + selectedCategory + ")");
        edtQuestionText.setText("");
        edtOptionA.setText("");
        edtOptionB.setText("");
        edtOptionC.setText("");
        edtOptionD.setText("");
        spinnerCorrectOption.setSelection(0);
    }

    private void saveQuestion() {
        String qText = edtQuestionText.getText().toString().trim();
        String opA = edtOptionA.getText().toString().trim();
        String opB = edtOptionB.getText().toString().trim();
        String opC = edtOptionC.getText().toString().trim();
        String opD = edtOptionD.getText().toString().trim();
        int correctIdx = spinnerCorrectOption.getSelectedItemPosition();

        if (qText.isEmpty() || opA.isEmpty() || opB.isEmpty() || opC.isEmpty() || opD.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs de la question", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentEditingQuestion == null) {
            // New Question
            QuestionModel newQ = new QuestionModel(selectedCategory, qText, opA, opB, opC, opD, correctIdx);
            FirestoreHelper.addQuestion(newQ, new FirestoreHelper.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AdminPanelActivity.this, "Question enregistrée dans Firestore !", Toast.LENGTH_SHORT).show();
                    clearForm();
                    loadQuestionsForCategory();
                }

                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(AdminPanelActivity.this, "Erreur enregistrement : " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Update Question
            currentEditingQuestion.setCategory(selectedCategory);
            currentEditingQuestion.setQuestionText(qText);
            currentEditingQuestion.setOptionA(opA);
            currentEditingQuestion.setOptionB(opB);
            currentEditingQuestion.setOptionC(opC);
            currentEditingQuestion.setOptionD(opD);
            currentEditingQuestion.setCorrectAnswerIndex(correctIdx);

            FirestoreHelper.updateQuestion(currentEditingQuestion, new FirestoreHelper.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AdminPanelActivity.this, "Question mise à jour dans Firestore !", Toast.LENGTH_SHORT).show();
                    clearForm();
                    loadQuestionsForCategory();
                }

                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(AdminPanelActivity.this, "Erreur modification : " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void loadQuestionsForCategory() {
        layoutQuestionsList.removeAllViews();

        FirestoreHelper.getQuestionsByCategory(selectedCategory, new FirestoreHelper.OnQuestionsFetchedListener() {
            @Override
            public void onSuccess(List<QuestionModel> questions) {
                int count = (questions != null) ? questions.size() : 0;
                txtQuestionCount.setText("📊 Questions disponibles dans [" + selectedCategory + "] : " + count);

                if (count == 0) {
                    TextView emptyTv = new TextView(AdminPanelActivity.this);
                    emptyTv.setText("⚠️ Aucun quiz / question disponible dans le thème '" + selectedCategory
                            + "'.\nSeule la création est disponible : utilisez le formulaire ci-dessus pour ajouter la première question !");
                    emptyTv.setTextColor(0xFFFFCC00);
                    emptyTv.setTextSize(14f);
                    emptyTv.setPadding(16, 20, 16, 20);
                    emptyTv.setBackgroundColor(0x33FFCC00);
                    layoutQuestionsList.addView(emptyTv);
                    return;
                }

                for (int i = 0; i < questions.size(); i++) {
                    QuestionModel q = questions.get(i);
                    CardView card = createQuestionCard(q, i + 1);
                    layoutQuestionsList.addView(card);
                }
            }

            @Override
            public void onFailure(Exception e) {
                txtQuestionCount.setText("📊 Questions disponibles dans [" + selectedCategory + "] : 0");
                Toast.makeText(AdminPanelActivity.this, "Erreur chargement Firestore : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private CardView createQuestionCard(QuestionModel q, int index) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 8, 0, 8);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(0xDD3A3D5D);
        card.setRadius(10f);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(index + ". " + q.getQuestionText());
        tvTitle.setTextColor(0xFFFFFFFF);
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(tvTitle);

        TextView tvOptions = new TextView(this);
        tvOptions.setText("A: " + q.getOptionA() + " | B: " + q.getOptionB() + "\nC: " + q.getOptionC() + " | D: " + q.getOptionD()
                + "\nRéponse correcte : Option " + (q.getCorrectAnswerIndex() + 1));
        tvOptions.setTextColor(0xFFBBBBBB);
        tvOptions.setTextSize(13f);
        tvOptions.setPadding(0, 8, 0, 12);
        layout.addView(tvOptions);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnEdit = new Button(this);
        btnEdit.setText("Modifier");
        btnEdit.setTextSize(12f);
        btnEdit.setOnClickListener(v -> populateFormForEdit(q));

        Button btnDelete = new Button(this);
        btnDelete.setText("Supprimer");
        btnDelete.setTextSize(12f);
        btnDelete.setOnClickListener(v -> confirmDeleteQuestion(q));

        btnRow.addView(btnEdit);
        btnRow.addView(btnDelete);
        layout.addView(btnRow);

        card.addView(layout);
        return card;
    }

    private void populateFormForEdit(QuestionModel q) {
        currentEditingQuestion = q;
        txtFormTitle.setText("Modifier la Question #" + q.getDocumentId());
        edtQuestionText.setText(q.getQuestionText());
        edtOptionA.setText(q.getOptionA());
        edtOptionB.setText(q.getOptionB());
        edtOptionC.setText(q.getOptionC());
        edtOptionD.setText(q.getOptionD());
        spinnerCorrectOption.setSelection(q.getCorrectAnswerIndex());
    }

    private void confirmDeleteQuestion(QuestionModel q) {
        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Voulez-vous vraiment supprimer cette question de Firestore ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    FirestoreHelper.deleteQuestion(q.getDocumentId(), new FirestoreHelper.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(AdminPanelActivity.this, "Question supprimée de Firestore !", Toast.LENGTH_SHORT).show();
                            if (currentEditingQuestion != null && q.getDocumentId().equals(currentEditingQuestion.getDocumentId())) {
                                clearForm();
                            }
                            loadQuestionsForCategory();
                        }

                        @Override
                        public void onFailure(Exception e) {
                            Toast.makeText(AdminPanelActivity.this, "Erreur suppression : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
