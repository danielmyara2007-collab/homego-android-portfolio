package com.daniel.homego;

import static com.daniel.homego.AddHome.HomeReview.bytesToMB;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos2;
import com.daniel.homego.Navigations.Profile;
import com.daniel.homego.Firebase.User;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class EditHouse extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private List<Home> homeList;
    private List<HomePhotos1> homePhotos1List;
    private List<HomePhotos2> homePhotos2List;
    private List<User> userList;
    private String bedRooms, bathRooms, beds, guests, adress, title, describtion1, hId;
    private List<Integer> image1, image2, image3, image4;
    private List<Integer> image11, image22, image33, image44;
    private double weekdayPrice, weekendPrice;
    private int numPhotos;
    private byte[] byteArray1, byteArray2, byteArray3, byteArray4;
    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;
    private FusedLocationProviderClient fusedLocationClient;
    private ImageButton back, locationButton;
    private ImageView imageView, imageView2, imageView3, imageView4, selectedImageView;
    private TextView houseName, rooms, describtionText, location, price, locationEditText, percent, priceEditView;
    private EditText houseNameEdit, priceEdit, describtionEdit ;
    private androidx.cardview.widget.CardView locationView, locationMap;
    private Button edit, delete, addImage, changeIm1, changeIm2, changeIm3, changeIm4;
    private FirebaseAuth auth;
    private DatabaseReference databaseReferenceHomes,
            databaseReferenceHomesPhotos1, databaseReferenceHomesPhotos2
            , databaseReferenceUsers ;
    private ChipGroup amenitiesChipGroup;
    private Home home;
    private HomePhotos1 homeP1;
    private HomePhotos2 homeP2;
    private User userCurrent;
    private ViewGroup.LayoutParams params;
    private FrameLayout loadingOverlay;
    private VideoView progressBar;
    private WebView mapWebView;
    private LinearLayout priceLaayout, roomsEditView;
    private double basePrice, updatedPrice;
    private ImageButton minus, plus, plusBed, minusBed, plusBath, minusBath, plusGuest, minusGuest;
    private TextView num, bath, bed, guest;
    private static final int LOCATION_PERMISSION_REQUEST = 1;
    private TextToSpeech textToSpeech;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_house);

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
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SeekBar seekBar = findViewById(R.id.seekBar);
        priceLaayout = findViewById(R.id.priceLaayout);

        changeIm1 = findViewById(R.id.changeIm1);
        changeIm2 = findViewById(R.id.changeIm2);
        changeIm3 = findViewById(R.id.changeIm3);
        changeIm4 = findViewById(R.id.changeIm4);

        List<Button> changeButtons = new ArrayList<>();
        changeButtons.add(changeIm1);
        changeButtons.add(changeIm2);
        changeButtons.add(changeIm3);
        changeButtons.add(changeIm4);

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
        addImage = findViewById(R.id.addImage);

        auth = FirebaseAuth.getInstance();

        edit = findViewById(R.id.edit);
        percent = findViewById(R.id.percent);
        houseNameEdit = findViewById(R.id.houseNameEdit);
        priceEdit = findViewById(R.id.priceEdit);
        priceEditView = findViewById(R.id.priceEditView);
        describtionEdit = findViewById(R.id.describtionEdit);
        locationView = findViewById(R.id.locationView);
        locationMap = findViewById(R.id.locationMap);
        locationEditText = findViewById(R.id.locationEditText);
        roomsEditView = findViewById(R.id.roomsEditView);
        delete = findViewById(R.id.delete);

        mapWebView = findViewById(R.id.mapWebView);

        back = findViewById(R.id.backToProfile);
        houseName = findViewById(R.id.houseName);
        rooms = findViewById(R.id.roomsText);
        describtionText = findViewById(R.id.describtion);
        location = findViewById(R.id.location);
        imageView = findViewById(R.id.imageView1);
        imageView2 = findViewById(R.id.imageView2);
        imageView3 = findViewById(R.id.imageView3);
        imageView4 = findViewById(R.id.imageView4);
        price = findViewById(R.id.price);
        amenitiesChipGroup = findViewById(R.id.amenitiesChipGroup);
        locationButton = findViewById(R.id.adress);

        List<ImageView> imageViewList = new ArrayList<>();
        imageViewList.add(imageView);
        imageViewList.add(imageView2);
        imageViewList.add(imageView3);
        imageViewList.add(imageView4);

        databaseReferenceHomes = FirebaseDatabase.getInstance().getReference("homes");
        databaseReferenceHomesPhotos1 = FirebaseDatabase.getInstance().getReference("homes photo1");
        databaseReferenceHomesPhotos2 = FirebaseDatabase.getInstance().getReference("homes photo2");
        databaseReferenceUsers = FirebaseDatabase.getInstance().getReference("users");

        loadHomes();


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

        mapWebView.getSettings().setJavaScriptEnabled(true);

        locationEditText.setOnEditorActionListener((v, actionId, event) -> {
            String location = locationEditText.getText().toString().trim();
            if (!location.isEmpty()) {
                showMapFromLocation(location, mapWebView);
            }
            return true;
        });

        locationButton.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        LOCATION_PERMISSION_REQUEST);
            } else {
                updateLocation();
            }
        });

        back.setOnClickListener(v -> {
            startActivity(new Intent(this, Profile.class));
            finish();
        });

        delete.setOnClickListener(v -> {
            new AlertDialog.Builder(EditHouse.this)
                    .setTitle("Delete House")
                    .setMessage("Are you sure you want to delete this house?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        if (hId != null) {
                            DatabaseReference homeRef = FirebaseDatabase.getInstance().getReference("homes").child(hId);
                            homeRef.removeValue().addOnCompleteListener(task -> {});
                            DatabaseReference homeRef1 = FirebaseDatabase.getInstance().getReference("homes photo1").child(hId);
                            homeRef1.removeValue().addOnCompleteListener(task -> {});
                            DatabaseReference homeRef2 = FirebaseDatabase.getInstance().getReference("homes photo2").child(hId);
                            homeRef2.removeValue().addOnCompleteListener(task -> {});
                            DatabaseReference homeRef3 = FirebaseDatabase.getInstance().getReference("homes photo3").child(hId);
                            homeRef3.removeValue().addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(EditHouse.this, "House deleted", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(EditHouse.this, Profile.class));
                                    finish();
                                } else {
                                    Toast.makeText(EditHouse.this, "Failed to delete house", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        changeIm1.setOnClickListener(v -> openGallery(imageView));
        changeIm2.setOnClickListener(v -> openGallery(imageView2));
        changeIm3.setOnClickListener(v -> openGallery(imageView3));
        changeIm4.setOnClickListener(v -> openGallery(imageView4));

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                String inputText = priceEdit.getText().toString().trim();

                try {
                    basePrice = inputText.isEmpty() ? 0.0 : Double.parseDouble(inputText);
                }
                catch (NumberFormatException e) {
                    basePrice = 0.0;
                }

                updatedPrice = basePrice + (basePrice * progress / 100);
                priceEditView.setText(String.format("Price: ₪%.2f", updatedPrice));
                percent.setText(String.format("%.2f%%", (float) progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        edit.setOnClickListener(v -> {
            if (edit.getText().equals("Edit")) {
                edit.setText("Save");

                houseNameEdit.setText(houseName.getText());
                houseNameEdit.setVisibility(View.VISIBLE);
                houseName.setVisibility(View.GONE);

                priceLaayout.setVisibility(View.VISIBLE);
                price.setVisibility(View.GONE);

                roomsEditView.setVisibility(View.VISIBLE);
                rooms.setVisibility(View.GONE);

                describtionEdit.setText(describtionText.getText());
                describtionText.setVisibility(View.GONE);
                describtionEdit.setVisibility(View.VISIBLE);

                locationView.setVisibility(View.VISIBLE);
                locationEditText.setText(location.getText());
                locationMap.setVisibility(View.VISIBLE);
                location.setVisibility(View.GONE);

                bed.setText(beds);
                bath.setText(bathRooms);
                guest.setText(guests);
                num.setText(bedRooms);

                for (int i = 0; i < numPhotos; i++) {
                    changeButtons.get(i).setVisibility(View.VISIBLE);
                    if (i > 0) {
                        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) imageViewList.get(i).getLayoutParams();
                        params.setMarginStart((int) (90 * getResources().getDisplayMetrics().density));
                        imageViewList.get(i).setLayoutParams(params);
                    }
                }
                if (numPhotos != changeButtons.size()) {addImage.setVisibility(View.VISIBLE);}



                updatedPrice = weekendPrice;

                findViewById(R.id.booleenChips).setVisibility(View.VISIBLE);

                ((Chip) findViewById(R.id.wifi)).setChecked(wifi);
                ((Chip) findViewById(R.id.tv)).setChecked(tv);
                ((Chip) findViewById(R.id.kitchen)).setChecked(kitchen);
                ((Chip) findViewById(R.id.washer)).setChecked(washer);
                ((Chip) findViewById(R.id.freeParking)).setChecked(freeParking);
                ((Chip) findViewById(R.id.airConditioning)).setChecked(airConditioning);
                ((Chip) findViewById(R.id.coffeMaker)).setChecked(coffeMaker);
                ((Chip) findViewById(R.id.dryer)).setChecked(dryer);
                ((Chip) findViewById(R.id.pool)).setChecked(pool);
                ((Chip) findViewById(R.id.bbq)).setChecked(bbq);
                ((Chip) findViewById(R.id.hotTub)).setChecked(hotTub);
                ((Chip) findViewById(R.id.oda)).setChecked(oda);
                ((Chip) findViewById(R.id.elevator)).setChecked(elevator);
                ((Chip) findViewById(R.id.view)).setChecked(view);
                ((Chip) findViewById(R.id.poolTable)).setChecked(poolTable);
                ((Chip) findViewById(R.id.piano)).setChecked(piano);
                ((Chip) findViewById(R.id.exerciseEqp)).setChecked(exerciseEqp);
                ((Chip) findViewById(R.id.outdooorShower)).setChecked(outdooorShower);
                ((Chip) findViewById(R.id.lakeAcces)).setChecked(lakeAcces);
                ((Chip) findViewById(R.id.beachAcces)).setChecked(beachAcces);
                ((Chip) findViewById(R.id.bcf)).setChecked(bcf);
                ((Chip) findViewById(R.id.religious)).setChecked(religious);
                ((Chip) findViewById(R.id.fireExtinguisher)).setChecked(fireExtinguisher);
                ((Chip) findViewById(R.id.smokeAlarm)).setChecked(smokeAlarm);
                ((Chip) findViewById(R.id.contact)).setChecked(contact);
                ((Chip) findViewById(R.id.firstAid)).setChecked(firstAid);

                if (!locationEditText.getText().toString().trim().isEmpty()) {
                    showMapFromLocation(locationEditText.getText().toString().trim(), mapWebView);
                }
            }
            else {
                new androidx.appcompat.app.AlertDialog.Builder(EditHouse.this)
                        .setTitle("Publish Changes?")
                        .setMessage("Are you sure you want to save the changes and publish this house?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            saveHouse();
                            edit.setText("Edit");
                            findViewById(R.id.booleenChips).setVisibility(View.GONE);

                            Log.d("Firebase", "image1 size: " + getListSizeInMB(convertByteListToIntList(convertByteArrayToList(byteArray1))) + " MB");
                            Log.d("Firebase", "image2 size: " + getListSizeInMB(convertByteListToIntList(convertByteArrayToList(byteArray2))) + " MB");
                            Log.d("Firebase", "image3 size: " + getListSizeInMB(convertByteListToIntList(convertByteArrayToList(byteArray3))) + " MB");
                            Log.d("Firebase", "image4 size: " + getListSizeInMB(convertByteListToIntList(convertByteArrayToList(byteArray4))) + " MB");

                            houseName.setText(houseNameEdit.getText());
                            houseNameEdit.setVisibility(View.GONE);
                            houseName.setVisibility(View.VISIBLE);

                            double originalPrice;
                            try {
                                originalPrice = Double.parseDouble(priceEdit.getText().toString());
                            } catch (NumberFormatException e) {
                                originalPrice = 0.0;
                            }

                            price.setText(String.format("₪%.0f / ₪%.0f", originalPrice, updatedPrice));
                            priceLaayout.setVisibility(View.GONE);
                            price.setVisibility(View.VISIBLE);

                            rooms.setText(guest.getText() + " guests / " + num.getText() + " bedRooms / " + bed.getText() + " beds / " + bath.getText() + " bathRooms");
                            roomsEditView.setVisibility(View.GONE);
                            rooms.setVisibility(View.VISIBLE);

                            describtionText.setText(describtionEdit.getText());
                            describtionText.setVisibility(View.VISIBLE);
                            describtionEdit.setVisibility(View.GONE);

                            locationView.setVisibility(View.GONE);
                            location.setText(locationEditText.getText());
                            locationMap.setVisibility(View.GONE);
                            location.setVisibility(View.VISIBLE);

                            for (int i = 0; i < changeButtons.size(); i++) {
                                changeButtons.get(i).setVisibility(View.GONE);
                                if (i > 0) {
                                    ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) imageViewList.get(i).getLayoutParams();
                                    params.setMarginStart((int) (16 * getResources().getDisplayMetrics().density));
                                    imageViewList.get(i).setLayoutParams(params);
                                }
                            }
                            addImage.setVisibility(View.GONE);

                            Toast.makeText(EditHouse.this, "Changes published", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {})
                        .show();
            }
        });
        int widthInDp = 300;
        int widthInPx = (int) (widthInDp * getResources().getDisplayMetrics().density);

        addImage.setOnClickListener(v -> {
            if (numPhotos == 3) {
                openGallery(imageView4);
                params = imageView4.getLayoutParams();
                params.width = widthInPx;
                imageView4.setLayoutParams(params);
            }
            if (numPhotos <= 3) {
                numPhotos++;
                Log.d("NumPhotos", ""+numPhotos);
            }
            for (int i = 0; i < numPhotos; i++) {
                changeButtons.get(i).setVisibility(View.VISIBLE);
                if (i > 0) {
                    ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) imageViewList.get(i).getLayoutParams();
                    params.setMarginStart((int) (90 * getResources().getDisplayMetrics().density));
                    imageViewList.get(i).setLayoutParams(params);
                }
            }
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
                    homeP1 = hom;
                    image1 = hom.getImage1();
                    image2 = hom.getImage2();
                    break;
                } else {
                    Log.e("Firebase", "photos not found");

                }
            }

            for (HomePhotos2 hom : homePhotos2List) {
                if (hom.gethId() != null && hom.gethId().equals(hId)) {
                    homeP2 = hom;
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

    private void homeThings()  {
        bedRooms = home.getBedRooms();
        bathRooms = home.getBathRooms();
        beds = home.getBed();
        guests = home.getGuests();
        adress = home.getAddress();
        title = home.getTitle();
        describtion1 = home.getDescription1();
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

        progressBar.setVisibility(View.GONE);
        loadingOverlay.setVisibility(View.GONE);

    }

    private void loadHome() {
        houseName.setText(title);
        price.setText(String.format("₪%.0f / ₪%.0f", weekdayPrice, weekendPrice));
        priceEdit.setText(String.valueOf(weekdayPrice));
        rooms.setText(guests + " guests / " + bedRooms + " bedRooms / " + beds + " beds / " + bathRooms + " bathRooms");
        describtionText.setText(describtion1);
        location.setText(adress);

        Chip wifiChip = findViewById(R.id.wifi);
        Chip tvChip = findViewById(R.id.tv);
        Chip kitchenChip = findViewById(R.id.kitchen);
        Chip washerChip = findViewById(R.id.washer);
        Chip freeParkingChip = findViewById(R.id.freeParking);
        Chip airConditioningChip = findViewById(R.id.airConditioning);
        Chip coffeeMakerChip = findViewById(R.id.coffeMaker);
        Chip dryerChip = findViewById(R.id.dryer);
        Chip poolChip = findViewById(R.id.pool);
        Chip bbqChip = findViewById(R.id.bbq);
        Chip hotTubChip = findViewById(R.id.hotTub);
        Chip odaChip = findViewById(R.id.oda);
        Chip elevatorChip = findViewById(R.id.elevator);
        Chip viewChip = findViewById(R.id.view);
        Chip poolTableChip = findViewById(R.id.poolTable);
        Chip pianoChip = findViewById(R.id.piano);
        Chip exerciseEqpChip = findViewById(R.id.exerciseEqp);
        Chip outdoorShowerChip = findViewById(R.id.outdooorShower);
        Chip lakeAccessChip = findViewById(R.id.lakeAcces);
        Chip beachAccessChip = findViewById(R.id.beachAcces);
        Chip bcfChip = findViewById(R.id.bcf);
        Chip religiousChip = findViewById(R.id.religious);
        Chip fireExtinguisherChip = findViewById(R.id.fireExtinguisher);
        Chip smokeAlarmChip = findViewById(R.id.smokeAlarm);
        Chip contactChip = findViewById(R.id.contact);
        Chip firstAidChip = findViewById(R.id.firstAid);

        wifiChip.setChecked(wifi);
        tvChip.setChecked(tv);
        kitchenChip.setChecked(kitchen);
        washerChip.setChecked(washer);
        freeParkingChip.setChecked(freeParking);
        airConditioningChip.setChecked(airConditioning);
        coffeeMakerChip.setChecked(coffeMaker);
        dryerChip.setChecked(dryer);
        poolChip.setChecked(pool);
        bbqChip.setChecked(bbq);
        hotTubChip.setChecked(hotTub);
        odaChip.setChecked(oda);
        elevatorChip.setChecked(elevator);
        viewChip.setChecked(view);
        poolTableChip.setChecked(poolTable);
        pianoChip.setChecked(piano);
        exerciseEqpChip.setChecked(exerciseEqp);
        outdoorShowerChip.setChecked(outdooorShower);
        lakeAccessChip.setChecked(lakeAcces);
        beachAccessChip.setChecked(beachAcces);
        bcfChip.setChecked(bcf);
        religiousChip.setChecked(religious);
        fireExtinguisherChip.setChecked(fireExtinguisher);
        smokeAlarmChip.setChecked(smokeAlarm);
        contactChip.setChecked(contact);
        firstAidChip.setChecked(firstAid);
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
    private void saveHouse() {
        byteArray1 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView.getDrawable()).getBitmap()), 30);
        byteArray2 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView2.getDrawable()).getBitmap()), 30);
        byteArray3 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView3.getDrawable()).getBitmap()), 30);
        if (numPhotos == 4) {
            byteArray4 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView4.getDrawable()).getBitmap()), 30);
            image44 = convertByteListToIntList(convertByteArrayToList(byteArray4));
        }

        image11 = convertByteListToIntList(convertByteArrayToList(byteArray1));
        image22 = convertByteListToIntList(convertByteArrayToList(byteArray2));
        image33 = convertByteListToIntList(convertByteArrayToList(byteArray3));

        home.setTitle(houseName.getText().toString().trim());
        home.setWeekdayPrice(Double.parseDouble(priceEdit.getText().toString()));
        home.setWeekendPrice(updatedPrice);
        home.setBedRooms(num.getText().toString());
        home.setBathRooms(bath.getText().toString());
        home.setBed(bed.getText().toString());
        home.setGuests(guest.getText().toString());
        home.setAddress(location.getText().toString().trim());
        home.setDescription1(describtionText.getText().toString().trim());

        home.setNumPhotos(numPhotos);

        home.setWifi(((Chip) findViewById(R.id.wifi)).isChecked());
        home.setTv(((Chip) findViewById(R.id.tv)).isChecked());
        home.setKitchen(((Chip) findViewById(R.id.kitchen)).isChecked());
        home.setWasher(((Chip) findViewById(R.id.washer)).isChecked());
        home.setFreeParking(((Chip) findViewById(R.id.freeParking)).isChecked());
        home.setAirConditioning(((Chip) findViewById(R.id.airConditioning)).isChecked());
        home.setCoffeeMaker(((Chip) findViewById(R.id.coffeMaker)).isChecked());
        home.setDryer(((Chip) findViewById(R.id.dryer)).isChecked());
        home.setPool(((Chip) findViewById(R.id.pool)).isChecked());
        home.setBbq(((Chip) findViewById(R.id.bbq)).isChecked());
        home.setHotTub(((Chip) findViewById(R.id.hotTub)).isChecked());
        home.setOda(((Chip) findViewById(R.id.oda)).isChecked());
        home.setElevator(((Chip) findViewById(R.id.elevator)).isChecked());
        home.setView(((Chip) findViewById(R.id.view)).isChecked());
        home.setPoolTable(((Chip) findViewById(R.id.poolTable)).isChecked());
        home.setPiano(((Chip) findViewById(R.id.piano)).isChecked());
        home.setExerciseEqp(((Chip) findViewById(R.id.exerciseEqp)).isChecked());
        home.setOutdoorShower(((Chip) findViewById(R.id.outdooorShower)).isChecked());
        home.setLakeAccess(((Chip) findViewById(R.id.lakeAcces)).isChecked());
        home.setBeachAccess(((Chip) findViewById(R.id.beachAcces)).isChecked());
        home.setBcf(((Chip) findViewById(R.id.bcf)).isChecked());
        home.setReligious(((Chip) findViewById(R.id.religious)).isChecked());
        home.setFireExtinguisher(((Chip) findViewById(R.id.fireExtinguisher)).isChecked());
        home.setSmokeAlarm(((Chip) findViewById(R.id.smokeAlarm)).isChecked());
        home.setContact(((Chip) findViewById(R.id.contact)).isChecked());
        home.setFirstAid(((Chip) findViewById(R.id.firstAid)).isChecked());

        FirebaseDatabase.getInstance().getReference("homes")
                .child(home.gethId())
                .setValue(home)
                .addOnSuccessListener(aVoid -> {
                    Log.d("FireBase", "Updated in Firebase 1");
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "1Error: " + e.getMessage());
                });

        DatabaseReference ref1 = FirebaseDatabase.getInstance().getReference("homes photo1").child(home.gethId());

        if (image11 != image1) {
            ref1.child("image1").setValue(convertByteListToIntList(convertByteArrayToList(byteArray1)))
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "image1 saved successfully"))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to save image1: " + e.getMessage()));
        }
        if (image22 != image2) {
            ref1.child("image2").setValue(convertByteListToIntList(convertByteArrayToList(byteArray2)))
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "image2 saved successfully"))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to save image2: " + e.getMessage()));
        }

        ref1.child("uId").setValue(home.getUid())
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "uId1 saved successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to save uId1: " + e.getMessage()));


        ref1.child("hId").setValue(homeP1.gethId())
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "hId1 saved successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to save hId1: " + e.getMessage()));


        DatabaseReference ref2 = FirebaseDatabase.getInstance().getReference("homes photo2").child(home.gethId());

        if (image33 != image3) {
            ref2.child("image3").setValue(convertByteListToIntList(convertByteArrayToList(byteArray3)))
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "image3 saved successfully"))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to save image3: " + e.getMessage()));
        }
        if (image44 != image4) {
            ref2.child("image4").setValue(convertByteListToIntList(convertByteArrayToList(byteArray4)))
                    .addOnSuccessListener(aVoid -> Log.d("Firebase", "image4 saved successfully"))
                    .addOnFailureListener(e -> Log.e("Firebase", "Failed to save image4: " + e.getMessage()));
        }
        ref2.child("uId").setValue(home.getUid())
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "uId2 saved successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to save uId2: " + e.getMessage()));

        ref2.child("hId").setValue(homeP2.gethId())
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "hId2 saved successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to save hId2: " + e.getMessage()));
    }
    private void openGallery(ImageView iv) {
        selectedImageView = iv;
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && selectedImageView != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                selectedImageView.setImageURI(selectedImageUri);
            }
        }
    }
    private byte[] compressBitmapToByteArray(Bitmap bitmap, int targetSizeKB) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        compressBitmapToSize(bitmap, targetSizeKB, stream);
        return stream.toByteArray();
    }
    private void compressBitmapToSize(Bitmap bitmap, int targetSizeKB, OutputStream stream) {
        int quality = 100;
        ByteArrayOutputStream tempStream;

        do {
            tempStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, tempStream);

            if (tempStream.toByteArray().length / 1024 > targetSizeKB) {
                quality -= 5;
            }
        } while (tempStream.toByteArray().length / 1024 > targetSizeKB && quality > 10);

        try {
            stream.write(tempStream.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        }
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
    public static double getListSizeInMB(List<Integer> intList) {
        if (intList != null) {
            long totalSizeInBytes = 0;

            totalSizeInBytes += intList.size() * 8;

            totalSizeInBytes += intList.size() * 4;

            return bytesToMB(totalSizeInBytes);
        }
        return 0;
    }
    public Bitmap crop(Bitmap original) {
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();

        float targetRatio = 16f / 9f;

        int newWidth = originalWidth;
        int newHeight = (int) (newWidth / targetRatio);

        if (newHeight > originalHeight) {
            newHeight = originalHeight;
            newWidth = (int) (newHeight * targetRatio);
        }

        int xOffset = (originalWidth - newWidth) / 2;
        int yOffset = (originalHeight - newHeight) / 2;

        return Bitmap.createBitmap(original, xOffset, yOffset, newWidth, newHeight);
    }
}