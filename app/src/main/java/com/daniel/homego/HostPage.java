package com.daniel.homego;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.daniel.homego.Adapters.HomeHostAdapter;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.User;
import com.daniel.homego.Navigations.Explore;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HostPage extends AppCompatActivity {
    private androidx.cardview.widget.CardView phone, email, message;
    private TextView profile_name, profileFamilyName, phoneNum, emailNum, profile_name2;
    private ImageView profile_image;
    private ImageButton backToProfile, bphone, bemail, bmessage;
    private androidx.recyclerview.widget.RecyclerView recyclerView;
    private String uId;
    private User hostuser;
    private List<User> listUsers = new ArrayList<>();
    private List<Home> homeList = new ArrayList<>();
    private DatabaseReference databaseReferenceUsers, databaseReferenceHomes;
    private FrameLayout loadingOverlay;
    private VideoView progressBar;
    private HomeHostAdapter homeAdapter;
    private boolean usersLoaded = false;
    private boolean homesLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_host_page);

        uId = getIntent().getStringExtra("uId");
        Log.d("User Id", uId);

        progressBar = findViewById(R.id.loadingSpinner);

        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animation);
        progressBar.setVideoURI(videoUri);

        progressBar.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            progressBar.start();
        });
        loadingOverlay = findViewById(R.id.loadingOverlay);
        phone = findViewById(R.id.phone);
        email = findViewById(R.id.email);
        message = findViewById(R.id.message);
        profile_name = findViewById(R.id.profile_name);
        profileFamilyName = findViewById(R.id.profileFamilyName);
        phoneNum = findViewById(R.id.phoneNum);
        emailNum = findViewById(R.id.emailNum);
        profile_name2 = findViewById(R.id.profile_name2);
        profile_image = findViewById(R.id.profile_image);
        backToProfile = findViewById(R.id.backToProfile);
        recyclerView = findViewById(R.id.recyclerView);
        bphone = findViewById(R.id.bphone);
        bemail = findViewById(R.id.bemail);
        bmessage = findViewById(R.id.bmessage);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        homeList = new ArrayList<>();
        homeAdapter = new HomeHostAdapter(this, homeList);
        recyclerView.setAdapter(homeAdapter);

        databaseReferenceUsers = FirebaseDatabase.getInstance().getReference("users");
        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");

        progressBar.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.VISIBLE);

        loadUsers();
        loadHomes();

        phone.setOnClickListener(v -> {
            if (hostuser != null) {
                String phone = hostuser.getPhone();
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        bphone.setOnClickListener(v -> {
            if (hostuser != null) {
                String phone = hostuser.getPhone();
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        email.setOnClickListener(v -> {
            if (hostuser != null) {
                String emailAddress = hostuser.getEmail();

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("message/rfc822");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailAddress});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Regarding your home on HomeGo");
                intent.putExtra(Intent.EXTRA_TEXT, "Hey, I have a question about your listing.");

                try {
                    startActivity(Intent.createChooser(intent, "Send email using:"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(this, "No email clients installed.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        bemail.setOnClickListener(v -> {
            if (hostuser != null) {
                String emailAddress = hostuser.getEmail();

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("message/rfc822");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailAddress});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Regarding your home on HomeGo");
                intent.putExtra(Intent.EXTRA_TEXT, "Hey, I have a question about your listing.");

                try {
                    startActivity(Intent.createChooser(intent, "Send email using:"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(this, "No email clients installed.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        message.setOnClickListener(v -> {
            if (hostuser != null) {
                Intent intent = new Intent(this, Chat.class);
                intent.putExtra("receiverId", hostuser.getuId());
                startActivity(intent);
            }
        });

        bmessage.setOnClickListener(v -> {
            if (hostuser != null) {
                Intent intent = new Intent(this, Chat.class);
                intent.putExtra("receiverId", hostuser.getuId());
                startActivity(intent);
            }
        });

        backToProfile.setOnClickListener(v -> startActivity(new Intent(this, Explore.class)));
    }

    private void loadUsers() {
        databaseReferenceUsers.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listUsers.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    if (user != null) listUsers.add(user);
                }
                usersLoaded = true;
                checkAndRender();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HostPage.this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadHomes() {
        databaseReferenceHomes.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                homeList.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home home = homeSnapshot.getValue(Home.class);
                    if (home != null && home.getUid().equals(uId)) {
                        homeList.add(home);
                    }
                }
                homesLoaded = true;
                checkAndRender();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HostPage.this, "Failed to load homes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkAndRender() {
        if (usersLoaded && homesLoaded) {
            for (User user : listUsers) {
                if (user.getuId() != null && user.getuId().equals(uId)) {
                    hostuser = user;
                    break;
                }
            }

            if (hostuser == null) {
                Toast.makeText(this, "Host not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            profile_name.setText(hostuser.getUserName());
            profileFamilyName.setText(hostuser.getUserFamilyName());
//            profile_name2.setText(hostuser.getUserName());
//            phoneNum.setText(hostuser.getPhone());
//            emailNum.setText(hostuser.getEmail());

            byte[] byteArray = convertByteListToByteArray(convertIntegerListToByteList(hostuser.getPhoto()));
            Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
            profile_image.setImageBitmap(bitmap);

            homeAdapter.notifyDataSetChanged();
            recyclerView.setVisibility(homeList.isEmpty() ? View.GONE : View.VISIBLE);

            progressBar.setVisibility(View.GONE);
            loadingOverlay.setVisibility(View.GONE);
        }
    }

    private List<Byte> convertIntegerListToByteList(List<Integer> integerList) {
        List<Byte> byteList = new ArrayList<>();
        if (integerList == null) return byteList;
        for (Integer integer : integerList) byteList.add(integer.byteValue());
        return byteList;
    }

    private byte[] convertByteListToByteArray(List<Byte> byteList) {
        byte[] byteArray = new byte[byteList.size()];
        for (int i = 0; i < byteList.size(); i++) byteArray[i] = byteList.get(i);
        return byteArray;
    }
}