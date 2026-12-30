package com.daniel.homego.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.EditHouse;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.R;

import java.util.List;

public class HomeProfilAdapter extends RecyclerView.Adapter<HomeProfilAdapter.HomeProfileViewHolder> {
    private Context context;
    private List<Home> homeList;

    public HomeProfilAdapter(Context context, List<Home> homeList) {
        this.context = context;
        this.homeList = homeList;
    }

    @NonNull
    @Override
    public HomeProfilAdapter.HomeProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_house_profile, parent, false);
        return new HomeProfileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeProfilAdapter.HomeProfileViewHolder holder, int position) {
        Home home = homeList.get(position);
        holder.nameTextView.setText(home.getTitle());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditHouse.class);
            intent.putExtra("hId", home.gethId());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return homeList.size();
    }


    public static class HomeProfileViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;

        public HomeProfileViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.houseName);

        }
    }

}