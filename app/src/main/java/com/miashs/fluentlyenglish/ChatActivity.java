package com.miashs.fluentlyenglish;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.adapters.ChatAdapter;
import com.miashs.fluentlyenglish.models.ChatMessage;
import com.miashs.fluentlyenglish.utils.ChatbotHelper;

import java.util.ArrayList;

public class ChatActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnSend;
    private ProgressBar progressBar;
    private RecyclerView recyclerChat;

    private ArrayList<ChatMessage> messages;
    private ChatAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        etMessage = findViewById(R.id.etChatMessage);
        btnSend = findViewById(R.id.btnSendMessage);
        progressBar = findViewById(R.id.chatProgress);
        recyclerChat = findViewById(R.id.recyclerChat);

        messages = new ArrayList<>();
        adapter = new ChatAdapter(messages);

        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(adapter);

        messages.add(new ChatMessage(
                "Hello! I'm Fluent AI. How can I help you learn English today?",
                false
        ));

        adapter.notifyItemInserted(messages.size() - 1);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {

        String text = etMessage.getText().toString().trim();

        if (text.isEmpty()) {
            return;
        }

        messages.add(new ChatMessage(text, true));
        adapter.notifyItemInserted(messages.size() - 1);
        recyclerChat.scrollToPosition(messages.size() - 1);

        etMessage.setText("");
        btnSend.setEnabled(false);
        progressBar.setVisibility(ProgressBar.VISIBLE);

        ChatbotHelper.sendMessage(text, new ChatbotHelper.ChatCallback() {

            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    btnSend.setEnabled(true);

                    messages.add(new ChatMessage(response, false));
                    adapter.notifyItemInserted(messages.size() - 1);
                    recyclerChat.scrollToPosition(messages.size() - 1);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    btnSend.setEnabled(true);

                    Toast.makeText(
                            ChatActivity.this,
                            error,
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }
}