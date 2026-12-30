package com.daniel.homego.Home;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.Chat;
import com.daniel.homego.HostPage;
import com.daniel.homego.Navigations.Explore;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos2;
import com.daniel.homego.R;
import com.daniel.homego.Firebase.User;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class HomePage extends AppCompatActivity {
    private androidx.cardview.widget.CardView hostedPage;
    private List<Home> homeList;
    private List<HomePhotos1> homePhotos1List;
    private List<HomePhotos2> homePhotos2List;
    private List<User> userList;
    private String bedRooms, bathRooms, bed, guests, adress, title, describtion1, userId, hId;
    private List<Integer> image1, image2, image3, image4;
    private double weekdayPrice, weekendPrice;
    private int numPhotos;

    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;

    private ImageButton back;
    private ImageView imageView, imageView2, imageView3, imageView4, profile_image;
    private TextView houseName, firstName, rooms, describtionText, location, price;
    private Button reserve, message, addToWish;
    private FirebaseAuth auth;
    private DatabaseReference databaseReferenceHomes,
            databaseReferenceHomesPhotos1, databaseReferenceHomesPhotos2
            , databaseReferenceUsers ;
    private ChipGroup amenitiesChipGroup;
    private Home home;
    private User userCurrent;
    private ViewGroup.LayoutParams params;
    private FrameLayout loadingOverlay;
    private VideoView progressBar, PaymentAnimation;
    private TextToSpeech textToSpeech;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);

        progressBar = findViewById(R.id.loadingSpinner);

        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animation);
        progressBar.setVideoURI(videoUri);

        PaymentAnimation = findViewById(R.id.PaymentAnimation);
        videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.animationblue);
        PaymentAnimation.setVideoURI(videoUri);

        progressBar.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            progressBar.start();
        });
        loadingOverlay = findViewById(R.id.loadingOverlay);
        progressBar.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.VISIBLE);


        auth = FirebaseAuth.getInstance();

        hostedPage = findViewById(R.id.hostedPage);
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
        reserve = findViewById(R.id.reserve);
        message = findViewById(R.id.message);
        addToWish = findViewById(R.id.addToWishlist);
        profile_image = findViewById(R.id.profile_image);

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferenceHomesPhotos1 = FirebaseDatabase.getInstance().getReference("homes photo1");
        databaseReferenceHomesPhotos2 = FirebaseDatabase.getInstance().getReference("homes photo2");
        databaseReferenceUsers = FirebaseDatabase.getInstance().getReference("users");

        loadHomes();

        hostedPage.setOnClickListener(v -> {
            Intent intent = new Intent(this, HostPage.class);
            intent.putExtra("uId", userCurrent.getuId());
            startActivity(intent);
            finish();
        });

        back.setOnClickListener(v -> {
            startActivity(new Intent(HomePage.this, Explore.class));
            finish();
        });

        reserve.setOnClickListener(v -> {
            Intent intent = new Intent(HomePage.this, ReserveHome.class);
            intent.putExtra("hId", hId);
            startActivity(intent);
            finish();
        });

        addToWish.setOnClickListener(v -> {
            PaymentAnimation.setVisibility(View.VISIBLE);
            addToWish.setText("");
            PaymentAnimation.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                PaymentAnimation.start();
            });
            saveWish();
        });

        message.setOnClickListener(v -> {
            Intent intent = new Intent(HomePage.this, Chat.class);
            intent.putExtra("receiverId", home.getUid());
            intent.putExtra("homeId", home.gethId());
            this.startActivity(intent);
            finish();
        });

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Language not supported");
                } else {
                    Log.d("TTS", "TTS is ready");
                }
            } else {
                Log.e("TTS", "Init failed");
            }
        });

        describtionText.setOnClickListener(v -> {
            String text = describtionText.getText().toString();
            if (textToSpeech.isSpeaking()) {
                textToSpeech.stop();
            } else {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });
    }

    private void loadHomes() {
        homeList = new ArrayList<>();
        homePhotos1List = new ArrayList<>();
        homePhotos2List = new ArrayList<>();
        userList = new ArrayList<>();
        databaseReferenceHomes.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                homeList.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    Home home1 = homeSnapshot.getValue(Home.class);
                    if (home1 != null) homeList.add(home1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
        });

        databaseReferenceUsers.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    User user = homeSnapshot.getValue(User.class);
                    if (user != null) userList.add(user);
                }
                Log.d("Firebase",userList.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
        });

        databaseReferenceHomesPhotos1.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                homePhotos1List.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    HomePhotos1 homeP = homeSnapshot.getValue(HomePhotos1.class);
                    if (homeP != null) homePhotos1List.add(homeP);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
        });

        databaseReferenceHomesPhotos2.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                homePhotos2List.clear();
                for (DataSnapshot homeSnapshot : snapshot.getChildren()) {
                    HomePhotos2 homeP = homeSnapshot.getValue(HomePhotos2.class);
                    if (homeP != null) homePhotos2List.add(homeP);
                }
                initViews();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error loading homes: " + error.getMessage());
            }
        });
    }

    private void initViews() {
        hId = getIntent().getStringExtra("hId");
        if (hId != null) {

            for (HomePhotos1 hom : homePhotos1List) {
                if (hom.gethId() != null && hom.gethId().equals(hId)) {
                    image1 = hom.getImage1();
                    image2 = hom.getImage2();
                    break;
                } else {
                    Log.e("Firebase", "photos not found");

                }
            }

            for (HomePhotos2 hom : homePhotos2List) {
                if (hom.gethId() != null && hom.gethId().equals(hId)) {
                    image3 = hom.getImage3();
                    image4 = hom.getImage4();
                    break;
                }
            }

            for (Home hom : homeList) {
                if (hom.gethId() != null && hom.gethId().equals(hId)) {
                    home = hom;
                    break;
                }
            }

            if (home != null) {
                for (User user : userList) {
                    Log.d("DEBUG", "Comparing: user.uId = " + user.getuId() + " vs home.uid = " + home.getUid());

                    if (user.getuId() != null && user.getuId().equals(home.getUid())) {
                        userCurrent = user;
                        Log.d("DEBUG", "User FOUND: " + user.getUserName());
                        break;
                    }
                }
                if (userCurrent != null){
                    homeThings();
                }

            } else {
                Toast.makeText(this, "Home not found", Toast.LENGTH_SHORT).show();
                Log.e("FireBase","Home not found");
            }

        } else {
            Toast.makeText(this, "Invalid Home ID", Toast.LENGTH_SHORT).show();
        }
    }

    private void homeThings() {
        bedRooms = home.getBedRooms();
        bathRooms = home.getBathRooms();
        bed = home.getBed();
        guests = home.getGuests();
        adress = home.getAddress();
        title = home.getTitle();
        describtion1 = home.getDescription1();
        userId = home.getUid();
        weekdayPrice = home.getWeekdayPrice();
        weekendPrice = home.getWeekendPrice();
        numPhotos = home.getNumPhotos();

        if (numPhotos>4) numPhotos=4;

        List<Bitmap> images = new ArrayList<>();

        List<List<Integer>> imageLists = Arrays.asList(image1, image2, image3, image4);

        for (List<Integer> image : imageLists) {
            byte[] byteArray = convertByteListToByteArray(convertIntegerListToByteList(image));
            Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
            images.add(bitmap);
        }
        List<ImageView> imageViews = Arrays.asList(imageView, imageView2, imageView3, imageView4);

        for (int i = 0; i < numPhotos; i++) {
            ImageView imgView = imageViews.get(i);
            if (i < numPhotos) {
                Bitmap bitmap = images.get(i);
                imgView.setImageBitmap(bitmap);
                imgView.setVisibility(View.VISIBLE);
            } else {
                imgView.setVisibility(View.GONE);
                ViewGroup.LayoutParams params = imgView.getLayoutParams();
                params.width = 0;
                imgView.setLayoutParams(params);
            }
        }

        if (numPhotos==3){
            params = imageView4.getLayoutParams();
            params.width = 0;
            imageView4.setLayoutParams(params);
        }

        wifi = home.getWifi(); tv = home.getTv(); kitchen = home.getKitchen();
        washer = home.getWasher(); freeParking = home.getFreeParking(); airConditioning = home.getAirConditioning();
        coffeMaker = home.getCoffeeMaker(); dryer = home.getDryer(); pool = home.getPool();
        bbq = home.getBbq(); hotTub = home.getHotTub(); oda = home.getOda(); elevator = home.getElevator();
        view = home.getView(); poolTable = home.getPoolTable(); piano = home.getPiano();
        exerciseEqp = home.getExerciseEqp(); outdooorShower = home.getOutdoorShower();
        lakeAcces = home.getLakeAccess(); beachAcces = home.getBeachAccess(); bcf = home.getBcf();
        religious = home.getReligious(); fireExtinguisher = home.getFireExtinguisher(); smokeAlarm = home.getSmokeAlarm();
        contact = home.getContact(); firstAid = home.getFirstAid();

        loadHome();
        displaySelectedAmenities();
        progressBar.setVisibility(View.GONE);
        loadingOverlay.setVisibility(View.GONE);

    }

    private void loadHome() {
        houseName.setText(title);
        addToWish.setText("add to wishlist");
        price.setText(String.format("₪%.0f / ₪%.0f", weekdayPrice, weekendPrice));
        rooms.setText(guests + " guests / " + bedRooms + " bedRooms / " + bed + " beds / " + bathRooms + " bathRooms");
        describtionText.setText(describtion1);
        location.setText(adress);
        if (userCurrent != null){
            profile_image.setImageBitmap(convertByteArrayToBitmap(convertByteListToByteArray(convertIntegerListToByteList(userCurrent.getPhoto()))));
            firstName.setText("hosted by "+userCurrent.getUserName());
        }
        else { Log.e("Firebase", "User not found");}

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


    private List<Byte> convertIntegerListToByteList(List<Integer> integerList) {
        List<Byte> byteList = new ArrayList<>();
        if (integerList == null) {
            return byteList;
        }
        for (Integer integer : integerList) {
            byteList.add(integer.byteValue());
        }
        return byteList;
    }

    private byte[] convertByteListToByteArray(List<Byte> byteList) {
        byte[] byteArray = new byte[byteList.size()];
        for (int i = 0; i < byteList.size(); i++) {
            byteArray[i] = byteList.get(i);
        }
        return byteArray;
    }
    public Bitmap convertByteArrayToBitmap(byte[] byteArray) {
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }

    private void saveWish() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("wishlist");

            userRef.get().addOnSuccessListener(snapshot -> {
                List<String> wishlist = new ArrayList<>();

                if (snapshot.exists()) {
                    wishlist = snapshot.getValue(new GenericTypeIndicator<List<String>>() {});
                }

                if (wishlist == null) {
                    wishlist = new ArrayList<>();
                }

                if (!wishlist.contains(hId)) {
                    wishlist.add(hId);
                }

                userRef.setValue(wishlist)
                        .addOnSuccessListener(aVoid -> {
                            Log.d("wishlist", "Wishlist saved successfully!");
                            Toast.makeText(this, "Added to your wishlist", Toast.LENGTH_SHORT).show();

                            new android.os.Handler().postDelayed(() -> {}, 2000);
                            new android.os.Handler().postDelayed(() -> {
                                PaymentAnimation.setVisibility(View.GONE);
                                addToWish.setText("Done");
                            }, 1500);
                        })
                        .addOnFailureListener(e -> {
                            Log.e("wishlist", "Failed to save wishlist", e);
                            Toast.makeText(this, "Failed to add to wishlist", Toast.LENGTH_SHORT).show();
                        });
            }).addOnFailureListener(e -> {
                Log.e("wishlist", "Failed to read wishlist", e);
            });

        } else {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}