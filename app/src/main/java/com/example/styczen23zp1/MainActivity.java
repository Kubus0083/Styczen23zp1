package com.example.styczen23zp1;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String LOWERCASE_LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()_+-=";

    private static final String[] POSITIONS = {
            "Kierownik",
            "Starszy programista",
            "Młodszy programista",
            "Tester"
    };

    private final Random random = new Random();
    private final List<String> approvedEmployees = new ArrayList<>();

    private EditText etFirstName;
    private EditText etLastName;
    private Spinner spPosition;
    private EditText etPasswordLength;
    private CheckBox cbUpperCase;
    private CheckBox cbDigits;
    private CheckBox cbSpecialChars;
    private TextView tvPasswordStrength;
    private TextView tvEmployeesHeader;
    private TextView tvEmployeesList;

    private String generatedPassword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        spPosition = findViewById(R.id.spPosition);
        etPasswordLength = findViewById(R.id.etPasswordLength);
        cbUpperCase = findViewById(R.id.cbUpperCase);
        cbDigits = findViewById(R.id.cbDigits);
        cbSpecialChars = findViewById(R.id.cbSpecialChars);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        tvEmployeesHeader = findViewById(R.id.tvEmployeesHeader);
        tvEmployeesList = findViewById(R.id.tvEmployeesList);

        Button btnGeneratePassword = findViewById(R.id.btnGeneratePassword);
        Button btnSubmitEmployee = findViewById(R.id.btnSubmitEmployee);
        Button btnCopyGeneratedPassword = findViewById(R.id.btnCopyGeneratedPassword);
        Button btnClearForm = findViewById(R.id.btnClearForm);

        ArrayAdapter<String> positionAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                POSITIONS
        );
        positionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPosition.setAdapter(positionAdapter);

        btnGeneratePassword.setOnClickListener(v -> handleGeneratePassword());
        btnSubmitEmployee.setOnClickListener(v -> handleSubmitEmployee());
        btnCopyGeneratedPassword.setOnClickListener(v -> copyPasswordToClipboard(generatedPassword));
        btnClearForm.setOnClickListener(v -> clearForm());
    }

    private void handleGeneratePassword() {
        int length = parsePasswordLength();
        if (length <= 0) {
            Toast.makeText(this, "Podaj liczbę znaków większą od 0", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean useUpper = cbUpperCase.isChecked();
        boolean useDigits = cbDigits.isChecked();
        boolean useSpecial = cbSpecialChars.isChecked();

        char[] chars = new char[length];
        for (int i = 0; i < length; i++) {
            chars[i] = pickRandomChar(LOWERCASE_LETTERS);
        }

        int nextGuaranteedIndex = 0;

        if (useDigits && nextGuaranteedIndex < length) {
            chars[nextGuaranteedIndex++] = pickRandomChar(DIGITS);
        }
        if (useSpecial && nextGuaranteedIndex < length) {
            chars[nextGuaranteedIndex++] = pickRandomChar(SPECIAL_CHARS);
        }
        if (useUpper && nextGuaranteedIndex < length) {
            chars[nextGuaranteedIndex] = pickRandomChar(UPPERCASE_LETTERS);
        }

        generatedPassword = new String(chars);
        updatePasswordStrengthLabel(length, useUpper, useDigits, useSpecial);

        new AlertDialog.Builder(this)
                .setMessage(generatedPassword)
                .setPositiveButton("OK", null)
                .setNeutralButton("Kopiuj", (dialog, which) -> copyPasswordToClipboard(generatedPassword))
                .show();
    }

    private int parsePasswordLength() {
        String raw = etPasswordLength.getText().toString().trim();
        if (raw.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private char pickRandomChar(String alphabet) {
        int index = random.nextInt(alphabet.length());
        return alphabet.charAt(index);
    }

    private void updatePasswordStrengthLabel(int length, boolean useUpper, boolean useDigits, boolean useSpecial) {
        int criteriaScore = (length >= 8 ? 1 : 0)
                + (useUpper ? 1 : 0)
                + (useDigits ? 1 : 0)
                + (useSpecial ? 1 : 0);

        String strength;
        if (length >= 10 && criteriaScore >= 3) {
            strength = "Silne";
        } else if (length >= 6 && criteriaScore >= 2) {
            strength = "Średnie";
        } else {
            strength = "Słabe";
        }

        tvPasswordStrength.setText("Siła hasła: " + strength + " (długość: " + length + ")");
    }

    private void handleSubmitEmployee() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String position = spPosition.getSelectedItem() != null
                ? spPosition.getSelectedItem().toString()
                : "";

        String summaryMessage = "Dane pracownika: "
                + firstName + " " + lastName + " " + position
                + " Hasło: " + generatedPassword;

        approvedEmployees.add(firstName + " " + lastName + " (" + position + ") — Hasło: " + generatedPassword);
        updateEmployeesListView();

        new AlertDialog.Builder(this)
                .setMessage(summaryMessage)
                .setPositiveButton("OK", null)
                .show();
    }

    private void copyPasswordToClipboard(String password) {
        if (password == null || password.isEmpty()) {
            Toast.makeText(this, "Najpierw wygeneruj hasło", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Wygenerowane hasło", password);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Skopiowano hasło do schowka", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etFirstName.setText("");
        etLastName.setText("");
        spPosition.setSelection(0);
        etPasswordLength.setText("");
        cbUpperCase.setChecked(true);
        cbDigits.setChecked(false);
        cbSpecialChars.setChecked(false);
        generatedPassword = "";
        tvPasswordStrength.setText("Siła hasła: brak wygenerowanego hasła");
    }

    private void updateEmployeesListView() {
        tvEmployeesHeader.setText("Zatwierdzeni pracownicy (" + approvedEmployees.size() + "):");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < approvedEmployees.size(); i++) {
            builder.append(i + 1).append(". ").append(approvedEmployees.get(i));
            if (i < approvedEmployees.size() - 1) {
                builder.append("\n");
            }
        }
        tvEmployeesList.setText(builder.toString());
    }
}