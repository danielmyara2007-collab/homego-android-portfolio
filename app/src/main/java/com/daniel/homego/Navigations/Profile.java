package com.daniel.homego.Navigations;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.HomeProfilAdapter;
import com.daniel.homego.AddHome.AddHome;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.User;
import com.daniel.homego.LegalPolicy;
import com.daniel.homego.Login;
import com.daniel.homego.R;
import com.daniel.homego.ShowProfile;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Profile extends AppCompatActivity {
    private List<Home> homeList;
    private DatabaseReference databaseReferenceHomes;
    private com.daniel.homego.Adapters.HomeProfilAdapter HomeProfilAdapter;
    private RecyclerView recyclerView;
    private TextView name, hosting;
    private ImageView profile_image;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private FirebaseUser currentUser;
    private androidx.cardview.widget.CardView profile, addHome, logOut, delete, legal;
    private ImageButton notif;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        profile_image = findViewById(R.id.profile_image);

        name = findViewById(R.id.profile_name);
        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();
        profile = findViewById(R.id.profile_card);
        notif = findViewById(R.id.notification);
        addHome = findViewById(R.id.addHome);
        logOut = findViewById(R.id.logOut);
        delete = findViewById(R.id.delete);
        legal = findViewById(R.id.legal);
        hosting = findViewById(R.id.hosting);

        if (currentUser != null) {
            String userId = currentUser.getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId);

            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        User user = snapshot.getValue(User.class);
                        if (user != null) {
                            name.setText("Hi "+user.getUserName());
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
            startActivity(new Intent(Profile.this, Login.class));
            finish();
            return;
        }

        homeList = new ArrayList<>();
        HomeProfilAdapter = new HomeProfilAdapter(this, homeList);
        recyclerView.setAdapter(HomeProfilAdapter);

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");

        loadHomes();

        profile.setOnClickListener(v -> {
            startActivity(new Intent(Profile.this, ShowProfile.class));
        });

        addHome.setOnClickListener(v -> {
            startActivity(new Intent(Profile.this, AddHome.class));
        });

        notif.setOnClickListener(v -> {
            boolean n = true;
            Intent intent = new Intent(Profile.this, Messages.class);
            intent.putExtra("n",n);
            startActivity(intent);
        });

        logOut.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, Login.class);
            intent.putExtra("logOut", true);
            startActivity(intent);
            finish();
        });

        legal.setOnClickListener(v -> {
            Intent intent = new Intent(this, LegalPolicy.class);
            startActivity(intent);
        });

        delete.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(Profile.this)
                    .setTitle("Delete Account?")
                    .setMessage("Are you sure you want to delete the account?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        deleteUserAndHomes();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {})
                    .show();
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.profile);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.explore) {
                startActivity(new Intent(Profile.this, Explore.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.wishlist) {
                startActivity(new Intent(Profile.this, Wishlist.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.trips) {
                startActivity(new Intent(Profile.this, Trips.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.messages) {
                startActivity(new Intent(Profile.this, Messages.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void deleteUserAndHomes() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String currentUid = currentUser.getUid();
        DatabaseReference homesRef = FirebaseDatabase.getInstance().getReference("homes");

        homesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home home = homeSnapshot.getValue(Home.class);
                    if (home != null && currentUid.equals(home.getUid())) {
                        String hId = home.gethId();

                        FirebaseDatabase.getInstance().getReference("homes").child(hId).removeValue();
                        FirebaseDatabase.getInstance().getReference("homes photo1").child(hId).removeValue();
                        FirebaseDatabase.getInstance().getReference("homes photo2").child(hId).removeValue();
                        FirebaseDatabase.getInstance().getReference("homes photo3").child(hId).removeValue();
                    }
                }

                FirebaseDatabase.getInstance().getReference("users").child(currentUid)
                        .removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseAuth.getInstance().signOut();
                                currentUser.delete()
                                        .addOnCompleteListener(deleteTask -> {
                                            if (deleteTask.isSuccessful()) {
                                                Toast.makeText(Profile.this, "Account deleted", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Toast.makeText(Profile.this, "Failed to delete account. Please re-login.", Toast.LENGTH_LONG).show();
                                            }
                                        });
                                startActivity(new Intent(Profile.this, Login.class));
                                finish();
                            } else {
                                Toast.makeText(Profile.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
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

    private void loadHomes() {
        databaseReferenceHomes.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                homeList.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home home = homeSnapshot.getValue(Home.class);
                    if (home != null && home.getUid() != null && home.getUid().equals(currentUser.getUid())) {
                        homeList.add(home);
                        Log.d("firebase",home.gethId());
                    }
                }
                HomeProfilAdapter.notifyDataSetChanged();
                if (homeList.isEmpty()){
                    hosting.setVisibility(View.GONE);
                }
                else {
                    hosting.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
        });
    }
}