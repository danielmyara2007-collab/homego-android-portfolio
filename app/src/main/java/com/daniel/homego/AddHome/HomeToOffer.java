package com.daniel.homego.AddHome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.daniel.homego.R;

public class HomeToOffer extends AppCompatActivity {
    private String bedRooms, bathRooms, bed, guests, adress;
    private ImageButton back;
    private Button next;
    private com.google.android.material.chip.Chip wifi, tv, kitchen, washer, freeParking, airConditioning,
            coffeMaker, dryer, pool, bbq, hotTub, oda, elevator, view, poolTable, piano, exerciseEqp,
            outdooorShower, lakeAcces, beachAcces, bcf, religious, fireExtinguisher, smokeAlarm, contact, firstAid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_to_offer);

        back = findViewById(R.id.backToProfile);
        next = findViewById(R.id.next);

        wifi = findViewById(R.id.wifi);
        tv = findViewById(R.id.tv);
        kitchen = findViewById(R.id.kitchen);
        washer = findViewById(R.id.washer);
        freeParking = findViewById(R.id.freeParking);
        airConditioning = findViewById(R.id.airConditioning);
        coffeMaker = findViewById(R.id.coffeMaker);
        dryer = findViewById(R.id.dryer);
        pool = findViewById(R.id.pool);
        bbq = findViewById(R.id.bbq);
        hotTub = findViewById(R.id.hotTub);
        oda = findViewById(R.id.oda);
        elevator = findViewById(R.id.elevator);
        view = findViewById(R.id.view);
        poolTable = findViewById(R.id.poolTable);
        piano = findViewById(R.id.piano);
        exerciseEqp = findViewById(R.id.exerciseEqp);
        outdooorShower = findViewById(R.id.outdooorShower);
        lakeAcces = findViewById(R.id.lakeAcces);
        beachAcces = findViewById(R.id.beachAcces);
        bcf = findViewById(R.id.bcf);
        religious = findViewById(R.id.religious);
        fireExtinguisher = findViewById(R.id.fireExtinguisher);
        smokeAlarm = findViewById(R.id.smokeAlarm);
        contact = findViewById(R.id.contact);
        firstAid = findViewById(R.id.firstAid);

        initViews();

        back.setOnClickListener(v -> {
            Intent intent = new Intent(HomeToOffer.this, AddHome.class);
            startActivity(intent);
        });

        next.setOnClickListener(v -> {
            Intent intent = new Intent(HomeToOffer.this, HomePhotos.class);
            intent.putExtra("wifi", wifi.isChecked());
            intent.putExtra("tv", tv.isChecked());
            intent.putExtra("kitchen", kitchen.isChecked());
            intent.putExtra("washer", washer.isChecked());
            intent.putExtra("freeParking", freeParking.isChecked());
            intent.putExtra("airConditioning", airConditioning.isChecked());
            intent.putExtra("coffeMaker", coffeMaker.isChecked());
            intent.putExtra("dryer", dryer.isChecked());
            intent.putExtra("pool", pool.isChecked());
            intent.putExtra("bbq", bbq.isChecked());
            intent.putExtra("hotTub", hotTub.isChecked());
            intent.putExtra("oda", oda.isChecked());
            intent.putExtra("elevator", elevator.isChecked());
            intent.putExtra("view", view.isChecked());
            intent.putExtra("poolTable", poolTable.isChecked());
            intent.putExtra("piano", piano.isChecked());
            intent.putExtra("exerciseEqp", exerciseEqp.isChecked());
            intent.putExtra("outdooorShower", outdooorShower.isChecked());
            intent.putExtra("lakeAcces", lakeAcces.isChecked());
            intent.putExtra("beachAcces", beachAcces.isChecked());
            intent.putExtra("religious", religious.isChecked());
            intent.putExtra("fireExtinguisher", fireExtinguisher.isChecked());
            intent.putExtra("smokeAlarm", smokeAlarm.isChecked());
            intent.putExtra("contact", contact.isChecked());
            intent.putExtra("firstAid", firstAid.isChecked());
            intent.putExtra("bcf", bcf.isChecked());

            intent.putExtra("bedRooms",bedRooms);
            intent.putExtra("bathRooms",bathRooms);
            intent.putExtra("bed",bed);
            intent.putExtra("guests",guests);
            intent.putExtra("adress",adress);

            startActivity(intent);
        });
    }
    private void initViews() {
        Intent getData = getIntent();
        bedRooms = getData.getStringExtra("bedRooms");
        bathRooms = getData.getStringExtra("bathRooms");
        bed = getData.getStringExtra("bed");
        guests = getData.getStringExtra("guests");
        adress = getData.getStringExtra("adress");
    }
}