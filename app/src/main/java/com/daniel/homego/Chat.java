package com.daniel.homego;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Adapters.ChatAdapter;
import com.daniel.homego.Firebase.ChatMessage;
import com.daniel.homego.Firebase.User;
import com.daniel.homego.Navigations.Messages;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class Chat extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList = new ArrayList<>();
    private EditText messageInput;
    private ImageButton sendButton, back, telephone;
    private DatabaseReference messagesRef;
    private String senderId, receiverId;
    private FirebaseUser currentUser;
    private TextView name;
    private ImageView profile_image;
    private DatabaseReference userRef;
    private User receiver;
    private androidx.cardview.widget.CardView profile;
    private ChildEventListener messageListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat);

        initViews();

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        senderId = currentUser.getUid();
        receiverId = getIntent().getStringExtra("receiverId");
        if (receiverId == null || receiverId.isEmpty()) {
            Toast.makeText(this, "No receiver ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("users").child(receiverId);
        userRef.get().addOnSuccessListener(snapshot -> {
            receiver = snapshot.getValue(User.class);
            if (receiver != null) {
                profile_image.setImageBitmap(convertByteArrayToBitmap(convertByteListToByteArray(convertIntegerListToByteList(receiver.getPhoto()))));
                name.setText(receiver.getUserName());
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatAdapter = new ChatAdapter(this, messageList, senderId);
        recyclerView.setAdapter(chatAdapter);

        messagesRef = FirebaseDatabase.getInstance().getReference("chats")
                .child(getConversationId(senderId, receiverId));

        listenForMessages();

        sendButton.setOnClickListener(v -> sendMessage());
        back.setOnClickListener(v -> startActivity(new Intent(this, Messages.class)));
        telephone.setOnClickListener(v -> {
            String phone = receiver.getPhone();
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            startActivity(intent);
        });
        profile.setOnClickListener(v -> {
            Intent intent = new Intent(this, HostPage.class);
            intent.putExtra("uId", receiverId);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.chatRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        back = findViewById(R.id.backToProfile);
        name = findViewById(R.id.name);
        profile_image = findViewById(R.id.profile_image);
        telephone = findViewById(R.id.telephone);
        profile = findViewById(R.id.profile);
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        ChatMessage msg = new ChatMessage(senderId, receiverId, text, System.currentTimeMillis());
        messagesRef.push().setValue(msg);
        messageInput.setText("");
    }

    private void listenForMessages() {
        messageListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                ChatMessage msg = snapshot.getValue(ChatMessage.class);
                if (msg != null) {
                    messageList.add(msg);
                    chatAdapter.notifyItemInserted(messageList.size() - 1);
                    recyclerView.scrollToPosition(messageList.size() - 1);
                }
            }
            @Override public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Chat.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
            }
        };

        messagesRef.addChildEventListener(messageListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messagesRef != null && messageListener != null) {
            messagesRef.removeEventListener(messageListener);
        }
    }

    private List<Byte> convertIntegerListToByteList(List<Integer> integerList) {
        List<Byte> byteList = new ArrayList<>();
        if (integerList == null) return byteList;
        for (Integer integer : integerList) byteList.add(integer.byteValue());
        return byteList;
    }

    private byte[] convertByteListToByteArray(List<Byte> byteList) {
        byte[] byteArray = new byte[byteList.size()];
        for (int i = 0; i < byteList.size(); i++) byteArray[i] = byteList.get(i);
        return byteArray;
    }

    public Bitmap convertByteArrayToBitmap(byte[] byteArray) {
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }

    private String getConversationId(String uid1, String uid2) {
        return uid1.compareTo(uid2) < 0 ? uid1 + "_" + uid2 : uid2 + "_" + uid1;
    }
}