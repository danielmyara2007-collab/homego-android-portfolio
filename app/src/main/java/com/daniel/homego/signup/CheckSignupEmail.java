package com.daniel.homego.signup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.daniel.homego.GmailSender;
import com.daniel.homego.R;

import org.json.JSONException;
import org.json.JSONObject;

public class CheckSignupEmail extends AppCompatActivity {
    private String generatedCode;
    private String firstName, lastName, phone, email, birthDate;
    private Intent getData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_signup_email);

        initViews();

        generatedCode = getIntent().getStringExtra("code");

        TextView textViewCodeSent = findViewById(R.id.textWithEmail);
        EditText editTextVerificationCode = findViewById(R.id.checknum);
        Button buttonVerify = findViewById(R.id.Continue);
        TextView sendAgain = findViewById(R.id.ddntgtsms);

        if (email != null && !email.isEmpty()) {
            textViewCodeSent.setText("DEMO: no email sent. Use the local verification code shown below.");
        }

        sendAgain.setOnClickListener(v -> {
            if (email != null && !email.isEmpty()) {

                GmailSender.showVerificationCode(this, generatedCode);
            } else {
                Toast.makeText(CheckSignupEmail.this, "Email is missing!", Toast.LENGTH_SHORT).show();
            }
        });

        buttonVerify.setOnClickListener(v -> {
            String enteredCode = editTextVerificationCode.getText().toString().trim();
            if (enteredCode.equals(generatedCode)) {
                Intent intent = new Intent(CheckSignupEmail.this, SignupPassword.class);
                intent.putExtra("FirstName", firstName);
                intent.putExtra("LastName", lastName);
                intent.putExtra("BirthDate", birthDate);
                intent.putExtra("phone", phone);
                intent.putExtra("email", email);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(CheckSignupEmail.this, "Invalid code!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initViews() {
        getData = getIntent();
        phone = getData.getStringExtra("phone");
        email = getData.getStringExtra("email");
        firstName = getData.getStringExtra("FirstName");
        lastName = getData.getStringExtra("LastName");
        birthDate = getData.getStringExtra("BirthDate");
    }
}