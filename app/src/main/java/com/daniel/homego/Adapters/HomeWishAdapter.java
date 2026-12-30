package com.daniel.homego.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Home.HomePage;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class HomeWishAdapter extends RecyclerView.Adapter<HomeWishAdapter.HomeWishViewHolder> {
    private Context context;
    private List<Home> homeList;
    private List<String> wishlist;

    public HomeWishAdapter(Context context, List<Home> homeList, List<String> wishlist) {
        this.context = context;
        this.homeList = homeList;
        this.wishlist = wishlist;
    }

    @NonNull
    @Override
    public HomeWishViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_home_resevertion, parent, false);
        return new HomeWishViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeWishViewHolder holder, int position) {
        Home home = homeList.get(position);

        if (!wishlist.contains(home.gethId())) {
            holder.itemView.setVisibility(View.GONE);
            holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
            return;
        }

        holder.nameTextView.setText(home.getTitle());
        holder.locationTextView.setText(home.getAddress());

        double weekdayPrice = home.getWeekdayPrice();
        double weekendPrice = home.getWeekendPrice();

        holder.priceTextView.setText(
                String.format("%.2f", home.getWeekdayPrice()) + " / " +
                String.format("%.2f", home.getWeekendPrice()));
        holder.dateTextView.setText("Saved to your wishlist");
        holder.restTextView.setText("Remove");
        holder.restTextView.setTextColor(Color.RED);
        holder.restTextView.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove from Wishlist")
                    .setMessage("Are you sure you want to remove this house from your wishlist?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();
                            DatabaseReference wishlistRef = FirebaseDatabase.getInstance()
                                    .getReference("users").child(userId).child("wishlist");

                            wishlistRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                                        String value = itemSnapshot.getValue(String.class);
                                        if (value != null && value.equals(home.gethId())) {
                                            itemSnapshot.getRef().removeValue()
                                                    .addOnSuccessListener(aVoid ->
                                                            Toast.makeText(context, "Removed from wishlist", Toast.LENGTH_SHORT).show())
                                                    .addOnFailureListener(e ->
                                                            Toast.makeText(context, "Failed to remove", Toast.LENGTH_SHORT).show());
                                            break;
                                        }
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    Toast.makeText(context, "Failed to access wishlist", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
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

    public static class HomeWishViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, priceTextView, locationTextView, dateTextView, restTextView;

        public HomeWishViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            priceTextView = itemView.findViewById(R.id.textPrice);
            locationTextView = itemView.findViewById(R.id.textLocation);
            dateTextView = itemView.findViewById(R.id.textDate);
            restTextView = itemView.findViewById(R.id.textDateRest);
        }
    }
}