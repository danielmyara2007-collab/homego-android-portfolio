package com.daniel.homego.Navigations;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.HomeReserveAdapter;
import com.daniel.homego.Firebase.Reservation;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Login;
import com.daniel.homego.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Trips extends AppCompatActivity {

    private Button button;
    private RecyclerView recyclerView;
    private HomeReserveAdapter homeAdapter;
    private List<Home> homeList;
    private Map<String, Reservation> reservationMap = new HashMap<>();
    private LinearLayout notBook;
    private DatabaseReference databaseReferenceHomes, databaseReferenceUsers;
    private FrameLayout loadingOverlay;
    private VideoView progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trips);

        progressBar = findViewById(R.id.loadingSpinner);

        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animation);
        progressBar.setVideoURI(videoUri);

        progressBar.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            progressBar.start();
        });
        loadingOverlay = findViewById(R.id.loadingOverlay);
        progressBar.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.VISIBLE);

        button = findViewById(R.id.exploreTrips);
        recyclerView = findViewById(R.id.recyclerView);
        notBook = findViewById(R.id.notBook);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        homeList = new ArrayList<>();
        homeAdapter = new HomeReserveAdapter(this, homeList, reservationMap);
        recyclerView.setAdapter(homeAdapter);

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferenceUsers = FirebaseDatabase.getInstance().getReference("users");

        loadUserReservations();

        button.setOnClickListener(v -> startActivity(new Intent(Trips.this, Explore.class)));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.trips);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.explore) {
                startActivity(new Intent(Trips.this, Explore.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.profile) {
                startActivity(new Intent(Trips.this, Profile.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.wishlist) {
                startActivity(new Intent(Trips.this, Wishlist.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.messages) {
                startActivity(new Intent(Trips.this, Messages.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadUserReservations() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Log.e("Trips", "No user logged in!");
            startActivity(new Intent(this, Login.class));
            return;
        }

        String userId = currentUser.getUid();

        databaseReferenceUsers.child(userId).child("reservations")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        reservationMap.clear();

                        for (DataSnapshot reservationSnapshot : snapshot.getChildren()) {
                            Reservation reservation = reservationSnapshot.getValue(Reservation.class);
                            if (reservation != null && reservation.gethId() != null) {
                                reservationMap.put(reservation.gethId(), reservation);
                            }
                        }

                        loadHomes();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Trips", "Error loading reservations: " + error.getMessage());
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
                    if (home != null && reservationMap.containsKey(home.gethId())) {
                        homeList.add(home);
                    }
                }
                if (homeList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    notBook.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    notBook.setVisibility(View.GONE);
                }

                homeAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
                loadingOverlay.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Trips", "Error loading homes: " + error.getMessage());
            }
        });
    }
}