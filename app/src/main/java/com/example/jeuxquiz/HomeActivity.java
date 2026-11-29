package com.example.jeuxquiz;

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

public class HomeActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView txtNomUtilisateur;
    private TextView txtVies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        prefs = getSharedPreferences("parametres_jeu", Context.MODE_PRIVATE);

        txtNomUtilisateur = findViewById(R.id.txtNomUtilisateur);
        txtVies = findViewById(R.id.txtVies);
        ImageButton btnEteindre = findViewById(R.id.btnEteindre);
        ImageButton btnParametres = findViewById(R.id.btnParametres);
        Button btnDemarrerJeu = findViewById(R.id.btnDemarrerJeu);

        // Appliquer la luminosité sauvegardée
        appliquerLuminosite(prefs.getInt("luminosite", 80));

        // Afficher le nom d'utilisateur
        mettreAJourEtatConnexion();

        // Bouton Éteindre / Déconnexion
        btnEteindre.setOnClickListener(v -> {
            prefs.edit()
                    .putBoolean("est_connecte", false)
                    .remove("utilisateur_connecte")
                    .apply();
            Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Icône paramètres
        btnParametres.setOnClickListener(v -> afficherParametres());

        // Bouton Démarrer le jeu
        btnDemarrerJeu.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SubjectActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mettreAJourEtatConnexion();
    }

    private void mettreAJourEtatConnexion() {
        String nomUser = prefs.getString("utilisateur_connecte", "Joueur");
        txtNomUtilisateur.setText("👤 " + nomUser);
        txtNomUtilisateur.setVisibility(View.VISIBLE);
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
        lp.screenBrightness = Math.max(pourcentage, 5) / 100f;
        getWindow().setAttributes(lp);
    }
}
