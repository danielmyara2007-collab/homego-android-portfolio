package com.daniel.homego.portfolio;

import com.daniel.homego.Firebase.ChatMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** In-memory two-party simulation. No network, inbox, or push notifications. */
final class DemoConversation {
    private final List<ChatMessage> messages = new ArrayList<>();

    List<ChatMessage> messages() {
        return Collections.unmodifiableList(messages);
    }

    List<ChatMessage> send(String input) {
        String text = input.trim();
        if (text.isEmpty()) return Collections.emptyList();
        long now = System.currentTimeMillis();
        ChatMessage sent = new ChatMessage("demo-guest", "demo-host", text, now);
        ChatMessage reply = new ChatMessage("demo-host", "demo-guest",
                "Demo host: thanks for your message!", now);
        List<ChatMessage> added = Arrays.asList(sent, reply);
        messages.addAll(added);
        return added;
    }
}
