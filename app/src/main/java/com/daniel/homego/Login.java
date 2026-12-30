package com.daniel.homego;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.signup.SingupPhone;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Login extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText phoneInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Boolean logOut = getIntent().getBooleanExtra("logOut", false);

        auth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null && !logOut) {
            startActivity(new Intent(Login.this, Explore.class));
            finish();
            return;
        }

        phoneInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.Password);
        TextView textViewSignUp = findViewById(R.id.SignUpButton);
        Button Continue = findViewById(R.id.Continue);

        textViewSignUp.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, SingupPhone.class));
        });

        Continue.setOnClickListener(v -> {
            String email = phoneInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(Login.this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(Login.this, "Login successful!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(Login.this, Explore.class));
                            finish();
                        } else {
                            Toast.makeText(Login.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}