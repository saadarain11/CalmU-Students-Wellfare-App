package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ChatActivity extends AppCompatActivity {

    private LinearLayout messagesContainer;
    private ScrollView chatScroll;
    private EditText inputMessage;
    private ImageView buttonSend;
    private TextView typingBubble;
    private AiChatClient aiChatClient;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private String userName = "";
    private boolean isWaitingForReply = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messagesContainer = findViewById(R.id.messages_container);
        chatScroll = findViewById(R.id.chat_scroll);
        inputMessage = findViewById(R.id.input_message);
        buttonSend = findViewById(R.id.button_send);
        aiChatClient = new AiChatClient();
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        DatabaseHelper.User user = databaseHelper.getUserByEmail(sessionManager.getEmail());
        if (user != null) {
            userName = user.name;
        }

        addMessage(getString(R.string.chat_initial_message), false);
        addMessage(getString(R.string.chat_initial_question), false);
        addMessage(getString(R.string.chat_sample_user), true);
        addMessage(getString(R.string.chat_sample_reply), false);
        addMessage(getString(R.string.chat_sample_followup), false);

        updateSendButton(false);
        inputMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSendButton(!TextUtils.isEmpty(s.toString().trim()));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        buttonSend.setOnClickListener(v -> sendMessage());
        findViewById(R.id.button_chat_settings).setOnClickListener(v ->
                startActivity(new Intent(ChatActivity.this, SettingsActivity.class)));

        findViewById(R.id.nav_today).setOnClickListener(v ->
                startActivity(new Intent(ChatActivity.this, TodayActivity.class)));
        showComingSoonOnClick(R.id.nav_wellness, getString(R.string.nav_wellness));
        showComingSoonOnClick(R.id.nav_today, getString(R.string.nav_today));
        findViewById(R.id.nav_wellness).setOnClickListener(v ->
                startActivity(new Intent(ChatActivity.this, WellnessActivity.class)));
        findViewById(R.id.nav_patterns).setOnClickListener(v ->
                startActivity(new Intent(ChatActivity.this, PatternsActivity.class)));
        findViewById(R.id.nav_center).setOnClickListener(v -> scrollToBottom());
        findViewById(R.id.nav_profile).setOnClickListener(v ->
                startActivity(new Intent(ChatActivity.this, ProfileActivity.class)));
    }

    private void sendMessage() {
        String message = inputMessage.getText() != null ? inputMessage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(message)) {
            return;
        }
        if (isWaitingForReply) {
            return;
        }

        addMessage(message, true);
        inputMessage.setText("");
        updateSendButton(false);
        hideKeyboard();
        showTypingBubble();
        isWaitingForReply = true;
        aiChatClient.send(userName, message, reply -> {
            removeTypingBubble();
            isWaitingForReply = false;
            addMessage(reply, false);
            updateSendButton(inputMessage.getText() != null
                    && !TextUtils.isEmpty(inputMessage.getText().toString().trim()));
        });
    }

    private void addMessage(String text, boolean fromUser) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(fromUser ? 16 : 18);
        bubble.setLineSpacing(0, 1.08f);
        bubble.setPadding(dp(16), dp(14), dp(16), dp(14));
        bubble.setBackgroundResource(fromUser ? R.drawable.bg_message_out : R.drawable.bg_message_in);
        bubble.setTextColor(fromUser ? 0xFFFFFFFF : 0xFF203B3B);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(10), 0, 0);
        params.gravity = fromUser ? Gravity.END : Gravity.START;
        bubble.setMaxWidth(getResources().getDisplayMetrics().widthPixels - dp(fromUser ? 110 : 70));
        messagesContainer.addView(bubble, params);
        scrollToBottom();
    }

    private void showComingSoonOnClick(int viewId, String label) {
        findViewById(viewId).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(ChatActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void showTypingBubble() {
        typingBubble = new TextView(this);
        typingBubble.setText("Aura is typing...");
        typingBubble.setTextSize(16);
        typingBubble.setTextColor(0xFF5D6B6B);
        typingBubble.setPadding(dp(16), dp(12), dp(16), dp(12));
        typingBubble.setBackgroundResource(R.drawable.bg_message_in);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(10), 0, 0);
        params.gravity = Gravity.START;
        messagesContainer.addView(typingBubble, params);
        scrollToBottom();
    }

    private void removeTypingBubble() {
        if (typingBubble != null) {
            messagesContainer.removeView(typingBubble);
            typingBubble = null;
        }
    }

    private void updateSendButton(boolean hasText) {
        if (buttonSend == null) {
            return;
        }
        boolean enabled = hasText && !isWaitingForReply;
        buttonSend.setEnabled(enabled);
        buttonSend.setAlpha(enabled ? 1f : 0.65f);
        buttonSend.setBackgroundResource(enabled
                ? R.drawable.bg_send_button
                : R.drawable.bg_send_button_disabled);
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(inputMessage.getWindowToken(), 0);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
