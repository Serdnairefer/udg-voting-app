package com.example.poll;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        TextView welcomeText = findViewById(R.id.welcomeText);
        Button voteButton = findViewById(R.id.voteButton);
        Button viewResultsButton = findViewById(R.id.viewResultsButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button viewProposalsButton = findViewById(R.id.viewProposals);

        // Get current user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        int index = user.getEmail().indexOf(".");
        if (user != null) {
            String name = user.getEmail().substring(0, index);
            welcomeText.setText("Bienvenido, " + name.substring(0,1).toUpperCase(Locale.ROOT) + name.substring(1));
        } else {
            finish();
        }

        voteButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, VotingActivity.class);
            startActivity(intent);
        });

        viewResultsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ResultsActivity.class);
            startActivity(intent);
        });

        viewProposalsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProposalsActivity.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            // Go back to login
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
