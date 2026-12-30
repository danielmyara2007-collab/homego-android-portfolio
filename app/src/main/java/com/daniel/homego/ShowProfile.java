package com.daniel.homego;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.daniel.homego.Firebase.User;
import com.daniel.homego.Navigations.Profile;
import com.daniel.homego.signup.SignupEmail;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ShowProfile extends AppCompatActivity {

    private TextView name, familyName ,familName2 ,name2 ,email ,phone ,birthDate;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private ImageView profile_image;
    private Button button, changePfp;
    private User user;
    private static final int PICK_IMAGE_REQUEST = 1;
    private byte[] byteArray;
    private EditText profile_nameEdit, profileFamilyNameEdit, emailEdit, phoneEdit, birthdayEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_show_profile);

        name = findViewById(R.id.profile_name);
        familyName = findViewById(R.id.profileFamilyName);
        familName2 = findViewById(R.id.profile_family_name1);
        name2 = findViewById(R.id.profile_name1);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        birthDate = findViewById(R.id.birthday);
        profile_nameEdit = findViewById(R.id.profile_nameEdit);
        profileFamilyNameEdit = findViewById(R.id.profileFamilyNameEdit);
        emailEdit = findViewById(R.id.emailEdit);
        phoneEdit = findViewById(R.id.phoneEdit);
        birthdayEdit = findViewById(R.id.birthdayEdit);
        button = findViewById(R.id.edit_profile);
        profile_image = findViewById(R.id.profile_image);
        changePfp = findViewById(R.id.changePfp);

        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId);

            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        user = snapshot.getValue(User.class);
                        if (user != null) {
                            name.setText(user.getUserName());
                            familyName.setText(user.getUserFamilyName());
                            name2.setText("Name:    "+user.getUserName());
                            familName2.setText("Family Name:    "+user.getUserFamilyName());
                            phone.setText("Phone:   "+user.getPhone());
                            email.setText("Email:   "+user.getEmail());
                            birthDate.setText("Birth Date:  "+user.getBirthDate());
                            profile_image.setImageBitmap(convertByteArrayToBitmap(convertByteListToByteArray(convertIntegerListToByteList(user.getPhoto()))));

                        }
                    } else {
                        Log.e("Firebase", "User data not found.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("Firebase", "Database error: " + error.getMessage());
                }
            });
        }
        else {
            Log.e("Auth", "No authenticated user found.");
            startActivity(new Intent(ShowProfile.this, Login.class));
            finish();
            return;
        }

        birthdayEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        ShowProfile.this, (view, year1, month1, dayOfMonth) -> {
                    String birthDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    birthdayEdit.setText(birthDate);
                }, year, month, day);
                datePickerDialog.show();
            }
        });

        button.setOnClickListener(v -> {
            if (button.getText().equals("Edit")) {

                name.setVisibility(View.GONE);
                familyName.setVisibility(View.GONE);
                phone.setText("Phone:");
                email.setText("Email:");
                birthDate.setText("Birth Date:");
                button.setText("Save");

                profile_nameEdit.setVisibility(View.VISIBLE);
                profileFamilyNameEdit.setVisibility(View.VISIBLE);
                emailEdit.setVisibility(View.VISIBLE);
                phoneEdit.setVisibility(View.VISIBLE);
                birthdayEdit.setVisibility(View.VISIBLE);
                changePfp.setVisibility(View.VISIBLE);

                profile_nameEdit.setText(user.getUserName());
                profileFamilyNameEdit.setText(user.getUserFamilyName());
                emailEdit.setText(user.getEmail());
                phoneEdit.setText(user.getPhone());
                birthdayEdit.setText(user.getBirthDate());
            }
            else {
                new androidx.appcompat.app.AlertDialog.Builder(ShowProfile.this)
                        .setTitle("Profile Changes?")
                        .setMessage("Are you sure you want to save the changes?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            name.setVisibility(View.VISIBLE);
                            familyName.setVisibility(View.VISIBLE);
                            phone.setText("Phone:   "+ phoneEdit.getText());
                            email.setText("Email:   "+emailEdit.getText());
                            birthDate.setText("Birth Date:  "+birthdayEdit.getText());

                            name.setText(profile_nameEdit.getText());
                            familyName.setText(profileFamilyNameEdit.getText());
                            name2.setText("Name:    "+profile_nameEdit.getText());
                            familName2.setText("Family Name:    "+profileFamilyNameEdit.getText());

                            byteArray = compressBitmapToByteArray(((BitmapDrawable) profile_image.getDrawable()).getBitmap(), 1);

                            button.setText("Edit");

                            profile_nameEdit.setVisibility(View.GONE);
                            profileFamilyNameEdit.setVisibility(View.GONE);
                            emailEdit.setVisibility(View.GONE);
                            phoneEdit.setVisibility(View.GONE);
                            birthdayEdit.setVisibility(View.GONE);
                            changePfp.setVisibility(View.GONE);


                            user.setUserName(profile_nameEdit.getText().toString());
                            user.setUserFamilyName(profileFamilyNameEdit.getText().toString());
                            user.setEmail(emailEdit.getText().toString());
                            user.setPhone(phoneEdit.getText().toString());
                            user.setBirthDate(birthdayEdit.getText().toString());
                            user.setPhoto(convertByteListToIntList(convertByteArrayToList(byteArray)));

                            databaseReference.setValue(user)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(ShowProfile.this, "Changes saved", Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(ShowProfile.this, "Failed to save changes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {})
                        .show();
            }
        });

        changePfp.setOnClickListener(v -> openGallery());


        ImageButton back = findViewById(R.id.backToProfile);
        back.setOnClickListener(v -> {
            startActivity(new Intent(ShowProfile.this, Profile.class));
        });
    }
    public static List<Byte> convertIntegerListToByteList(List<Integer> integerList) {
        List<Byte> byteList = new ArrayList<>();

        for (Integer value : integerList) {
            byteList.add(value.byteValue());
        }

        return byteList;
    }

    public static byte[] convertByteListToByteArray(List<Byte> byteList) {
        byte[] byteArray = new byte[byteList.size()];

        for (int i = 0; i < byteList.size(); i++) {
            byteArray[i] = byteList.get(i);
        }

        return byteArray;
    }
    public Bitmap convertByteArrayToBitmap(byte[] byteArray) {
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                profile_image.setImageURI(selectedImageUri);
            }
        }
    }
    private byte[] compressBitmapToByteArray(Bitmap bitmap, int targetSizeKB) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        compressBitmapToSize(bitmap, targetSizeKB, stream);
        return stream.toByteArray();
    }
    private void compressBitmapToSize(Bitmap bitmap, int targetSizeKB, OutputStream stream) {
        int quality = 100;
        ByteArrayOutputStream tempStream;

        do {
            tempStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, tempStream);

            if (tempStream.toByteArray().length / 1024 > targetSizeKB) {
                quality -= 5;
            }
        } while (tempStream.toByteArray().length / 1024 > targetSizeKB && quality > 10);

        try {
            stream.write(tempStream.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        }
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