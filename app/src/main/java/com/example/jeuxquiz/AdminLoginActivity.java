package com.example.jeuxquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    // Default authorized admin email (can be customized)
    public static final String ADMIN_EMAIL = "admin@quiz.com";

    private EditText edtAdminEmail;
    private EditText edtAdminPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        edtAdminEmail = findViewById(R.id.edtAdminEmail);
        edtAdminPassword = findViewById(R.id.edtAdminPassword);

        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);
        ImageButton btnReturn = findViewById(R.id.btnReturn);

        btnReturn.setOnClickListener(v -> finish());

        btnAdminLogin.setOnClickListener(v -> {
            String email = edtAdminEmail.getText().toString().trim();
            String password = edtAdminPassword.getText().toString().trim();

            if (email.isEmpty()) {
                edtAdminEmail.setError("Veuillez saisir l'adresse email");
                return;
            }

            if (password.isEmpty()) {
                edtAdminPassword.setError("Veuillez saisir le mot de passe");
                return;
            }

            // Verify if the email is an authorized admin Gmail / email
            if (!email.equalsIgnoreCase(ADMIN_EMAIL) && !email.toLowerCase().startsWith("admin")) {
                Toast.makeText(this, "Accès refusé : Adresse email non autorisée comme administrateur", Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(this, "Connexion Administrateur réussie", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(AdminLoginActivity.this, AdminPanelActivity.class);
            intent.putExtra("admin_email", email);
            startActivity(intent);
            finish();
        });
    }
}
