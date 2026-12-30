package com.daniel.homego.Adapters;

import static com.daniel.homego.AddHome.HomeReview.bytesToMB;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Firebase.HomeRealtime.HomePhotos1;
import com.daniel.homego.Home.HomePage;
import com.daniel.homego.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.HomeViewHolder> {
    private Context context;
    private List<Home> homeList;
    private DatabaseReference databaseReferencePhoto1 = FirebaseDatabase.getInstance().getReference("homes photo1");

    public HomeAdapter(Context context, List<Home> homeList) {
        this.context = context;
        this.homeList = homeList;
    }

    @NonNull
    @Override
    public HomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_home, parent, false);
        return new HomeViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull HomeViewHolder holder, int position) {
        Home home = homeList.get(position);
        String hId = home.gethId();

        holder.nameTextView.setText(home.getTitle());
        holder.priceTextView.setText(
                String.format("%.2f", home.getWeekdayPrice()) + " / " +
                        String.format("%.2f", home.getWeekendPrice())
        );
        holder.locationTextView.setText(home.getAddress());

        databaseReferencePhoto1.child(hId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                HomePhotos1 photos = snapshot.getValue(HomePhotos1.class);
                if (photos != null && photos.getImage1() != null && !photos.getImage1().isEmpty()) {
                    List<Integer> imageList = photos.getImage1();

                    byte[] byteArray = convertByteListToByteArray(convertIntegerListToByteList(imageList));
                    Bitmap bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
                    holder.imageView.setImageBitmap(bitmap);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("HomeAdapter", "Failed to load photo1 for " + hId);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HomePage.class);
            intent.putExtra("hId", home.gethId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return homeList.size();
    }

    public static class HomeViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, priceTextView, locationTextView;
        ImageView imageView;

        public HomeViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            priceTextView = itemView.findViewById(R.id.textPrice);
            locationTextView = itemView.findViewById(R.id.textLocation);
            imageView = itemView.findViewById(R.id.imageHome);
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

        public static double getListSizeInMB(List<Integer> intList) {
            if (intList != null) {
                long totalSizeInBytes = 0;

                totalSizeInBytes += intList.size() * 8;

                totalSizeInBytes += intList.size() * 4;

                return bytesToMB(totalSizeInBytes);
            }
            return 0;
        }
}