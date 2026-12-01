package com.example.poll;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText emailInput, passwordInput;
    private Button loginButton;
    private RelativeLayout loadingOverlay;
    private TextView createAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();
        loadingOverlay = findViewById(R.id.loadingOverlay);
        emailInput = findViewById(R.id.emailEditText);
        passwordInput = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        createAccount = findViewById(R.id.signupLink);
        loginButton.setOnClickListener(v -> logIn());
        createAccount.setOnClickListener(v -> toSignUp());
    }

    private void toSignUp() {
        Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
        startActivity(intent);
    }

    private void logIn() {
        blockWidgets();
        String email = emailInput.getText().toString().toLowerCase(Locale.ROOT).trim();
        String password = passwordInput.getText().toString();
        loadingOverlay.setVisibility(View.VISIBLE);
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    unlockWidgets();
                    loadingOverlay.setVisibility(View.GONE);
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null && user.isEmailVerified()) {
                        Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();
                        toHomeScreen();
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Verificación pendiente")
                                .setMessage("Tu cuenta no ha sido verificada.")
                                .setPositiveButton("Reenviar correo", (dialog, which) -> reVerify(user))
                                .setNegativeButton("Cancelar", null)
                                .show();
                        mAuth.signOut();
                    }
                })
                .addOnFailureListener(e -> {
                    unlockWidgets();
                    loadingOverlay.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void reVerify(FirebaseUser user) {
        user.sendEmailVerification().addOnSuccessListener(v -> {
            Toast.makeText(this, "Se ha enviado un correo de verificación a tu cuenta institucional. Ingresa a este y sigue las instrucciones.", Toast.LENGTH_LONG).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void toHomeScreen() {
        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    private void blockWidgets() {
        loginButton.setVisibility(View.INVISIBLE);
        emailInput.setClickable(false);
        passwordInput.setClickable(false);
    }

    private void unlockWidgets() {
        loginButton.setVisibility(View.VISIBLE);
        emailInput.setClickable(true);
        passwordInput.setClickable(true);
    }


}
