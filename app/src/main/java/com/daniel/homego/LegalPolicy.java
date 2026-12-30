package com.daniel.homego;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.daniel.homego.Navigations.Explore;

public class LegalPolicy extends AppCompatActivity {
    private ImageButton back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_legal_policy);

        back = findViewById(R.id.backToProfile);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(LegalPolicy.this, Explore.class);
            startActivity(intent);
        });



    }
}