package com.daniel.homego.AddHome;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.daniel.homego.Navigations.Profile;
import com.daniel.homego.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.location.Geocoder;
import android.widget.Toast;

import java.io.IOException;
import java.util.List;
import java.util.Locale;


public class AddHome extends AppCompatActivity {

    private ImageButton back, minus, plus, plusBed, minusBed, plusBath, minusBath, plusGuest, minusGuest, locationButton;
    private TextView num, bath, bed, guest;
    private Button next;
    private FusedLocationProviderClient fusedLocationClient;
    private EditText locationEditText;
    private WebView mapWebView;

    private static final int LOCATION_PERMISSION_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_home);

        back = findViewById(R.id.backToProfile);
        minus = findViewById(R.id.minus);
        plus = findViewById(R.id.plus);
        plusBed = findViewById(R.id.plusBed);
        minusBed = findViewById(R.id.minusBed);
        bed = findViewById(R.id.numBeds);
        plusBath = findViewById(R.id.plusBathroom);
        minusBath = findViewById(R.id.minusBathroom);
        bath = findViewById(R.id.numBathroom);
        plusGuest = findViewById(R.id.plusGuests);
        minusGuest = findViewById(R.id.minusGuests);
        guest = findViewById(R.id.numGuests);
        num = findViewById(R.id.numRooms);
        locationButton = findViewById(R.id.adress);
        next = findViewById(R.id.next);
        locationEditText = findViewById(R.id.locationEditText);
        mapWebView = findViewById(R.id.mapWebView);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        updateLocation();

        mapWebView.getSettings().setJavaScriptEnabled(true);

        locationEditText.setOnEditorActionListener((v, actionId, event) -> {
            String input = locationEditText.getText().toString().trim();
            if (!input.isEmpty()) {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                try {
                    List<Address> addresses = geocoder.getFromLocationName(input, 1);
                    if (!addresses.isEmpty()) {
                        Address address = addresses.get(0);

                        String country = address.getCountryName();
                        String city = address.getLocality();
                        if (city == null) city = address.getSubAdminArea();
                        String street = address.getThoroughfare();
                        String number = address.getSubThoroughfare();

                        // Combine nicely
                        String fullAddress = "";
                        if (country != null) fullAddress += country;
                        if (city != null) fullAddress += ", " + city;
                        if (street != null) fullAddress += ", " + street;
                        if (number != null) fullAddress += " " + number;

                        locationEditText.setText(fullAddress);

                        double lat = address.getLatitude();
                        double lon = address.getLongitude();
                        showMapFromCoordinates(lat, lon);
                    } else {
                        Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error getting location", Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        });

        locationButton.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        LOCATION_PERMISSION_REQUEST);
            } else {
                updateLocation();
            }
        });

        back.setOnClickListener(v -> {
            startActivity(new Intent(AddHome.this, Profile.class));
        });

        plus.setOnClickListener(v -> {
            if (Integer.parseInt(num.getText().toString()) <= 19) {
                num.setText(String.valueOf(Integer.parseInt(num.getText().toString()) + 1));
            }
        });

        minus.setOnClickListener(v -> {
            if (Integer.parseInt(num.getText().toString()) >= 2) {
                num.setText(String.valueOf(Integer.parseInt(num.getText().toString()) - 1));
            }
        });

        plusBed.setOnClickListener(v -> {
            if (Integer.parseInt(bed.getText().toString()) <= 29) {
                bed.setText(String.valueOf(Integer.parseInt(bed.getText().toString()) + 1));
            }
        });

        minusBed.setOnClickListener(v -> {
            if (Integer.parseInt(bed.getText().toString()) >= 2) {
                bed.setText(String.valueOf(Integer.parseInt(bed.getText().toString()) - 1));
            }
        });

        plusBath.setOnClickListener(v -> {
            if (Integer.parseInt(bath.getText().toString()) <= 29) {
                bath.setText(String.valueOf(Integer.parseInt(bath.getText().toString()) + 1));
            }
        });

        minusBath.setOnClickListener(v -> {
            if (Integer.parseInt(bath.getText().toString()) >= 2) {
                bath.setText(String.valueOf(Integer.parseInt(bath.getText().toString()) - 1));
            }
        });

        plusGuest.setOnClickListener(v -> {
            if (Integer.parseInt(guest.getText().toString()) <= 29) {
                guest.setText(String.valueOf(Integer.parseInt(guest.getText().toString()) + 1));
            }
        });

        minusGuest.setOnClickListener(v -> {
            if (Integer.parseInt(guest.getText().toString()) >= 2) {
                guest.setText(String.valueOf(Integer.parseInt(guest.getText().toString()) - 1));
            }
        });

        next.setOnClickListener(v -> {
            Intent intent = new Intent(AddHome.this,HomeToOffer.class);
            intent.putExtra("bedRooms", num.getText().toString());
            intent.putExtra("bathRooms", bath.getText().toString());
            intent.putExtra("bed", bed.getText().toString());
            intent.putExtra("guests", guest.getText().toString());
            intent.putExtra("adress", locationEditText.getText().toString());
            startActivity(intent);
        });
    }



    @SuppressLint("MissingPermission")
    private void updateLocation() {
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                getAddress(location.getLatitude(), location.getLongitude());
            } else {
                locationEditText.setText("Location not available");
            }
        });
    }

    private void getAddress(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                String address = addresses.get(0).getAddressLine(0);
                locationEditText.setText("📍 " + address);
                locationEditText.setText(address);

                showMapFromCoordinates(latitude, longitude);
            } else {
                locationEditText.setText("Address not found");
            }
        } catch (IOException e) {
            e.printStackTrace();
            locationEditText.setText("Error getting address");
        }
    }

    private void showMapFromCoordinates(double lat, double lon) {
        String osmUrl = "https://www.openstreetmap.org/export/embed.html?bbox=" +
                (lon - 0.01) + "," + (lat - 0.01) + "," +
                (lon + 0.01) + "," + (lat + 0.01) +
                "&layer=mapnik&marker=" + lat + "," + lon;

        mapWebView.getSettings().setJavaScriptEnabled(true);
        mapWebView.loadUrl(osmUrl);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            updateLocation();
        } else {
            locationEditText.setText("Permission denied");
        }
    }

    private void showMapFromLocation(String location, WebView webView) {
        Geocoder geocoder = new Geocoder(this);
        try {
            List<Address> addresses = geocoder.getFromLocationName(location, 1);
            if (addresses != null && !addresses.isEmpty()) {
                double lat = addresses.get(0).getLatitude();
                double lon = addresses.get(0).getLongitude();

                String osmUrl = "https://www.openstreetmap.org/export/embed.html?bbox=" +
                        (lon - 0.01) + "," + (lat - 0.01) + "," +
                        (lon + 0.01) + "," + (lat + 0.01) +
                        "&layer=mapnik&marker=" + lat + "," + lon;

                webView.loadUrl(osmUrl);
            } else {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Geocoding failed", Toast.LENGTH_SHORT).show();
        }
    }
}