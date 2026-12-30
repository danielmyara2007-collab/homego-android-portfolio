package com.daniel.homego;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.HomeAdapter;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Navigations.Explore;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SearchHome extends AppCompatActivity {
    private EditText searchInput;
    private ImageButton back;
    private RecyclerView recyclerView;
    private HomeAdapter adapter;
    private List<Home> homeList = new ArrayList<>();
    private DatabaseReference homesRef;
    private Location currentUserLocation;
    private String currentCategory = "";

    private List<Home> allFilteredHomes = new ArrayList<>();
    private List<Home> visibleHomes = new ArrayList<>();
    private int homesLoadedCount = 0;
    private final int initialLoadCount = 3;
    private final int homesToLoadPerScroll = 2;
    private boolean isLoadingMore = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        searchInput = findViewById(R.id.searchInput);
        recyclerView = findViewById(R.id.searchResultsRecyclerView);
        back = findViewById(R.id.backToProfile);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HomeAdapter(this, homeList);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (!isLoadingMore && layoutManager != null && layoutManager.findLastVisibleItemPosition() >= visibleHomes.size() - 1) {
                    if (homesLoadedCount < allFilteredHomes.size()) {
                        isLoadingMore = true;
                        loadNextHomes(homesToLoadPerScroll);
                    }
                }
            }
        });

        homesRef = FirebaseDatabase.getInstance().getReference("homes");
        getUserLocation();

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentCategory = tab.getText().toString();
                filterAndSearch(searchInput.getText().toString().toLowerCase(), currentCategory);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndSearch(s.toString().toLowerCase(), currentCategory);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        back.setOnClickListener(v -> startActivity(new Intent(this, Explore.class)));
    }

    private void filterAndSearch(String query, String category) {
        homesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Home> filteredList = new ArrayList<>();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Home home = snap.getValue(Home.class);
                    if (home == null) continue;

                    String title = home.getTitle() != null ? home.getTitle().toLowerCase() : "";
                    String address = home.getAddress() != null ? home.getAddress().toLowerCase() : "";
                    if (!(title.contains(query) || address.contains(query))) continue;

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
                                Geocoder geocoder = new Geocoder(SearchHome.this);
                                try {
                                    List<Address> addresses = geocoder.getFromLocationName(home.getAddress(), 1);
                                    if (!addresses.isEmpty()) {
                                        double homeLat = addresses.get(0).getLatitude();
                                        double homeLng = addresses.get(0).getLongitude();
                                        float[] results = new float[1];
                                        Location.distanceBetween(
                                                currentUserLocation.getLatitude(), currentUserLocation.getLongitude(),
                                                homeLat, homeLng, results);
                                        if (results[0] <= 10000) filteredList.add(home);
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

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(SearchHome.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateRecycler(List<Home> filteredList) {
        LinearLayout noResultsText = findViewById(R.id.noResultsLayout);
        allFilteredHomes.clear();
        allFilteredHomes.addAll(filteredList);
        visibleHomes.clear();
        homesLoadedCount = 0;

        if (filteredList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            noResultsText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noResultsText.setVisibility(View.GONE);
            loadNextHomes(initialLoadCount);
        }
    }
    private void loadNextHomes(int count) {
        int end = Math.min(homesLoadedCount + count, allFilteredHomes.size());

        for (int i = homesLoadedCount; i < end; i++) {
            visibleHomes.add(allFilteredHomes.get(i));
        }

        if (homesLoadedCount == 0) {
            adapter = new HomeAdapter(this, visibleHomes);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyItemRangeInserted(homesLoadedCount, end - homesLoadedCount);
        }

        homesLoadedCount = end;
        isLoadingMore = false;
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
}