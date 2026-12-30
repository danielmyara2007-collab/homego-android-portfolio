package com.daniel.homego.signup;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.LegalPolicy;
import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.Firebase.Reservation;
import com.daniel.homego.R;
import com.daniel.homego.Firebase.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignupPassword extends AppCompatActivity {

    private String firstName, lastName, phone, email, birthDate;
    private Button cya;
    private EditText pass1, pass2;
    private TextView legal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_password);
        initViews();

        FirebaseAuth auth = FirebaseAuth.getInstance();

        cya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String p1 = pass1.getText().toString().trim();
                String p2 = pass2.getText().toString().trim();

                if (p1.equals(p2) && !p1.isEmpty()) {
                    auth.createUserWithEmailAndPassword(email, p1)
                            .addOnCompleteListener(SignupPassword.this, task -> {
                                if (task.isSuccessful()) {
                                    String uId = auth.getCurrentUser().getUid();

                                    Drawable drawable = getResources().getDrawable(R.drawable.logo_ic2);
                                    Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();

                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                                    byte[] data = baos.toByteArray();
                                    List<Integer> photo = convertByteListToIntList(convertByteArrayToList(data));

                                    Map<String, Reservation> emptyReservations = new HashMap<>();
                                    List<String> emptyWishlist = new ArrayList<>();

                                    User user = new User(uId, firstName, lastName, birthDate, email, phone, emptyReservations, emptyWishlist, photo);

                                    FirebaseDatabase.getInstance().getReference("users")
                                            .child(uId).setValue(user)
                                            .addOnSuccessListener(aVoid -> {
                                                Intent intent = new Intent(SignupPassword.this, Explore.class);
                                                startActivity(intent);
                                                finish();
                                                Toast.makeText(SignupPassword.this, "You created your account", Toast.LENGTH_SHORT).show();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(SignupPassword.this, "Error saving user data in Firebase", Toast.LENGTH_SHORT).show();
                                            });
                                } else {
                                    Toast.makeText(SignupPassword.this, "Authentication failed", Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    Toast.makeText(SignupPassword.this, "Passwords are not the same", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initViews() {
        pass1 = findViewById(R.id.password1);
        pass2 = findViewById(R.id.password2);
        cya = findViewById(R.id.cya);

        Intent getData = getIntent();
        phone = getData.getStringExtra("phone");
        email = getData.getStringExtra("email");
        firstName = getData.getStringExtra("FirstName");
        lastName = getData.getStringExtra("LastName");
        birthDate = getData.getStringExtra("BirthDate");

    }

    private List<Byte> convertByteArrayToList(byte[] byteArray) {
        if (byteArray == null) {
            return new ArrayList<>();
        }

        List<Byte> byteList = new ArrayList<>();
        for (byte b : byteArray) {
            byteList.add(b);
        }
        return byteList;
    }
    private List<Integer> convertByteListToIntList(List<Byte> byteList) {
        List<Integer> intList = new ArrayList<>();
        for (Byte b : byteList) {
            intList.add(b.intValue());
        }
        return intList;
    }
}