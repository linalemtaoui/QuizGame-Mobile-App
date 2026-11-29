package com.example.jeuxquiz;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etIdentifiant;
    private EditText etMotDePasse;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);

        etIdentifiant = findViewById(R.id.etIdentifiant);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        Button btnSeConnecter = findViewById(R.id.btnSeConnecter);
        ImageButton btnRetour = findViewById(R.id.btnRetour);
        TextView tvSInscrire = findViewById(R.id.tvSInscrire);

        btnRetour.setOnClickListener(v -> finish());

        btnSeConnecter.setOnClickListener(v -> tenterConnexion());

        tvSInscrire.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SigninActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void tenterConnexion() {
        String identifiant = etIdentifiant.getText() != null ? etIdentifiant.getText().toString().trim() : "";
        String motDePasse = etMotDePasse.getText() != null ? etMotDePasse.getText().toString().trim() : "";

        if (TextUtils.isEmpty(identifiant)) {
            etIdentifiant.setError("Please enter your username or email");
            etIdentifiant.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(motDePasse)) {
            etMotDePasse.setError("Please enter your password");
            etMotDePasse.requestFocus();
            return;
        }

        // Résoudre l'identifiant (si c'est un email, récupérer le nom d'utilisateur associé)
        String username = identifiant;
        if (identifiant.contains("@")) {
            username = prefs.getString("email_to_user_" + identifiant, null);
        }

        // Vérifier si le compte existe
        if (username == null || !prefs.contains("user_pwd_" + username)) {
            etIdentifiant.setError("This account does not exist. Please sign up.");
            etIdentifiant.requestFocus();
            return;
        }

        // Vérifier le mot de passe
        String motDePasseEnregistre = prefs.getString("user_pwd_" + username, "");
        if (!motDePasseEnregistre.equals(motDePasse)) {
            etMotDePasse.setError("Incorrect password");
            etMotDePasse.requestFocus();
            return;
        }

        // Sauvegarder la session utilisateur
        prefs.edit()
                .putString("utilisateur_connecte", username)
                .putBoolean("est_connecte", true)
                .apply();

        Toast.makeText(this, "Login successful! Welcome " + username, Toast.LENGTH_SHORT).show();

        // Rediriger vers la nouvelle page vide (HomeActivity)
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}