package com.daniel.homego.AddHome;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos2;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.Login;
import com.daniel.homego.R;
import com.daniel.homego.Firebase.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class HomeReview extends AppCompatActivity {
    private String bedRooms, bathRooms, bed, guests, adress, title, describtion1, userId, hId;
    private double weekdayPrice, weekendPrice;
    private byte[] image1, image2, image3, image4;
    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;
    private int numPhotos;
    private ImageButton back;
    private ImageView imageView, imageView2, imageView3, imageView4, profile_image;
    private TextView houseName, firstName, rooms, describtionText, location, price;
    private Button next;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private FirebaseUser currentUser;
    private ViewGroup.LayoutParams params;
    private ChipGroup amenitiesChipGroup;
    static int n = 0;
    private boolean work = true;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_review);

        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();

        back = findViewById(R.id.backToProfile);
        houseName = findViewById(R.id.houseName);
        firstName = findViewById(R.id.firstName);
        rooms = findViewById(R.id.rooms);
        describtionText = findViewById(R.id.describtion);
        location = findViewById(R.id.location);
        imageView = findViewById(R.id.imageView1);
        imageView2 = findViewById(R.id.imageView2);
        imageView3 = findViewById(R.id.imageView3);
        imageView4 = findViewById(R.id.imageView4);
        price = findViewById(R.id.price);
        amenitiesChipGroup = findViewById(R.id.amenitiesChipGroup);
        next = findViewById(R.id.next);
        profile_image = findViewById(R.id.profile_image);

        initViews();

        displaySelectedAmenities();

        if (currentUser != null) {
            userId = currentUser.getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId);

            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        User user = snapshot.getValue(User.class);
                        if (user != null) {
                            firstName.setText("hosted by "+user.getUserName());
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
            startActivity(new Intent(HomeReview.this, Login.class));
            finish();
            return;
        }

        if (image1 != null && image1.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image1, 0, image1.length);
            imageView.setImageBitmap(bitmap);
        } else {
            Log.e("HomeReview", "image1 is empty or null");
        }

        if (image2 != null && image2.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image2, 0, image2.length);
            imageView2.setImageBitmap(bitmap);
        } else {
            Log.e("HomeReview", "image2 is empty or null");
        }

        if (image3 != null && image3.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image3, 0, image3.length);
            imageView3.setImageBitmap(bitmap);
        } else {
            Log.e("HomeReview", "image3 is empty or null");
        }

        if (image4 != null && image4.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image4, 0, image4.length);
            imageView4.setImageBitmap(bitmap);
        } else {
            Log.e("HomeReview", "image4 is empty or null");
        }


        if (numPhotos==3){
            params = imageView4.getLayoutParams();
            params.width = 0;
            imageView4.setLayoutParams(params);
        }

        houseName.setText(title);
        price.setText(weekdayPrice+" / "+weekendPrice);
        rooms.setText(guests+" guests / "+bedRooms+" bedRooms / "+bed+" beds / "+bathRooms+" bathRooms");
        describtionText.setText(describtion1);
        location.setText(adress);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(HomeReview.this, HomePrice.class);
            startActivity(intent);
        });


        next.setOnClickListener(v -> {
            if (userId != null){
                hId = generateCode() + generateLetterCode();
                AtomicBoolean work = new AtomicBoolean(true);
                Home home = new Home(userId, hId, bedRooms, bathRooms, bed, guests, adress, title, describtion1, weekdayPrice, weekendPrice,
                        wifi, tv, kitchen, washer, freeParking, airConditioning, coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view,
                        poolTable, piano, exerciseEqp, outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm,
                        contact, firstAid, numPhotos);
                HomePhotos1 photos1 = new HomePhotos1(userId, hId,
                        convertByteListToIntList(convertByteArrayToList(image1)), convertByteListToIntList(convertByteArrayToList(image2)));
                HomePhotos2 photos2 = new HomePhotos2(userId, hId,
                        convertByteListToIntList(convertByteArrayToList(image3)), convertByteListToIntList(convertByteArrayToList(image4)));
                FirebaseDatabase.getInstance().getReference("homes")
                        .child(hId).setValue(home)
                        .addOnFailureListener(e -> {
                            work.set(false);
                            Toast.makeText(HomeReview.this, "Error saving user data in Realtime Database", Toast.LENGTH_SHORT).show();
                        });
                FirebaseDatabase.getInstance().getReference("homes photo1")
                        .child(hId).setValue(photos1)
                        .addOnFailureListener(e -> {
                            work.set(false);
                            Toast.makeText(HomeReview.this, "Error saving user data in Realtime Database", Toast.LENGTH_SHORT).show();
                        });
                FirebaseDatabase.getInstance().getReference("homes photo2")
                        .child(hId).setValue(photos2)
                        .addOnFailureListener(e -> {
                            work.set(false);
                            Toast.makeText(HomeReview.this, "Error saving user data in Realtime Database", Toast.LENGTH_SHORT).show();
                        });
                if (work.get()) {
                    Intent intent = new Intent(HomeReview.this, Explore.class);
                    Toast.makeText(HomeReview.this, "You published your home", Toast.LENGTH_SHORT).show();
                    startActivity(intent);
                    finish();
                }
            } else {
                Toast.makeText(HomeReview.this, "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
    public static double bytesToMB(long sizeInBytes) {
        return sizeInBytes / (1024.0 * 1024.0);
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

    private void displaySelectedAmenities() {
        addAmenityChip("Wi-Fi", wifi);
        addAmenityChip("TV", tv);
        addAmenityChip("Kitchen", kitchen);
        addAmenityChip("Washer", washer);
        addAmenityChip("Free Parking", freeParking);
        addAmenityChip("Air Conditioning", airConditioning);
        addAmenityChip("Coffee Maker", coffeMaker);
        addAmenityChip("Dryer", dryer);
        addAmenityChip("Pool", pool);
        addAmenityChip("BBQ grill", bbq);
        addAmenityChip("Hot Tub", hotTub);
        addAmenityChip("Outdoor dining area", oda);
        addAmenityChip("Elevator", elevator);
        addAmenityChip("Amazing Views", view);
        addAmenityChip("Pool Table", poolTable);
        addAmenityChip("Piano", piano);
        addAmenityChip("Exercise Equipment", exerciseEqp);
        addAmenityChip("Outdoor Shower", outdooorShower);
        addAmenityChip("Lake Access", lakeAcces);
        addAmenityChip("Beach Access", beachAcces);
        addAmenityChip("Baby/Child-Friendly", bcf);
        addAmenityChip("Religious", religious);
        addAmenityChip("Fire Extinguisher", fireExtinguisher);
        addAmenityChip("Smoke Alarm", smokeAlarm);
        addAmenityChip("Contact", contact);
        addAmenityChip("First Aid", firstAid);
    }

    private void addAmenityChip(String label, boolean isSelected) {
        if (isSelected) {
            Chip chip = new Chip(this);
            chip.setText(label);
            chip.setChipStrokeColorResource(R.color.black);
            chip.setChipStrokeWidth(2);
            chip.setTextColor(getResources().getColor(R.color.black));
            chip.setCloseIconVisible(false);
            amenitiesChipGroup.addView(chip);
        }
    }

    private String generateCode() {
        Random random = new Random();
        long code = 100000000 + random.nextInt(900000000);
        return String.valueOf(code);
    }

    private String generateLetterCode() {
        String characters = "abcdefghijklmnopqrstuvwxyz";
        Random random = new Random();

        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            char randomChar = characters.charAt(random.nextInt(characters.length()));
            code.append(randomChar);
        }

        return code.toString();
    }

    private void initViews() {
        Intent getData = getIntent();

        weekdayPrice = getData.getDoubleExtra("weekdayPrice",0);
        weekendPrice = getData.getDoubleExtra("weekendPrice",0);

        title = getData.getStringExtra("title");
        describtion1 = getData.getStringExtra("describtion1");

        image1 = getData.getByteArrayExtra("image1");
        image2 = getData.getByteArrayExtra("image2");
        image3 = getData.getByteArrayExtra("image3");
        image4 = getData.getByteArrayExtra("image4");
        numPhotos = getData.getIntExtra("numPhotos",4);

        bedRooms = getData.getStringExtra("bedRooms");
        bathRooms = getData.getStringExtra("bathRooms");
        bed = getData.getStringExtra("bed");
        guests = getData.getStringExtra("guests");
        adress = getData.getStringExtra("adress");

        wifi = getData.getBooleanExtra("wifi", false);
        tv = getData.getBooleanExtra("tv", false);
        kitchen = getData.getBooleanExtra("kitchen", false);
        washer = getData.getBooleanExtra("washer", false);
        freeParking = getData.getBooleanExtra("freeParking", false);
        airConditioning = getData.getBooleanExtra("airConditioning", false);
        coffeMaker = getData.getBooleanExtra("coffeMaker", false);
        dryer = getData.getBooleanExtra("dryer", false);
        pool = getData.getBooleanExtra("pool", false);
        bbq = getData.getBooleanExtra("bbq", false);
        hotTub = getData.getBooleanExtra("hotTub", false);
        oda = getData.getBooleanExtra("oda", false);
        elevator = getData.getBooleanExtra("elevator", false);
        view = getData.getBooleanExtra("view", false);
        poolTable = getData.getBooleanExtra("poolTable", false);
        piano = getData.getBooleanExtra("piano", false);
        exerciseEqp = getData.getBooleanExtra("exerciseEqp", false);
        outdooorShower = getData.getBooleanExtra("outdooorShower", false);
        lakeAcces = getData.getBooleanExtra("lakeAcces", false);
        beachAcces = getData.getBooleanExtra("beachAcces", false);
        bcf = getData.getBooleanExtra("bcf", false);
        religious = getData.getBooleanExtra("religious", false);
        fireExtinguisher = getData.getBooleanExtra("fireExtinguisher", false);
        smokeAlarm = getData.getBooleanExtra("smokeAlarm", false);
        contact = getData.getBooleanExtra("contact", false);
        firstAid = getData.getBooleanExtra("firstAid", false);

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
}