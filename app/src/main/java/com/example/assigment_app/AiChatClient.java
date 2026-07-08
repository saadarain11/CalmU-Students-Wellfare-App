package com.example.assigment_app;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiChatClient {

    public interface Callback {
        void onReply(String reply);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void send(String userName, String userMessage, Callback callback) {
        executor.execute(() -> {
            String reply;
            try {
                reply = requestPollinationsReply(userName, userMessage);
            } catch (Exception e) {
                reply = createFallbackReply(userMessage);
            }

            String finalReply = reply;
            mainHandler.post(() -> callback.onReply(finalReply));
        });
    }

    private String requestPollinationsReply(String userName, String userMessage) throws Exception {
        String name = TextUtils.isEmpty(userName) ? "the user" : userName;
        String prompt = "You are Aura, CalmU's mental wellness AI companion. "
                + "You are warm, emotionally intelligent, and concise. "
                + "Do not claim to be a therapist. Do not diagnose. "
                + "Reply in 2 to 4 short sentences. "
                + "Validate the feeling, ask one thoughtful next question, and give one gentle grounding step only if useful. "
                + "If the user mentions self-harm or immediate danger, tell them to contact local emergency support now. "
                + "User name: " + name + ". User message: " + userMessage;
        String encoded = URLEncoder.encode(prompt, StandardCharsets.UTF_8.name());
        URL url = new URL("https://text.pollinations.ai/" + encoded);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);

        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                connection.getInputStream(),
                StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        if (connection.getResponseCode() >= 400) {
            throw new IllegalStateException(response.toString());
        }

        String text = response.toString().trim();
        if (!TextUtils.isEmpty(text)) {
            return text;
        }
        throw new IllegalStateException("Empty AI response");
    }

    private String createFallbackReply(String message) {
        String lower = message.toLowerCase(Locale.US);
        if (lower.contains("suicide") || lower.contains("kill myself") || lower.contains("self harm")) {
            return "I am really sorry you are feeling this much pain. If you might hurt yourself, please contact emergency services or a crisis line right now, and stay near someone you trust if you can.";
        }
        if (lower.contains("panic") || lower.contains("anxious") || lower.contains("anxiety")) {
            return "That sounds intense, and it makes sense that your body feels on alert. Try naming five things you can see, then take one slow exhale. What was happening right before the panic rose?";
        }
        if (lower.contains("sad") || lower.contains("lonely") || lower.contains("empty")) {
            return "I hear a lot of heaviness in that. You do not have to solve all of it at once. What would feel slightly less lonely in the next ten minutes?";
        }
        if (lower.contains("angry") || lower.contains("mad") || lower.contains("frustrated")) {
            return "That frustration sounds like it has been building. Before reacting, give it a little space: what boundary or need is underneath it?";
        }
        if (lower.contains("tired") || lower.contains("sleep")) {
            return "Your system may be asking for recovery, not more pressure. What is one thing you can reduce tonight so rest has a better chance?";
        }
        return "I am with you. That sounds like something worth slowing down around. What part of it feels loudest right now?";
    }
}
