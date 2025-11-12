package com.example.sqldalej;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
public class MainActivity extends AppCompatActivity {
    private  DatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private RecyclerView recyclerView;
    private NoteAdapter adapter;
    private List<Note> noteList;
    private TextView textViewEmpty;
    private EditText editTextNote;
    private Button buttonAddNote;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        database = dbHelper.getWritableDatabase();
        noteList = new ArrayList<>();

        textViewEmpty = findViewById(R.id.textView_empty);
        editTextNote = findViewById(R.id.editText_note);
        buttonAddNote = findViewById(R.id.button_add_note);
        recyclerView = findViewById(R.id.recyclerView_notes);

        adapter = new NoteAdapter(noteList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        buttonAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNote();
            }
        });
        loadNotes();
    }
    private void addNote() {
        String content = editTextNote.getText().toString().trim();
        if (content.isEmpty()) {
            return;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CONTENT, content);
        database.insert(DatabaseHelper.TABLE_NAME, null, values);
        editTextNote.setText(""); // Wyczyść pole
        loadNotes(); // Odśwież listę
    }
    private void loadNotes() {
        noteList.clear();
        String sortOrder = DatabaseHelper.COLUMN_ID + " DESC";
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                sortOrder
        );
        // Przetwarzanie kursora
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndex(DatabaseHelper.COLUMN_ID));
                String content = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_CONTENT));
                noteList.add(new Note(id, content));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged(); // Powiadom adapter o zmianach
        checkIfEmpty(); // Sprawdź, czy lista jest pusta (Zadanie 4)
    }
    // --- ZADANIE 3: Implementacja usuwania ---
    // 2. Napisz nową metodę
    // (Metoda jest publiczna, aby Adapter miał do niej dostęp)
    public void deleteNote(long id) {
        database.delete(
                DatabaseHelper.TABLE_NAME,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        // 3. Po usunięciu, odśwież listę
        loadNotes();
    }
    // --- ZADANIE 4: Wyświetlanie komunikatu "Brak danych" ---
    private void checkIfEmpty() {
        if (noteList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Zamknij bazę danych, aby uniknąć wycieków pamięci
        dbHelper.close();
    }
}