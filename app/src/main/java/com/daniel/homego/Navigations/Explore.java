package com.daniel.homego.Navigations;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.HomeAdapter;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos2;
import com.daniel.homego.R;
import com.daniel.homego.SearchHome;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Explore extends AppCompatActivity {
    private RecyclerView recyclerView;
    private HomeAdapter homeAdapter;
    private List<Home> homeList;
    private DatabaseReference databaseReferenceHomes;
    private DatabaseReference databaseReferencePhoto1;
    private Location currentUserLocation;
    private FrameLayout loadingOverlay;
    private VideoView progressBar;
    private androidx.cardview.widget.CardView search;

    private int homesLoadedCount = 0;
    private final int initialLoadCount = 3;
    private final int homesToLoadPerScroll = 2;
    private List<Home> allHomesList = new ArrayList<>();
    private boolean isLoadingMore = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        search = findViewById(R.id.searchCard);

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

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (!isLoadingMore && layoutManager != null && layoutManager.findLastVisibleItemPosition() >= homeList.size() - 1) {
                    isLoadingMore = true;
                    loadNextHomes(homesToLoadPerScroll);
                }
            }
        });

        homeList = new ArrayList<>();
        homeAdapter = new HomeAdapter(this, homeList);
        recyclerView.setAdapter(homeAdapter);

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferencePhoto1 = FirebaseDatabase.getInstance().getReference("homes photo1");

        getUserLocation();
        loadHomes();

        search.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchHome.class);
            startActivity(intent);
        });

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterHomes(tab.getText().toString());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.explore);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.profile) {
                startActivity(new Intent(Explore.this, Profile.class));
                return true;
            } else if (item.getItemId() == R.id.wishlist) {
                startActivity(new Intent(Explore.this, Wishlist.class));
                return true;
            } else if (item.getItemId() == R.id.trips) {
                startActivity(new Intent(Explore.this, Trips.class));
                return true;
            } else if (item.getItemId() == R.id.messages) {
                startActivity(new Intent(Explore.this, Messages.class));
                return true;
            }
            return false;
        });
    }

    private void getUserLocation() {
        FusedLocationProviderClient locationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) currentUserLocation = location;
            });
        } else {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }
    }

    private void loadHomes() {
        databaseReferenceHomes.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allHomesList.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home home = homeSnapshot.getValue(Home.class);
                    if (home != null && home.gethId() != null) {
                        allHomesList.add(home);
                    }
                }
                loadNextHomes(initialLoadCount);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void loadNextHomes(int count) {
        int end = Math.min(homesLoadedCount + count, allHomesList.size());

        for (int i = homesLoadedCount; i < end; i++) {
            Home home = allHomesList.get(i);
            fetchPhotos(home.gethId(), home);
        }

        homesLoadedCount = end;
        isLoadingMore = false;
    }

    private void fetchPhotos(String hId, Home home) {
        List<Integer> photos = new ArrayList<>();
        databaseReferencePhoto1.child(hId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                HomePhotos1 p = snapshot.getValue(HomePhotos1.class);
                if (p != null) {
                    if (p.getImage1() != null) photos.addAll(p.getImage1());
                }
                finalizeHomeData(home, photos);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void finalizeHomeData(Home home, List<Integer> photos) {
        home.setPhotos(photos);
        homeList.add(home);
        homeAdapter.notifyItemInserted(homeList.size() - 1);
        progressBar.setVisibility(View.GONE);
        loadingOverlay.setVisibility(View.GONE);
    }

    private void filterHomes(String category) {
        List<Home> filteredList = new ArrayList<>();

        for (Home home : homeList) {
            switch (category) {
                case "Beach":
                    if (Boolean.TRUE.equals(home.getBeachAccess())) filteredList.add(home);
                    break;
                case "Pools":
                    if (Boolean.TRUE.equals(home.getPool())) filteredList.add(home);
                    break;
                case "Amazing Views":
                    if (Boolean.TRUE.equals(home.getView())) filteredList.add(home);
                    break;
                case "Trending":
                    if (home.getWeekendPrice() > 1000) filteredList.add(home);
                    break;
                case "Lux":
                    if (home.getWeekendPrice() > 1000 &&
                            (Boolean.TRUE.equals(home.getPool()) || Boolean.TRUE.equals(home.getPiano()))) {
                        filteredList.add(home);
                    }
                    break;
                case "Nature":
                    if (Boolean.TRUE.equals(home.getBeachAccess()) || Boolean.TRUE.equals(home.getLakeAccess())) {
                        filteredList.add(home);
                    }
                    break;
                case "Nearby":
                    if (currentUserLocation != null) {
                        float[] results = new float[1];
                        Geocoder geocoder = new Geocoder(this);
                        try {
                            List<Address> addresses = geocoder.getFromLocationName(home.getAddress(), 1);
                            if (!addresses.isEmpty()) {
                                double homeLat = addresses.get(0).getLatitude();
                                double homeLng = addresses.get(0).getLongitude();

                                Location.distanceBetween(
                                        currentUserLocation.getLatitude(), currentUserLocation.getLongitude(),
                                        homeLat, homeLng, results
                                );
                                float distance = results[0];
                                if (distance <= 10000) filteredList.add(home);
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    break;
                default:
                    filteredList.add(home);
            }
        }
        updateRecycler(filteredList);
    }

    private void updateRecycler(List<Home> filteredList) {
        LinearLayout noResultsText = findViewById(R.id.noResultsLayout);
        if (filteredList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            noResultsText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noResultsText.setVisibility(View.GONE);
        }
        homeAdapter = new HomeAdapter(this, filteredList);
        recyclerView.setAdapter(homeAdapter);
    }
}