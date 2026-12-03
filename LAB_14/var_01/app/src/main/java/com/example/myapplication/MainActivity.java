package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class MainActivity extends AppCompatActivity {

    private TextView textInfo;

    private final ActivityResultLauncher<Intent> notesLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            int count = result.getData()
                                    .getIntExtra("notes_count", 0);

                            textInfo.setText("Количество заметок: " + count);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView imageSun = findViewById(R.id.imageSun);
        Button buttonNext = findViewById(R.id.buttonNext);
        textInfo = findViewById(R.id.textInfo);

        Animation animation = AnimationUtils.loadAnimation(
                this, R.anim.rotate_sun
        );


        imageSun.startAnimation(animation);


        buttonNext.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    NotesActivity.class
            );


            intent.putExtra("title", "Мои заметки");

            notesLauncher.launch(intent);
        });
    }
}