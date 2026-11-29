package com.example.jeuxquiz;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;

public class SigninActivity extends AppCompatActivity {

    private EditText etNomUtilisateur;
    private EditText etEmail;
    private EditText etMotDePasse;
    private EditText etConfirmerMotDePasse;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        prefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);

        etNomUtilisateur = findViewById(R.id.etNomUtilisateur);
        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        etConfirmerMotDePasse = findViewById(R.id.etConfirmerMotDePasse);
        Button btnSInscrire = findViewById(R.id.btnSInscrire);
        ImageButton btnRetour = findViewById(R.id.btnRetour);
        TextView tvSeConnecter = findViewById(R.id.tvSeConnecter);

        btnRetour.setOnClickListener(v -> finish());

        btnSInscrire.setOnClickListener(v -> tenterInscription());

        tvSeConnecter.setOnClickListener(v -> {
            Intent intent = new Intent(SigninActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void tenterInscription() {
        String nomUtilisateur = etNomUtilisateur.getText() != null ? etNomUtilisateur.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String motDePasse = etMotDePasse.getText() != null ? etMotDePasse.getText().toString().trim() : "";
        String confirmerMotDePasse = etConfirmerMotDePasse.getText() != null ? etConfirmerMotDePasse.getText().toString().trim() : "";

        if (TextUtils.isEmpty(nomUtilisateur)) {
            etNomUtilisateur.setError("Please enter your username");
            etNomUtilisateur.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Please enter your email address");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(motDePasse)) {
            etMotDePasse.setError("Please enter your password");
            etMotDePasse.requestFocus();
            return;
        }

        if (motDePasse.length() < 6) {
            etMotDePasse.setError("Password must be at least 6 characters long");
            etMotDePasse.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmerMotDePasse)) {
            etConfirmerMotDePasse.setError("Please confirm your password");
            etConfirmerMotDePasse.requestFocus();
            return;
        }

        if (!motDePasse.equals(confirmerMotDePasse)) {
            etConfirmerMotDePasse.setError("Passwords do not match");
            etConfirmerMotDePasse.requestFocus();
            return;
        }

        // Vérifier si le nom d'utilisateur ou l'email existe déjà
        if (prefs.contains("user_pwd_" + nomUtilisateur)) {
            etNomUtilisateur.setError("This username already exists");
            etNomUtilisateur.requestFocus();
            return;
        }

        if (prefs.contains("email_to_user_" + email)) {
            etEmail.setError("This email is already in use");
            etEmail.requestFocus();
            return;
        }

        // Sauvegarder les identifiants de l'utilisateur
        Set<String> users = prefs.getStringSet("registered_users", new HashSet<>());
        Set<String> newUsers = new HashSet<>(users);
        newUsers.add(nomUtilisateur);

        prefs.edit()
                .putString("user_pwd_" + nomUtilisateur, motDePasse)
                .putString("user_email_" + nomUtilisateur, email)
                .putString("email_to_user_" + email, nomUtilisateur)
                .putStringSet("registered_users", newUsers)
                .apply();

        Toast.makeText(this, "Registration successful! Please log in.", Toast.LENGTH_LONG).show();

        // Rediriger vers LoginActivity
        Intent intent = new Intent(SigninActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}