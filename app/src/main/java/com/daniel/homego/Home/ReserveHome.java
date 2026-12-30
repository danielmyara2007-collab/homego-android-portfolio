package com.daniel.homego.Home;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReserveHome extends AppCompatActivity {
    private DatabaseReference databaseReferenceHomes, databaseReferenceHomesPhotos1;
    private List<Integer> image1;

    private Home home;
    private double weekdayPrice, weekendPrice;
    private String houseName, location, start, end ;
    private TextView houseTitle, locationHouse, date, price, weekday, weekends, fee;
    private ImageButton back;
    private ImageView image;
    private Button changeDate, details, payment, hide;
    private Calendar startCalendar ,endCalendar;
    private int weekdays, weekend, totalPriceInAgorot;
    private androidx.cardview.widget.CardView tripPrice;
    private double totalShekels;
    private FrameLayout loadingOverlay;
    private VideoView progressBar, PaymentAnimation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserve_home);

        progressBar = findViewById(R.id.loadingSpinner);
        PaymentAnimation = findViewById(R.id.PaymentAnimation);

        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animation);
        progressBar.setVideoURI(videoUri);

        videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animationblue);
        PaymentAnimation.setVideoURI(videoUri);

        progressBar.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            progressBar.start();
        });
        loadingOverlay = findViewById(R.id.loadingOverlay);
        progressBar.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.VISIBLE);

        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();

        back = findViewById(R.id.backToProfile);
        houseTitle = findViewById(R.id.textName);
        locationHouse = findViewById(R.id.textLocation);
        date = findViewById(R.id.textDate);
        price = findViewById(R.id.totalPrice);
        image = findViewById(R.id.imageHome);
        changeDate = findViewById(R.id.changeDate);
        details = findViewById(R.id.details);
        payment = findViewById(R.id.payment);
        hide = findViewById(R.id.hide);
        weekends = findViewById(R.id.weekend);
        weekday = findViewById(R.id.weekday);
        fee = findViewById(R.id.fee);
        tripPrice = findViewById(R.id.tripPrice);
        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferenceHomesPhotos1 = FirebaseDatabase.getInstance().getReference("homes photo1");

        tripPrice.setVisibility(View.GONE);


        loadHomes();


        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();
        endCalendar.add(Calendar.DAY_OF_MONTH, 2);

        String start = startCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                (startCalendar.get(Calendar.MONTH) + 1) + "/" +
                startCalendar.get(Calendar.YEAR);

        String end = endCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                (endCalendar.get(Calendar.MONTH) + 1) + "/" +
                endCalendar.get(Calendar.YEAR);

        date.setText(start + " to " + end);

        back.setOnClickListener(v -> {
            startActivity(new Intent(ReserveHome.this, Explore.class));
        });

        changeDate.setOnClickListener(v -> {
            pickStartDate();
        });

        details.setOnClickListener(v -> {
            weekday.setText(String.valueOf(weekdays)+" * " +String.valueOf(weekdayPrice));
            weekends.setText(String.valueOf(weekend)+" * "+String.valueOf(weekendPrice));
            fee.setText(String.format("%.2f", totalShekels * 0.1));
            tripPrice.setVisibility(View.VISIBLE);
        });

        hide.setOnClickListener(v -> {
            tripPrice.setVisibility(View.GONE);
        });

        payment.setOnClickListener(v -> {
            if (com.daniel.homego.BuildConfig.HOMEGO_CHECKOUT_URL.isEmpty()) {
                Toast.makeText(this, "Checkout is disabled in the portfolio build.", Toast.LENGTH_LONG).show();
                return;
            }
            runOnUiThread(() -> {
                PaymentAnimation.setVisibility(View.VISIBLE);
                PaymentAnimation.setOnPreparedListener(mp -> {
                    mp.setLooping(true);
                    PaymentAnimation.start();
                });
            });

            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    URL url = new URL(com.daniel.homego.BuildConfig.HOMEGO_CHECKOUT_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setDoOutput(true);

                    JSONObject body = new JSONObject();
                    body.put("amount", totalPriceInAgorot);
                    body.put("currency", "ils");
                    body.put("houseName", houseName);
                    OutputStream os = conn.getOutputStream();
                    os.write(body.toString().getBytes("UTF-8"));
                    os.close();

                    int responseCode = conn.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder response = new StringBuilder();
                        String inputLine;

                        while ((inputLine = in.readLine()) != null) {
                            response.append(inputLine);
                        }
                        in.close();

                        Log.d("PaymentDebug", "Raw response: " + response.toString());

                        JSONObject jsonResponse = new JSONObject(response.toString());
                        String checkoutUrl = jsonResponse.getString("checkoutUrl");

                        runOnUiThread(() -> {
                            new android.os.Handler().postDelayed(() -> {
                                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl));
                                getSharedPreferences("PaymentData", MODE_PRIVATE)
                                        .edit()
                                        .putString("final_price", String.format("₪%.0f", totalShekels * 1.1))
                                        .putString("house_name", houseName)
                                        .putString("startCalendar", startCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                                                (startCalendar.get(Calendar.MONTH) + 1) + "/" +
                                                startCalendar.get(Calendar.YEAR))
                                        .putString("endCalendar", endCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                                                (endCalendar.get(Calendar.MONTH) + 1) + "/" +
                                                endCalendar.get(Calendar.YEAR))
                                        .putString("hId", getIntent().getStringExtra("hId"))
                                        .putString("text", "Payment Successful! 🎉")
                                        .apply();
                                startActivity(browserIntent);

                                PaymentAnimation.setVisibility(View.GONE);
                                payment.setText("Done");
                                finish();

                                Log.d("Intent",
                                        startCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                                                (startCalendar.get(Calendar.MONTH) + 1) + "/" +
                                                startCalendar.get(Calendar.YEAR) + " to " +
                                                endCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                                                (endCalendar.get(Calendar.MONTH) + 1) + "/" +
                                                endCalendar.get(Calendar.YEAR));
                            }, 2000);
                        });
                    } else {
                        runOnUiThread(() -> Log.e("Payment", "Failed to create payment " + responseCode));
                    }

                } catch (Exception e) {
                    Log.e("Payment", "Error: " + e.getMessage(), e);
                    runOnUiThread(() -> Toast.makeText(ReserveHome.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            });
        });
    }

    private void loadHomes() {
        String hId = getIntent().getStringExtra("hId");
        if (hId == null) {
            Log.e("FireBase","Missing Home ID");
            return;
        }

        databaseReferenceHomes.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home fetchedHome = homeSnapshot.getValue(Home.class);
                    if (fetchedHome != null && hId.equals(fetchedHome.gethId())) {
                        home = fetchedHome;
                        return;
                    }
                }

                Toast.makeText(ReserveHome.this, "Home not found", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
                Toast.makeText(ReserveHome.this, "Failed to load home", Toast.LENGTH_SHORT).show();
            }
        });

        databaseReferenceHomesPhotos1.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    HomePhotos1 fetchedHome = homeSnapshot.getValue(HomePhotos1.class);
                    if (fetchedHome != null && hId.equals(fetchedHome.gethId())) {
                        image1 = fetchedHome.getImage1();
                        progressBar.setVisibility(View.GONE);
                        loadingOverlay.setVisibility(View.GONE);
                        homeThings();
                        return;
                    }
                }

                Toast.makeText(ReserveHome.this, "Home not found", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
                Toast.makeText(ReserveHome.this, "Failed to load home", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void homeThings() {
        weekdayPrice = home.getWeekdayPrice();
        weekendPrice = home.getWeekendPrice();
        houseName = home.getTitle();
        location = home.getAddress();
        payment.setText("Pay");
        houseTitle.setText(houseName);
        locationHouse.setText(location);

        byte[] byteArray = convertByteListToByteArray(convertIntegerListToByteList(image1));
        Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        image.setImageBitmap(bitmap);
        calculateWeekdaysAndWeekends(startCalendar, endCalendar);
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

    private void pickStartDate() {
        Calendar today = Calendar.getInstance();
        DatePickerDialog startPicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    startCalendar.set(year, month, dayOfMonth);
                    pickEndDate();
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );
        startPicker.getDatePicker().setMinDate(today.getTimeInMillis());
        startPicker.show();
    }
    private void pickEndDate() {
        DatePickerDialog endPicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    endCalendar.set(year, month, dayOfMonth);

                    if (endCalendar.before(startCalendar)) {
                        Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String start = startCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                            (startCalendar.get(Calendar.MONTH) + 1) + "/" +
                            startCalendar.get(Calendar.YEAR);

                    String end = endCalendar.get(Calendar.DAY_OF_MONTH) + "/" +
                            (endCalendar.get(Calendar.MONTH) + 1) + "/" +
                            endCalendar.get(Calendar.YEAR);

                    date.setText(start + " to " + end);

                    calculateWeekdaysAndWeekends(startCalendar, endCalendar);
                },
                startCalendar.get(Calendar.YEAR),
                startCalendar.get(Calendar.MONTH),
                startCalendar.get(Calendar.DAY_OF_MONTH)
        );

        endPicker.getDatePicker().setMinDate(startCalendar.getTimeInMillis());
        endPicker.show();
    }

    private void calculateWeekdaysAndWeekends(Calendar startDate, Calendar endDate) {
        weekdays = 0;
        weekend = 0;

        Calendar current = (Calendar) startDate.clone();

        while (!current.after(endDate)) {
            int dayOfWeek = current.get(Calendar.DAY_OF_WEEK);

            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                weekend++;
            } else {
                weekdays++;
            }

            current.add(Calendar.DAY_OF_MONTH, 1);
        }

        totalShekels = (weekdays * weekdayPrice) + (weekend * weekendPrice);
        totalPriceInAgorot = (int) (totalShekels * 110);

        price.setText(String.format("₪%.0f", totalShekels * 1.1));
        weekday.setText(String.valueOf(weekdays)+" * " +String.valueOf(weekdayPrice));
        weekends.setText(String.valueOf(weekend)+" * "+String.valueOf(weekendPrice));
        fee.setText(String.format("%.2f", totalShekels * 0.1));

        Log.d("DateCount", "Weekdays: " + weekdays + ", Weekends: " + weekend);
    }

}