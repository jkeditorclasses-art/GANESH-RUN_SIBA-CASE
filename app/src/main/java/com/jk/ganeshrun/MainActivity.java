package com.jk.ganeshrun;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    boolean soundOn = true;
    Handler handler = new Handler();

    int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        return bg;
    }

    Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(shape(Color.rgb(190, 105, 15), 18));
        return b;
    }

    void showGif(String file) {
        WebView web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(false);
        settings.setAllowFileAccess(true);

        String html =
            "<html><head><meta name='viewport' content='width=device-width, initial-scale=1'>" +
            "<style>html,body{margin:0;width:100%;height:100%;background:black;" +
            "display:flex;align-items:center;justify-content:center;overflow:hidden;}" +
            "img{width:100%;height:100%;object-fit:contain;}</style></head>" +
            "<body><img src='" + file + "'></body></html>";

        setContentView(web);
        web.loadDataWithBaseURL(
            "file:///android_asset/",
            html,
            "text/html",
            "UTF-8",
            null
        );
    }

    void startSplash() {
        showGif("game_logo.gif");

        handler.postDelayed(() -> {
            showGif("made_by_jk.gif");

            handler.postDelayed(() -> {
                showHome();
            }, 2500);

        }, 3000);
    }

    void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(25), dp(25), dp(25), dp(25));

        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{
                Color.rgb(35, 12, 5),
                Color.rgb(95, 38, 8),
                Color.BLACK
            }
        );
        root.setBackground(background);

        TextView symbol = new TextView(this);
        symbol.setText("ॐ");
        symbol.setTextColor(Color.rgb(255, 190, 55));
        symbol.setTextSize(65);
        symbol.setGravity(Gravity.CENTER);
        root.addView(symbol);

        TextView title = new TextView(this);
        title.setText("GANESH RUN");
        title.setTextColor(Color.rgb(255, 195, 65));
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("MAHAKAAL CHASE");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(19);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(5), 0, dp(25));
        root.addView(subtitle);

        Button play = makeButton("▶  PLAY");
        root.addView(play, new LinearLayout.LayoutParams(-1, dp(58)));

        Button levels = makeButton("LEVELS");
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, dp(55));
        lp.topMargin = dp(15);
        root.addView(levels, lp);

        Button sound = makeButton("♫  SOUND: ON");
        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(-1, dp(55));
        sp.topMargin = dp(15);
        root.addView(sound, sp);

        TextView footer = new TextView(this);
        footer.setText("MADE BY JK\nA JK GAME PRODUCTION");
        footer.setTextColor(Color.LTGRAY);
        footer.setTextSize(13);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(35), 0, 0);
        root.addView(footer);

        play.setOnClickListener(v ->
            Toast.makeText(this, "Game Coming Soon!", Toast.LENGTH_SHORT).show()
        );

        levels.setOnClickListener(v ->
            Toast.makeText(this, "Levels Coming Soon!", Toast.LENGTH_SHORT).show()
        );

        sound.setOnClickListener(v -> {
            soundOn = !soundOn;
            sound.setText(soundOn ? "♫  SOUND: ON" : "♫  SOUND: OFF");
        });

        setContentView(root);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        startSplash();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
