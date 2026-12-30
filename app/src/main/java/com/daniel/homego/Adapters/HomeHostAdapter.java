package com.daniel.homego.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.Home.HomePage;
import com.daniel.homego.R;

import java.util.List;

public class HomeHostAdapter extends RecyclerView.Adapter<HomeHostAdapter.HomeReserveViewHolder> {

    private Context context;
    private List<Home> homeList;

    public HomeHostAdapter(Context context, List<Home> homeList) {
        this.context = context;
        this.homeList = homeList;
    }

    @NonNull
    @Override
    public HomeReserveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_home_resevertion, parent, false);
        return new HomeReserveViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeReserveViewHolder holder, int position) {
        Home home = homeList.get(position);

        holder.nameTextView.setText(home.getTitle());
        holder.locationTextView.setText(home.getAddress());
        holder.price.setText(home.getWeekdayPrice() +"/"+ home.getWeekendPrice());
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HomePage.class);
            intent.putExtra("hId", home.gethId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return homeList != null ? homeList.size() : 0;
    }

    public static class HomeReserveViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, locationTextView, price;

        public HomeReserveViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            locationTextView = itemView.findViewById(R.id.textLocation);
            price = itemView.findViewById(R.id.textPrice);
        }
    }
}