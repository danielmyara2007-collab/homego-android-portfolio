package com.daniel.homego.Navigations;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.MassagesAdapter;
import com.daniel.homego.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Messages extends AppCompatActivity {


    private RecyclerView recyclerView;
    private LinearLayout noMessagesLayout;
    private MassagesAdapter adapter;
    private List<String> conversationUserIds = new ArrayList<>();
    private DatabaseReference chatsRef;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        recyclerView = findViewById(R.id.recyclerView);
        noMessagesLayout = findViewById(R.id.notBook);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        currentUserId = currentUser.getUid();
        chatsRef = FirebaseDatabase.getInstance().getReference("chats");

        loadConversations();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.messages);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.explore) {
                startActivity(new Intent(Messages.this, Explore.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.profile) {
                startActivity(new Intent(Messages.this, Profile.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.trips) {
                startActivity(new Intent(Messages.this, Trips.class));
                finish();
                return true;
            }
            else if (item.getItemId() == R.id.wishlist) {
                startActivity(new Intent(Messages.this, Wishlist.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadConversations() {
        chatsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                conversationUserIds.clear();
                for (DataSnapshot convoSnap : snapshot.getChildren()) {
                    String convoKey = convoSnap.getKey();
                    if (convoKey != null && convoKey.contains(currentUserId)) {
                        String[] ids = convoKey.split("_");
                        String otherId = ids[0].equals(currentUserId) ? ids[1] : ids[0];
                        if (!conversationUserIds.contains(otherId)) {
                            conversationUserIds.add(otherId);
                        }
                    }
                }

                if (conversationUserIds.isEmpty()) {
                    noMessagesLayout.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    noMessagesLayout.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    adapter = new MassagesAdapter(Messages.this, conversationUserIds);
                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Messages.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
            }
        });
    }
}