package com.daniel.homego.AddHome;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.Manifest;
import com.daniel.homego.R;
import com.daniel.homego.signup.SignupPassword;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomePhotos extends AppCompatActivity {
    private String bedRooms, bathRooms, bed, guests, adress;
    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;
    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageButton back;
    private Button next, addPhotos;
    private ImageView imageView1, imageView2, imageView3, imageView4;
    private byte[] byteArray1, byteArray2, byteArray3, byteArray4;
    int numPhotos = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_photos);

        back = findViewById(R.id.backToProfile);
        next = findViewById(R.id.next);
        addPhotos = findViewById(R.id.addPhotos);
        imageView1 = findViewById(R.id.imageView1);
        imageView2 = findViewById(R.id.imageView2);
        imageView3 = findViewById(R.id.imageView3);
        imageView4 = findViewById(R.id.imageView4);

        initViews();


        next.setOnClickListener(v -> {
            if (numPhotos <=2){
                Toast.makeText(HomePhotos.this, "you need a least 3 photos", Toast.LENGTH_SHORT).show();
            }
            else {
                Intent intent = new Intent(HomePhotos.this, HomeDescription.class);

                photoSaving();

                intent.putExtra("image1", byteArray1);
                intent.putExtra("image2", byteArray2);
                intent.putExtra("image3", byteArray3);

                if (numPhotos >= 4) {
                    intent.putExtra("image4", byteArray4);
                }

                intent.putExtra("numPhotos", numPhotos);

                intent.putExtra("wifi", wifi);
                intent.putExtra("tv", tv);
                intent.putExtra("kitchen", kitchen);
                intent.putExtra("washer", washer);
                intent.putExtra("freeParking", freeParking);
                intent.putExtra("airConditioning", airConditioning);
                intent.putExtra("coffeMaker", coffeMaker);
                intent.putExtra("dryer", dryer);
                intent.putExtra("pool", pool);
                intent.putExtra("bbq", bbq);
                intent.putExtra("hotTub", hotTub);
                intent.putExtra("oda", oda);
                intent.putExtra("elevator", elevator);
                intent.putExtra("view", view);
                intent.putExtra("poolTable", poolTable);
                intent.putExtra("piano", piano);
                intent.putExtra("exerciseEqp", exerciseEqp);
                intent.putExtra("outdooorShower", outdooorShower);
                intent.putExtra("lakeAcces", lakeAcces);
                intent.putExtra("beachAcces", beachAcces);
                intent.putExtra("religious", religious);
                intent.putExtra("fireExtinguisher", fireExtinguisher);
                intent.putExtra("smokeAlarm", smokeAlarm);
                intent.putExtra("contact", contact);
                intent.putExtra("firstAid", firstAid);
                intent.putExtra("bcf", bcf);

                intent.putExtra("bedRooms", bedRooms);
                intent.putExtra("bathRooms", bathRooms);
                intent.putExtra("bed", bed);
                intent.putExtra("guests", guests);
                intent.putExtra("adress", adress);

                startActivity(intent);
            }
        });

        back.setOnClickListener(v -> {
            Intent intent = new Intent(HomePhotos.this, HomeToOffer.class);
            startActivity(intent);
        });

        addPhotos.setOnClickListener(v -> openGallery());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                if (imageView1.getDrawable() == null) {
                    imageView1.setImageURI(selectedImageUri);
                    ViewGroup.LayoutParams params = imageView1.getLayoutParams();
                    params.height = 800;
                    imageView1.setLayoutParams(params);
                    numPhotos = 1;
                }
                else if (imageView2.getDrawable() == null) {
                    imageView2.setImageURI(selectedImageUri);
                    ViewGroup.LayoutParams params = imageView1.getLayoutParams();
                    params.height = 800;
                    imageView2.setLayoutParams(params);
                    numPhotos = 2;
                }
                else if (imageView3.getDrawable() == null) {
                    imageView3.setImageURI(selectedImageUri);
                    ViewGroup.LayoutParams params = imageView1.getLayoutParams();
                    params.height = 800;
                    imageView3.setLayoutParams(params);
                    numPhotos = 3;
                }
                else if (imageView4.getDrawable() == null) {
                    imageView4.setImageURI(selectedImageUri);
                    ViewGroup.LayoutParams params = imageView1.getLayoutParams();
                    params.height = 800;
                    imageView4.setLayoutParams(params);
                    numPhotos = 4;
                }
            }
        }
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
    private byte[] compressBitmapToByteArray(Bitmap bitmap, int targetSizeKB) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        compressBitmapToSize(bitmap, targetSizeKB, stream);
        return stream.toByteArray();
    }

    private void photoSaving() {
        byteArray1 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView1.getDrawable()).getBitmap()), 30);
        byteArray2 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView2.getDrawable()).getBitmap()), 30);
        byteArray3 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView3.getDrawable()).getBitmap()), 30);

        if (numPhotos >= 4) {
            byteArray4 = compressBitmapToByteArray(crop(((BitmapDrawable) imageView4.getDrawable()).getBitmap()), 30);
        }
    }

    private void initViews() {
        Intent getData = getIntent();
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

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
        }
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