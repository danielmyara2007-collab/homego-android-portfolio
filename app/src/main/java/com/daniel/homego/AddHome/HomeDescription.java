package com.daniel.homego.AddHome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.R;

public class HomeDescription extends AppCompatActivity {
    private String bedRooms, bathRooms, bed, guests, adress;
    private byte[] image1, image2, image3, image4, image5, image6;
    private Boolean wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;
    private int numPhotos;
    private ImageButton back;
    private Button next;
    private EditText title, describtion1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_description);

        back = findViewById(R.id.backToProfile);
        next = findViewById(R.id.next);
        title = findViewById(R.id.title);
        describtion1 = findViewById(R.id.describtion);

        initViews();

        back.setOnClickListener(v -> {
            Intent intent = new Intent(HomeDescription.this, HomePhotos.class);
            startActivity(intent);
        });

        next.setOnClickListener(v -> {
            if (title.getText().toString().trim().isEmpty() || describtion1.getText().toString().trim().isEmpty()){
                Toast.makeText(HomeDescription.this, "you didn't give a title or a describtion", Toast.LENGTH_SHORT).show();
            }
            else {
                Intent intent = new Intent(HomeDescription.this, HomePrice.class);

                intent.putExtra("title", title.getText().toString());
                intent.putExtra("describtion1", describtion1.getText().toString());

                intent.putExtra("image1", image1);
                intent.putExtra("image2", image2);
                intent.putExtra("image3", image3);

                if (numPhotos >= 4) {
                    intent.putExtra("image4", image4);
                }
                if (numPhotos >= 5) {
                    intent.putExtra("image5", image5);
                }
                if (numPhotos >= 6) {
                    intent.putExtra("image6", image6);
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

    }


    private void initViews() {
        Intent getData = getIntent();
        image1 = getData.getByteArrayExtra("image1");
        image2 = getData.getByteArrayExtra("image2");
        image3 = getData.getByteArrayExtra("image3");
        image4 = getData.getByteArrayExtra("image4");
        image5 = getData.getByteArrayExtra("image5");
        image6 = getData.getByteArrayExtra("image6");
        numPhotos = getData.getIntExtra("numPhotos",3);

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
}