package com.example.jeuxquiz;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView txtVies;
    private TextView txtNomUtilisateur;
    private Button btnLogin;
    private int vies = 3;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);

        txtVies = findViewById(R.id.txtVies);
        txtNomUtilisateur = findViewById(R.id.txtNomUtilisateur);
        btnLogin = findViewById(R.id.btnLogin);
        Button btnSignIn = findViewById(R.id.btnSignIn);
        Button btnProgressRecords = findViewById(R.id.btnProgressRecords);
        ImageButton btnParametres = findViewById(R.id.btnParametres);
        ImageButton btnEteindre = findViewById(R.id.btnEteindre);
        ImageButton btnAdminSecret = findViewById(R.id.btnAdminSecret);

        // Appliquer la luminosité sauvegardée
        appliquerLuminosite(prefs.getInt("luminosite", 80));

        // Bouton Éteindre : ferme l'application
        btnEteindre.setOnClickListener(v -> finishAffinity());

        // Bouton Login / Logout
        btnLogin.setOnClickListener(v -> {
            boolean estConnecte = prefs.getBoolean("est_connecte", false);
            if (estConnecte) {
                // Déconnexion
                prefs.edit().putBoolean("est_connecte", false).remove("utilisateur_connecte").apply();
                Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
                mettreAJourEtatConnexion();
            } else {
                // Aller vers la page de login
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        // Bouton Sign in
        btnSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SigninActivity.class);
            startActivity(intent);
        });

        // Bouton Progression & Records
        btnProgressRecords.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserProgressActivity.class);
            startActivity(intent);
        });

        // Icône paramètres
        btnParametres.setOnClickListener(v -> afficherParametres());

        // Bouton secret Administrateur
        btnAdminSecret.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mettreAJourEtatConnexion();
    }

    private void mettreAJourEtatConnexion() {
        boolean estConnecte = prefs.getBoolean("est_connecte", false);
        if (estConnecte) {
            String nomUser = prefs.getString("utilisateur_connecte", "Joueur");
            txtNomUtilisateur.setText("👤 " + nomUser);
            txtNomUtilisateur.setVisibility(View.VISIBLE);
            btnLogin.setText("LOGOUT");
        } else {
            txtNomUtilisateur.setVisibility(View.GONE);
            btnLogin.setText("LOGIN");
        }
    }

    private void afficherParametres() {
        View vue = LayoutInflater.from(this).inflate(R.layout.dialog_parametres, null);

        Switch switchSon = vue.findViewById(R.id.switchSon);
        Switch switchVibration = vue.findViewById(R.id.switchVibration);
        SeekBar seekLuminosite = vue.findViewById(R.id.seekLuminosite);

        // Charger les valeurs sauvegardées
        switchSon.setChecked(prefs.getBoolean("son", true));
        switchVibration.setChecked(prefs.getBoolean("vibration", true));
        seekLuminosite.setProgress(prefs.getInt("luminosite", 80));

        // Luminosité en direct
        seekLuminosite.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                appliquerLuminosite(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("Paramètres du jeu")
                .setView(vue)
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    prefs.edit()
                            .putBoolean("son", switchSon.isChecked())
                            .putBoolean("vibration", switchVibration.isChecked())
                            .putInt("luminosite", seekLuminosite.getProgress())
                            .apply();
                })
                .setNegativeButton("Annuler", (dialog, which) ->
                        appliquerLuminosite(prefs.getInt("luminosite", 80)))
                .show();
    }

    private void appliquerLuminosite(int pourcentage) {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = Math.max(pourcentage, 5) / 100f; // min 5 % pour ne pas avoir un écran noir
        getWindow().setAttributes(lp);
    }
}
