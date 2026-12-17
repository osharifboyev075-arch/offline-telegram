package uz.offlinetelegram.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.*;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText input;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("offline_chat", MODE_PRIVATE);
        buildScreen();
        loadMessages();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(239, 244, 248));

        TextView header = new TextView(this);
        header.setText("✈  Offline Telegram\n     Internetsiz mahalliy chat");
        header.setTextColor(Color.WHITE);
        header.setTextSize(20);
        header.setPadding(20, 22, 16, 20);
        header.setBackgroundColor(Color.rgb(35, 115, 190));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(12, 12, 12, 12);
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout composer = new LinearLayout(this);
        composer.setPadding(8, 8, 8, 8);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setBackgroundColor(Color.WHITE);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Xabar yozing...");
        composer.addView(input, new LinearLayout.LayoutParams(0, -2, 1));

        Button send = new Button(this);
        send.setText("Yuborish");
        send.setOnClickListener(v -> sendMessage());
        composer.addView(send);
        root.addView(composer);
        setContentView(root);
    }

    private void sendMessage() {
        String value = input.getText().toString().trim();
        if (value.isEmpty()) return;
        addBubble("Men: " + value, true);
        String old = prefs.getString("history", "");
        prefs.edit().putString("history", old + value.replace("\n", " ") + "\n").apply();
        input.setText("");
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    private void loadMessages() {
        String history = prefs.getString("history", "");
        for (String line : history.split("\n")) {
            if (!line.trim().isEmpty()) addBubble("Men: " + line, true);
        }
        if (history.isEmpty()) {
            addBubble("Xush kelibsiz! Bu hozircha bitta telefonda ishlaydigan mahalliy chat. Xabarlar telefoningizda saqlanadi.", false);
        }
    }

    private void addBubble(String text, boolean mine) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(16);
        bubble.setTextColor(Color.rgb(30, 40, 50));
        bubble.setPadding(14, 10, 14, 10);
        bubble.setBackgroundColor(mine ? Color.rgb(207, 235, 255) : Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                mine ? (int)(getResources().getDisplayMetrics().widthPixels * .82) : -1, -2);
        lp.setMargins(0, 5, 0, 5);
        lp.gravity = mine ? Gravity.RIGHT : Gravity.LEFT;
        messages.addView(bubble, lp);
    }
}
