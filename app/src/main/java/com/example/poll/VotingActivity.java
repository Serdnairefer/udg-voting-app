package com.example.poll;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class VotingActivity extends AppCompatActivity {

    FirebaseFirestore db = FirebaseFirestore.getInstance();
    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
    RelativeLayout loadingOverlay;
    Button confirmVoteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db.collection("votes")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        // User already voted, go to Thank You screen
                        Intent intent = new Intent(VotingActivity.this, ThanksActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Show voting UI as usual
                        setContentView(R.layout.activity_voting);
                        loadingOverlay = findViewById(R.id.loadingOverlay);
                        setupVoteForm();  // You can move your logic from before into this method
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to check vote status.", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupVoteForm() {
        RadioGroup candidateGroup = findViewById(R.id.candidateGroup);
        confirmVoteButton = findViewById(R.id.confirmVoteButton);
        confirmVoteButton.setOnClickListener(v -> {
            int selectedId = candidateGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Selecciona tu candidato de preferencia.", Toast.LENGTH_SHORT).show();
                return;
            }
            RadioButton selectedRadioButton = findViewById(selectedId);
            String selectedCandidate = selectedRadioButton.getText().toString();

            // Show confirmation dialog
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar voto")
                    .setMessage("Deseas votar por la " + selectedCandidate + "?")
                    .setPositiveButton("Sí", (dialog, which) -> submitVote(selectedCandidate))
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void submitVote(String candidate) {
        if (this.user == null) return;
        blockWidgets();
        // Save the vote (collection: "votes", document: user UID)
        this.db.collection("votes")
                .document(user.getUid())
                .set(new HashMap<String, Object>() {{
                    put("candidate", candidate);
                    put("timestamp", FieldValue.serverTimestamp());
                }})
                .addOnSuccessListener(aVoid -> {
                    unlockWidgets();
                    Toast.makeText(VotingActivity.this, "¡Tu voto ha sido registrado!", Toast.LENGTH_SHORT).show();
                    // Go back to Home or thank you screen
                    finish();
                })
                .addOnFailureListener(e -> {
                    unlockWidgets();
                    Toast.makeText(VotingActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void blockWidgets() {
        confirmVoteButton.setVisibility(View.INVISIBLE);
        loadingOverlay.setVisibility(View.VISIBLE);
    }

    private void unlockWidgets() {
        confirmVoteButton.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.GONE);
    }
}
