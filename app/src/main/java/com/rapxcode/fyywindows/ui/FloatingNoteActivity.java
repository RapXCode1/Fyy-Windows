package com.rapxcode.fyywindows.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import com.google.android.material.button.MaterialButton;
import com.rapxcode.fyywindows.R;

public class FloatingNoteActivity extends Activity {
    private static final String PREFS_NAME = "floating_note_prefs";
    private static final String KEY_NOTE = "note_text";

    private EditText etNote;
    private MaterialButton btnSave, btnCancel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_floating_note);
        etNote = findViewById(R.id.et_note);
        btnSave = findViewById(R.id.btn_save_note);
        btnCancel = findViewById(R.id.btn_cancel_note);

        // Load persisted note if exists
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_NOTE, "");
        etNote.setText(saved);

        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> {
            String text = etNote.getText().toString();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_NOTE, text);
            editor.apply();
            Toast.makeText(this, "Catatan disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
