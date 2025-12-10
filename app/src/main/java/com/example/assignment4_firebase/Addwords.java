package com.example.assignment4_firebase;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class Addwords extends AppCompatActivity {

    EditText editTextWord;
    TextView textViewLabel;
    Button buttonSaveWord, buttonCancel, buttonClearDatabase;

    DatabaseReference databaseWords;
    ArrayList<String> wordList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_words);

        editTextWord = findViewById(R.id.editTextWord);
        textViewLabel = findViewById(R.id.textViewLabel);
        buttonSaveWord = findViewById(R.id.buttonSaveWord);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonClearDatabase = findViewById(R.id.buttonClearDatabase);

        databaseWords = FirebaseDatabase.getInstance().getReference("words");
        wordList = new ArrayList<>();

        databaseWords.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                wordList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String word = data.getValue(String.class);
                    if (word != null) wordList.add(word.toLowerCase());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        buttonSaveWord.setOnClickListener(v -> addWord());

        buttonCancel.setOnClickListener(v -> finish());

        buttonClearDatabase.setOnClickListener(v -> databaseWords.removeValue().addOnSuccessListener(aVoid ->
                Toast.makeText(Addwords.this, "Word bank cleared!", Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(Addwords.this, "Failed to clear: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        ));
    }

    private void addWord() {
        String word = editTextWord.getText().toString().trim();

        textViewLabel.setTextColor(Color.BLACK);

        if (word.isEmpty()) {
            textViewLabel.setTextColor(Color.parseColor("#800080"));
            Toast.makeText(this, "Error: Word cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (word.length() != 5) {
            textViewLabel.setTextColor(Color.parseColor("#800080"));
            Toast.makeText(this, "Error: Word must be exactly 5 letters!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!word.matches("[a-zA-Z]+")) {
            textViewLabel.setTextColor(Color.parseColor("#800080"));
            Toast.makeText(this, "Error: Word must contain letters only!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (wordList.contains(word.toLowerCase())) {
            textViewLabel.setTextColor(Color.parseColor("#800080"));
            Toast.makeText(this, "Error: Word already exists in the word bank!", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = databaseWords.push().getKey();
        if (id != null) {
            databaseWords.child(id).setValue(word)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Word saved!", Toast.LENGTH_SHORT).show();
                        editTextWord.setText("");
                        textViewLabel.setTextColor(Color.BLACK);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }
}
