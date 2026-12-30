package com.daniel.homego.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Chat;
import com.daniel.homego.Firebase.User;
import com.daniel.homego.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
public class MassagesAdapter extends RecyclerView.Adapter<MassagesAdapter.ViewHolder> {
    private Context context;
    private List<String> userIds;

    public MassagesAdapter(Context context, List<String> userIds) {
        this.context = context;
        this.userIds = userIds;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String userId = userIds.get(position);

        FirebaseDatabase.getInstance().getReference("users").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            User user = snapshot.getValue(User.class);
                            if (user != null) {
                                holder.nameTextView.setText(user.getUserName());

                                if (user.getPhoto() != null && !user.getPhoto().isEmpty()) {
                                    byte[] byteArray = convertByteListToByteArray(
                                            convertIntegerListToByteList(user.getPhoto()));
                                    holder.profile_image.setImageBitmap(convertByteArrayToBitmap(byteArray));
                                }
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, Chat.class);
            intent.putExtra("receiverId", userId);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return userIds.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        ImageView profile_image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.user);
            profile_image = itemView.findViewById(R.id.profile_image);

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
        public Bitmap convertByteArrayToBitmap(byte[] byteArray) {
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
        }
}