package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.OnBackPressedCallback;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity {

    private EditText editNote;
    private Button buttonSave;

    private ArrayList<String> notes;
    private ArrayAdapter<String> adapter;

    private SharedPreferences preferences;


    private int editPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        TextView textTitle = findViewById(R.id.textTitle);
        editNote = findViewById(R.id.editNote);
        buttonSave = findViewById(R.id.buttonSave);
        ListView listNotes = findViewById(R.id.listNotes);
        Button buttonBack = findViewById(R.id.buttonBack);


        String title = getIntent().getStringExtra("title");

        if (title != null) {
            textTitle.setText(title);
        }


        preferences = getSharedPreferences(
                "NotesStorage", MODE_PRIVATE
        );

        notes = new ArrayList<>();


        loadNotes();


        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                notes
        );

        listNotes.setAdapter(adapter);


        registerForContextMenu(listNotes);


        buttonSave.setOnClickListener(v -> addOrEditNote());


        buttonBack.setOnClickListener(v -> returnToMain());


        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        returnToMain();
                    }
                }
        );


        if (savedInstanceState != null) {

            editPosition = savedInstanceState
                    .getInt("editPosition", -1);

            if (editPosition >= 0
                    && editPosition < notes.size()) {

                buttonSave.setText("Сохранить изменения");

            } else {
                editPosition = -1;
            }
        }
    }


    private void addOrEditNote() {

        String text = editNote.getText().toString().trim();

        if (text.isEmpty()) {

            Toast.makeText(
                    this,
                    "Введите текст заметки",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (editPosition == -1) {


            notes.add(text);

            Toast.makeText(
                    this,
                    "Заметка добавлена",
                    Toast.LENGTH_SHORT
            ).show();

        } else {


            notes.set(editPosition, text);

            Toast.makeText(
                    this,
                    "Заметка изменена",
                    Toast.LENGTH_SHORT
            ).show();
        }

        resetEditor();

        adapter.notifyDataSetChanged();

        saveNotes();
    }


    @Override
    public void onCreateContextMenu(
            ContextMenu menu,
            View v,
            ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, v, menuInfo);

        if (v.getId() == R.id.listNotes) {

            menu.setHeaderTitle("Действия с заметкой");

            getMenuInflater().inflate(
                    R.menu.context_menu, menu
            );
        }
    }


    @Override
    public boolean onContextItemSelected(MenuItem item) {

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo)
                        item.getMenuInfo();

        if (info == null) {
            return super.onContextItemSelected(item);
        }

        int position = info.position;

        if (item.getItemId() == R.id.menu_edit) {

            editPosition = position;


            editNote.setText(notes.get(position));

            editNote.setSelection(editNote.length());

            editNote.requestFocus();

            buttonSave.setText("Сохранить изменения");

            return true;
        }

        if (item.getItemId() == R.id.menu_delete) {

            deleteNote(position);

            return true;
        }

        return super.onContextItemSelected(item);
    }


    private void deleteNote(int position) {

        new AlertDialog.Builder(this)
                .setTitle("Удаление")
                .setMessage("Удалить выбранную заметку?")

                .setPositiveButton("Да", (dialog, which) -> {

                    notes.remove(position);

                    if (editPosition == position) {

                        resetEditor();

                    } else if (editPosition > position) {

                        editPosition--;
                    }

                    adapter.notifyDataSetChanged();

                    saveNotes();

                    Toast.makeText(
                            this,
                            "Заметка удалена",
                            Toast.LENGTH_SHORT
                    ).show();
                })

                .setNegativeButton("Нет", null)

                .show();
    }


    private void resetEditor() {

        editPosition = -1;

        editNote.setText("");

        buttonSave.setText("Добавить");
    }


    private void saveNotes() {

        JSONArray jsonArray = new JSONArray();

        for (String note : notes) {

            jsonArray.put(note);
        }

        preferences.edit()
                .putString("notes", jsonArray.toString())
                .apply();
    }


    private void loadNotes() {

        String json = preferences.getString("notes", "[]");

        try {

            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {

                notes.add(jsonArray.getString(i));
            }

        } catch (JSONException e) {

            Toast.makeText(
                    this,
                    "Ошибка загрузки заметок",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }


    private void returnToMain() {

        Intent resultIntent = new Intent();

        resultIntent.putExtra("notes_count", notes.size());

        setResult(RESULT_OK, resultIntent);

        finish();
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putInt("editPosition", editPosition);

        super.onSaveInstanceState(outState);
    }
}