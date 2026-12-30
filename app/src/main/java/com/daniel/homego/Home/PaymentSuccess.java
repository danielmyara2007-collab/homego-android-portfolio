package com.daniel.homego.Home;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.daniel.homego.EditHouse;
import com.daniel.homego.GmailSender;
import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Navigations.Profile;
import com.daniel.homego.Navigations.Trips;
import com.daniel.homego.R;
import com.daniel.homego.Firebase.Reservation;
import com.daniel.homego.Services.ReminderBroadcast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import android.Manifest;
import android.widget.VideoView;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PaymentSuccess extends AppCompatActivity {

    private String finalPrice, houseName, hId, location, startCalendar, endCalendar, text;
    private DatabaseReference databaseReferenceHomes, databaseReferenceHomesPhotos1;
    private Home home;
    private List<Integer> image1;
    private ImageView image;
    private TextView houseTitle, locationHouse, date, message, price;
    private Button backHome, delete;
    private WebView mapWebView;
    private boolean homeLoaded = false;
    private boolean photosLoaded = false;
    private FrameLayout loadingOverlay;
    private VideoView progressBar;
    private boolean fromPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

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

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferenceHomesPhotos1 = FirebaseDatabase.getInstance().getReference("homes photo1");

        initViews();
        loadHomes();

        backHome.setOnClickListener(v -> {
            startActivity(new Intent(PaymentSuccess.this, Explore.class));
            finish();
        });

        delete.setOnClickListener(v -> {
            new AlertDialog.Builder(PaymentSuccess.this)
                    .setTitle("Cancel Booking")
                    .setMessage("Are you sure you want to cancel this booking?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseAuth auth = FirebaseAuth.getInstance();
                        FirebaseUser currentUser = auth.getCurrentUser();

                        if (currentUser != null) {
                            String userId = currentUser.getUid();

                            DatabaseReference reservationRef = FirebaseDatabase.getInstance()
                                    .getReference("users")
                                    .child(userId)
                                    .child("reservations")
                                    .child(hId);

                            reservationRef.removeValue().addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(PaymentSuccess.this, "Booking canceled", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(PaymentSuccess.this, Trips.class));
                                    finish();
                                } else {
                                    Toast.makeText(PaymentSuccess.this, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "default",
                    "Default Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }
    }

    private void initViews() {
        message = findViewById(R.id.successMessage);
        image = findViewById(R.id.imageHome);
        houseTitle = findViewById(R.id.textName);
        locationHouse = findViewById(R.id.textLocation);
        date = findViewById(R.id.textDate);
        backHome = findViewById(R.id.backHome);
        price = findViewById(R.id.totalPrice);
        mapWebView = findViewById(R.id.mapWebView);
        delete = findViewById(R.id.delete);
    }

    private void loadHomes() {
        Intent intent = getIntent();

        // Try to get from Intent first
        finalPrice = intent.getStringExtra("final_price");
        houseName = intent.getStringExtra("house_name");
        text = intent.getStringExtra("text");
        hId = intent.getStringExtra("hId");
        if (intent.hasExtra("startCalendar") && intent.hasExtra("endCalendar")) {
            startCalendar = intent.getStringExtra("startCalendar");
            endCalendar = intent.getStringExtra("endCalendar");
        } else {
            Log.d("PaymentSuccess", "Loading data from SharedPreferences fallback");
            SharedPreferences prefs = getSharedPreferences("PaymentData", MODE_PRIVATE);
            finalPrice = prefs.getString("final_price", "₪0");
            houseName = prefs.getString("house_name", "Unknown House");
            startCalendar = prefs.getString("startCalendar", "Unknown Start");
            endCalendar = prefs.getString("endCalendar", "Unknown End");
            text = prefs.getString("text", "something went wrong");
            hId = prefs.getString("hId", "Unknown hId");
            fromPayment = true;
        }


        if (hId == null) {
            Log.e("Firebase", "Missing Home ID");
            return;
        }

        databaseReferenceHomes.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home fetchedHome = homeSnapshot.getValue(Home.class);
                    if (fetchedHome != null && hId.equals(fetchedHome.gethId())) {
                        home = fetchedHome;
                        homeLoaded = true;
                        tryInitHome();
                        return;
                    }
                }
                Toast.makeText(PaymentSuccess.this, "Home not found", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PaymentSuccess.this, "Failed to load home", Toast.LENGTH_SHORT).show();
            }
        });

        databaseReferenceHomesPhotos1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    HomePhotos1 fetchedPhotos = homeSnapshot.getValue(HomePhotos1.class);
                    if (fetchedPhotos != null && hId.equals(fetchedPhotos.gethId())) {
                        image1 = fetchedPhotos.getImage1();
                        photosLoaded = true;
                        tryInitHome();
                        return;
                    }
                }
                Toast.makeText(PaymentSuccess.this, "Photos not found", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PaymentSuccess.this, "Failed to load photos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tryInitHome() {
        if (homeLoaded && photosLoaded) {
            progressBar.setVisibility(View.GONE);
            loadingOverlay.setVisibility(View.GONE);
            homeThings();
        }
    }

    private void homeThings() {
        houseName = home.getTitle();
        location = home.getAddress();

        houseTitle.setText(houseName);
        locationHouse.setText(location);
        message.setText(text);
        date.setText(startCalendar+" to "+endCalendar);
        price.setText(finalPrice);

        byte[] byteArray = convertByteListToByteArray(convertIntegerListToByteList(image1));
        Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        image.setImageBitmap(bitmap);

        showMap();
        saveReservation();

        if (fromPayment){
            showLocalNotification(
                    "Booking Confirmed!",
                    "You just booked \"" + houseName + "\" from " + startCalendar + " to " + endCalendar + "."
            );
        }
    }

    private void showMap() {
        Geocoder geocoder = new Geocoder(this);
        try {
            List<Address> addresses = geocoder.getFromLocationName(location, 1);
            if (addresses != null && !addresses.isEmpty()) {
                double latitude = addresses.get(0).getLatitude();
                double longitude = addresses.get(0).getLongitude();

                String osmUrl = "https://www.openstreetmap.org/export/embed.html?bbox=" +
                        (longitude - 0.01) + "," + (latitude - 0.01) + "," +
                        (longitude + 0.01) + "," + (latitude + 0.01) +
                        "&layer=mapnik&marker=" + latitude + "," + longitude;

                mapWebView.getSettings().setJavaScriptEnabled(true);
                mapWebView.loadUrl(osmUrl);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveReservation() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("reservations");

            Reservation newReservation = new Reservation(hId, startCalendar, endCalendar);

            sendReceiptEmail(currentUser.getEmail(), currentUser.getClass().getName(), home.getTitle(), startCalendar, endCalendar, finalPrice);

            scheduleReminder(convertStringToCalendar(startCalendar), houseName);

            userRef.child(hId).setValue(newReservation)
                    .addOnSuccessListener(aVoid -> Log.d("Reservation", "Reservation saved successfully!"))
                    .addOnFailureListener(e -> Log.e("Reservation", "Failed to save reservation", e));
        } else {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
        }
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

    private void notifyOwnerViaServer(String ownerToken, String homeTitle) {
        String url = com.daniel.homego.BuildConfig.HOMEGO_NOTIFICATION_URL;
        if (url.isEmpty()) return;

        JSONObject payload = new JSONObject();
        try {
            payload.put("token", ownerToken);
            payload.put("title", "New Booking!");
            payload.put("body", "Your home \"" + homeTitle + "\" was just booked!");
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                payload,
                response -> Log.d("ServerNotif", "✅ Notification request sent to server!"),
                error -> Log.e("ServerNotif", "❌ Failed to contact server", error)
        );

        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        queue.add(request);
    }

    private void showLocalNotification(String title, String body) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "default")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        manager.notify(1001, builder.build());
    }

    private void sendReceiptEmail(String email, String name, String houseName, String startDate, String endDate, String price) {
        String subject = "Your HomeGo Booking Receipt";

        String message = "Dear " +name +"\n\n"+
                "Thank you for booking your stay with HomeGo.\n\n" +
                "Here are your reservation details:\n" +
                "• Property: " + houseName + "\n" +
                "• Dates: " + startDate + " to " + endDate + "\n" +
                String.format("• Total Amount: " + price) +
                "We look forward to hosting you and hope you have a wonderful stay.\n\n" +
                "Warm regards,\n" +
                "The HomeGo Team";

        new Thread(() -> {
            try {
                runOnUiThread(() -> GmailSender.showReceiptNotice(this));
            } catch (Exception e) {
                Log.e("Email", "Failed to send receipt", e);
            }
        }).start();
    }

    public void scheduleReminder(Calendar startDate, String houseName) {
        Calendar reminderTime = (Calendar) startDate.clone();
        reminderTime.add(Calendar.DAY_OF_MONTH, -1);

        Intent intent = new Intent(this, ReminderBroadcast.class);
        intent.putExtra("houseName", houseName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTime.getTimeInMillis(), pendingIntent);
    }


    private Calendar convertStringToCalendar(String dateString) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        try {
            Date date = format.parse(dateString);
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return calendar;
    }
}
