package com.daniel.homego.signup;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.daniel.homego.GmailSender;
import com.daniel.homego.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class SignupEmail extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup_email);

        EditText firstName = findViewById(R.id.firstName);
        EditText lastName = findViewById(R.id.lastName);
        EditText email = findViewById(R.id.email);
        EditText birthday = findViewById(R.id.birthday);
        Button Continue = findViewById(R.id.continue1);

        String phone = getIntent().getStringExtra("phone");

        birthday.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    SignupEmail.this, (view, year1, month1, dayOfMonth) -> {
                String birthDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                birthday.setText(birthDate);
            }, year, month, day);
            datePickerDialog.show();
        });

        Continue.setOnClickListener(v -> {
            String fn = firstName.getText().toString().trim();
            String ln = lastName.getText().toString().trim();
            String birth = birthday.getText().toString().trim();
            String em = email.getText().toString().trim();

            if (!fn.isEmpty() && !ln.isEmpty() && !birth.isEmpty() && !em.isEmpty()) {
                String code = generateCode();

                GmailSender.showVerificationCode(this, code);

                Intent intent = new Intent(SignupEmail.this, CheckSignupEmail.class);
                intent.putExtra("FirstName", fn);
                intent.putExtra("LastName", ln);
                intent.putExtra("BirthDate", birth);
                intent.putExtra("code", code);
                intent.putExtra("phone", phone);
                intent.putExtra("email", em);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(SignupEmail.this, "Please fill out all fields.", Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}