package com.example.assignment4_firebase;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Addwords extends AppCompatActivity {

    EditText editTextWord;
    Button buttonSaveWord;
    DatabaseReference databaseWords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_words);

        editTextWord = findViewById(R.id.editTextWord);
        buttonSaveWord = findViewById(R.id.buttonSaveWord);

        // connect to Firebase "words" node
        databaseWords = FirebaseDatabase.getInstance().getReference("words");

        buttonSaveWord.setOnClickListener(v -> saveWord());
    }

    private void saveWord() {
        String word = editTextWord.getText().toString().trim();

        if (word.isEmpty()) {
            Toast.makeText(this, "Please enter a word.", Toast.LENGTH_SHORT).show();
            return;
        }

        // create a unique id
        String id = databaseWords.push().getKey();

        databaseWords.child(id).setValue(word)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Word saved!", Toast.LENGTH_SHORT).show()
                ).addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );

        finish(); // go back to MainActivity
    }
}
