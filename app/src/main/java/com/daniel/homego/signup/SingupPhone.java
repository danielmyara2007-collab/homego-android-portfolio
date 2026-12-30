package com.daniel.homego.signup;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.LegalPolicy;
import com.daniel.homego.R;

public class SingupPhone extends AppCompatActivity {

    private EditText editTextPhone;
    private TextView legal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_singup_phone);

        editTextPhone = findViewById(R.id.phoneText);
        Button continueButton = findViewById(R.id.Continue);
        legal = findViewById(R.id.legal);


        legal.setOnClickListener(v -> {
            Intent intent = new Intent(this, LegalPolicy.class);
            startActivity(intent);
        });

        continueButton.setOnClickListener(v -> {
            String phone = editTextPhone.getText().toString().trim();

            if (phone.isEmpty()) {
                Toast.makeText(this, "Enter your phone number", Toast.LENGTH_SHORT).show();
            }
            else {
                Intent intent = new Intent(SingupPhone.this, SignupEmail.class);
                intent.putExtra("phone", phone);
                startActivity(intent);
                finish();
            }
        });
    }
}