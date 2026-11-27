package com.jk.ganeshrun;

import android.content.Context;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.os.Handler;
import java.util.Random;
import java.util.ArrayList;

public class GameView extends View {
    Paint p = new Paint(3);
    Handler handler = new Handler();
    Random random = new Random();

    int lane = 1;
    int score = 0;
    int coins = 0;
    int speed = 13;
    boolean gameOver = false;

    float playerY;
    float roadTop;
    float roadBottom;
    float screenW, screenH;

    ArrayList<float[]> obstacles = new ArrayList<>();
    ArrayList<float[]> coinList = new ArrayList<>();

    Runnable loop = new Runnable() {
        @Override
        public void run() {
            if (!gameOver) {
                updateGame();
                invalidate();
                handler.postDelayed(this, 30);
            }
        }
    };

    public GameView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    void updateGame() {
        score++;

        if (random.nextInt(35) == 0)
            obstacles.add(new float[]{random.nextInt(3), -100});

        if (random.nextInt(55) == 0)
            coinList.add(new float[]{random.nextInt(3), -100});

        float h = screenH;

        for (int i = obstacles.size() - 1; i >= 0; i--) {
            float[] o = obstacles.get(i);
            o[1] += speed;

            if ((int)o[0] == lane && o[1] > h - 270 && o[1] < h - 120) {
                gameOver = true;
            }

            if (o[1] > h + 100)
                obstacles.remove(i);
        }

        for (int i = coinList.size() - 1; i >= 0; i--) {
            float[] c = coinList.get(i);
            c[1] += speed;

            if ((int)c[0] == lane && c[1] > h - 270 && c[1] < h - 120) {
                coins++;
                coinList.remove(i);
            } else if (c[1] > h + 100) {
                coinList.remove(i);
            }
        }

        if (score % 500 == 0 && speed < 25)
            speed++;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        screenW = getWidth();
        screenH = getHeight();
        roadTop = 0;
        roadBottom = screenH;

        canvas.drawColor(Color.rgb(20, 12, 35));

        p.setColor(Color.rgb(75, 45, 25));
        canvas.drawRect(screenW * .12f, 0, screenW * .88f,
                screenH, p);

        p.setColor(Color.rgb(230, 175, 65));
        p.setStrokeWidth(5);

        for (int i = 1; i <= 2; i++) {
            float x = screenW * (.12f + .76f * i / 3f);
            canvas.drawLine(x, 0, x, screenH, p);
        }

        p.setTextSize(42);
        p.setColor(Color.WHITE);
        canvas.drawText("SCORE: " + score, 25, 55, p);
        canvas.drawText("COINS: " + coins, 25, 105, p);

        for (float[] o : obstacles) {
            float x = screenW * (.12f + .76f * (o[0] + .5f) / 3f);
            p.setColor(Color.rgb(180, 45, 35));
            canvas.drawRoundRect(x - 38, o[1], x + 38,
                    o[1] + 75, 15, 15, p);
            p.setColor(Color.WHITE);
            p.setTextSize(35);
            canvas.drawText("!", x - 9, o[1] + 52, p);
        }

        for (float[] c : coinList) {
            float x = screenW * (.12f + .76f * (c[0] + .5f) / 3f);
            p.setColor(Color.YELLOW);
            canvas.drawCircle(x, c[1], 22, p);
        }

        float px = screenW * (.12f + .76f * (lane + .5f) / 3f);
        playerY = screenH - 190;

        p.setColor(Color.rgb(255, 180, 35));
        canvas.drawCircle(px, playerY, 48, p);

        p.setColor(Color.BLACK);
        p.setTextSize(52);
        canvas.drawText("ॐ", px - 27, playerY + 18, p);

        p.setTextSize(28);
        p.setColor(Color.WHITE);
        canvas.drawText("MAHAKAAL CHASE", screenW / 2 - 135, 155, p);

        if (gameOver) {
            p.setColor(Color.argb(210, 0, 0, 0));
            canvas.drawRect(0, 0, screenW, screenH, p);

            p.setColor(Color.YELLOW);
            p.setTextSize(58);
            canvas.drawText("GAME OVER", screenW / 2 - 165,
                    screenH / 2, p);

            p.setColor(Color.WHITE);
            p.setTextSize(35);
            canvas.drawText("Score: " + score, screenW / 2 - 80,
                    screenH / 2 + 65, p);
            canvas.drawText("Tap to Restart", screenW / 2 - 115,
                    screenH / 2 + 130, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();

            if (gameOver) {
                score = 0;
                coins = 0;
                speed = 13;
                lane = 1;
                obstacles.clear();
                coinList.clear();
                gameOver = false;
                handler.post(loop);
            } else if (x < screenW / 2) {
                lane = Math.max(0, lane - 1);
            } else {
                lane = Math.min(2, lane + 1);
            }

            invalidate();
            return true;
        }
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(loop);
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(loop);
        super.onDetachedFromWindow();
    }
}
