package com.example.assignment4_firebase;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    LinearLayout rowsContainer;
    Button buttonAddWord, buttonSubmit, buttonRestart, buttonClear;
    TextView textViewMessage;

    DatabaseReference databaseWords;
    ArrayList<String> wordList;
    String targetWord;

    ArrayList<EditText[]> rows;
    int currentRowIndex = 0;
    final int TOTAL_ROWS = 6;

    ArrayList<Character> requiredLetters = new ArrayList<>();
    boolean hardMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rowsContainer = findViewById(R.id.rowsContainer);
        buttonAddWord = findViewById(R.id.buttonAddWord);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        buttonRestart = findViewById(R.id.buttonRestart);
        buttonClear = findViewById(R.id.buttonClear);
        textViewMessage = findViewById(R.id.textViewMessage);

        databaseWords = FirebaseDatabase.getInstance().getReference("words");
        wordList = new ArrayList<>();
        rows = new ArrayList<>();

        for (int i = 0; i < TOTAL_ROWS; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
            EditText[] letters = new EditText[5];
            for (int j = 0; j < 5; j++) {
                EditText et = new EditText(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                params.setMargins(4, 4, 4, 4);
                et.setLayoutParams(params);
                et.setTextSize(18);
                et.setMaxLines(1);
                et.setAllCaps(true);
                et.setTextColor(Color.BLACK);
                et.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1)});
                row.addView(et);
                letters[j] = et;
            }
            rowsContainer.addView(row);
            rows.add(letters);
        }

        databaseWords.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                wordList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    String word = data.getValue(String.class);
                    if (word != null && word.length() == 5)
                        wordList.add(word.toLowerCase());
                }
                pickRandomTarget();
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });

        buttonAddWord.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, Addwords.class));
        });

        buttonSubmit.setOnClickListener(v -> submitWord());

        buttonRestart.setOnClickListener(v -> {
            pickRandomTarget();
            clearAllRows();
            requiredLetters.clear();
            textViewMessage.setText("");
        });

        buttonClear.setOnClickListener(v -> {
            clearCurrentRow();
            textViewMessage.setText("");
        });
    }

    private void pickRandomTarget() {
        if (!wordList.isEmpty()) {
            int rand = new Random().nextInt(wordList.size());
            targetWord = wordList.get(rand);
        }
    }

    private void submitWord() {
        if (currentRowIndex >= TOTAL_ROWS) {
            Toast.makeText(this, "No more rows left!", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText[] currentRow = rows.get(currentRowIndex);
        StringBuilder userWordBuilder = new StringBuilder();
        for (EditText et : currentRow) {
            userWordBuilder.append(et.getText().toString().trim().toLowerCase());
        }
        String userWord = userWordBuilder.toString();

        if (userWord.length() != 5) {
            Toast.makeText(this, "Enter a 5-letter word!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (hardMode) {
            for (char c : requiredLetters) {
                if (!userWord.contains(String.valueOf(c))) {
                    Toast.makeText(this, "Hard Mode: Include all letters from previous correct guesses!", Toast.LENGTH_LONG).show();
                    return;
                }
            }
        }

        colorRow(currentRow, userWord);
        lockRow(currentRow);

        if (userWord.equals(targetWord)) {
            textViewMessage.setText("🎉 You Win!");
            textViewMessage.setTextColor(Color.GREEN);
        } else {
            textViewMessage.setText("Try again!");
            textViewMessage.setTextColor(Color.RED);
            currentRowIndex++;
            if (currentRowIndex >= TOTAL_ROWS) {
                textViewMessage.setText("💀 You Lose! Word was: " + targetWord);
            }
        }
    }

    private void lockRow(EditText[] row) {
        for (EditText et : row) {
            et.setEnabled(false);
        }
    }

    private void clearAllRows() {
        for (EditText[] row : rows) {
            for (EditText et : row) {
                et.setText("");
                et.setEnabled(true);
                et.setBackgroundColor(Color.TRANSPARENT);
            }
        }
        currentRowIndex = 0;
        requiredLetters.clear();
    }

    private void clearCurrentRow() {
        if (currentRowIndex < TOTAL_ROWS) {
            EditText[] row = rows.get(currentRowIndex);
            for (EditText et : row) {
                et.setText("");
                et.setEnabled(true);
                et.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    private void colorRow(EditText[] row, String guess) {
        char[] targetChars = targetWord.toCharArray();
        boolean[] matched = new boolean[5];

        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == targetChars[i]) {
                row[i].setBackgroundColor(Color.parseColor("#00FF00"));
                matched[i] = true;
                if (hardMode && !requiredLetters.contains(guess.charAt(i))) {
                    requiredLetters.add(guess.charAt(i));
                }
            }
        }

        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) != targetChars[i]) {
                boolean found = false;
                for (int j = 0; j < 5; j++) {
                    if (!matched[j] && guess.charAt(i) == targetChars[j]) {
                        found = true;
                        matched[j] = true;
                        break;
                    }
                }
                if (found) {
                    row[i].setBackgroundColor(Color.parseColor("#FFFF00")); // yellow
                } else {
                    row[i].setBackgroundColor(Color.parseColor("#D3D3D3")); // gray
                }
            }
        }
    }
}
