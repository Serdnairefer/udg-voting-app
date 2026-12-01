package com.example.poll;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class SignUpActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText emailInput, passwordInput, passwordRepeat;
    private Button loginButton;
    private RelativeLayout loadingOverlay;
    private TextView sendVerify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        mAuth = FirebaseAuth.getInstance();
        loadingOverlay = findViewById(R.id.loadingOverlay);
        emailInput = findViewById(R.id.emailEditText);
        passwordInput = findViewById(R.id.passwordEditText);
        passwordRepeat = findViewById(R.id.passwordEditText2);
        loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(v -> registerUser());
    }

    private void blockWidgets() {
        loginButton.setVisibility(View.INVISIBLE);
        emailInput.setClickable(false);
        passwordInput.setClickable(false);
        passwordRepeat.setClickable(false);

    }

    private void unlockWidgets() {
        loginButton.setVisibility(View.VISIBLE);
        emailInput.setClickable(true);
        passwordInput.setClickable(true);
        passwordRepeat.setClickable(true);
    }

    private void registerUser() {
        blockWidgets();
        String email = emailInput.getText().toString().toLowerCase(Locale.ROOT).trim();
        String password = passwordInput.getText().toString();
        String password_sure = passwordRepeat.getText().toString();
        if (!validateCredentials(email)) {
            return;
        } else if (!password.equals(password_sure)) {
            Toast.makeText(getApplicationContext(), "Contraseñas no coinciden, intenta de nuevo.", Toast.LENGTH_SHORT).show();
            unlockWidgets();
            return;
        }
        loadingOverlay.setVisibility(View.VISIBLE);
        mAuth.createUserWithEmailAndPassword(email, password).addOnSuccessListener(result -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                user.sendEmailVerification().addOnCompleteListener(task -> {
                    loadingOverlay.setVisibility(View.GONE);
                    unlockWidgets();
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Se ha enviado un correo de verificación a tu cuenta institucional. Ingresa a este y sigue las instrucciones.", Toast.LENGTH_LONG).show();
                        FirebaseAuth.getInstance().signOut();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al verificar credenciales; intente de nuevo.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).addOnFailureListener(error -> {
            loadingOverlay.setVisibility(View.GONE);
            unlockWidgets();
            Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private boolean validateCredentials(String email) {
        if (!email.endsWith("@alumnos.udg.mx")) {
            Toast.makeText(getApplicationContext(), "ERROR", Toast.LENGTH_SHORT).show();
            unlockWidgets();
            return false;
        } else {
            return true;
        }
    }
}
