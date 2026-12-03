package com.example.tictactoe;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {

    private static final int EMPTY = 0, X = 1, O = 2;

    private static final int[][] WIN = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private static final int BG1 = Color.rgb(19, 19, 43);
    private static final int BG2 = Color.rgb(46, 26, 78);
    private static final int CELL_BG = Color.rgb(35, 35, 66);
    private static final int COLOR_X = Color.rgb(255, 183, 77);
    private static final int COLOR_O = Color.rgb(77, 208, 225);

    private final int[] board = new int[9];
    private final Button[] cells = new Button[9];
    private final Random rnd = new Random();
    private final Handler handler = new Handler();

    private SoundManager sound;
    private LinearLayout root;
    private TextView status;
    private TextView scoreText;
    private Button modeBtn;

    private int turn = X;
    private boolean gameOver = false;
    private boolean vsComputer = false;
    private int scoreX = 0, scoreO = 0, draws = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sound = new SoundManager();
        buildUI();
        newGame();
    }

    // ---------------------------------------------------------------- UI ---

    private void buildUI() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{BG1, BG2}));

        int pad = dp(20);
        root.setPadding(pad, dp(28), pad, pad);

        TextView title = new TextView(this);
        title.setText("TIC TAC TOE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        title.setLetterSpacing(0.12f);
        root.addView(title);

        status = new TextView(this);
        status.setTextColor(Color.rgb(220, 220, 240));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        root.addView(new Space(this), new LinearLayout.LayoutParams(-1, dp(14)));

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setRowCount(3);
        for (int i = 0; i < 9; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText("");
            b.setTextSize(38);
            b.setTypeface(null, Typeface.BOLD);
            b.setAllCaps(false);
            b.setGravity(Gravity.CENTER);
            styleCell(b, EMPTY);
            b.setOnClickListener(v -> onCellTap(idx));
            cells[i] = b;

            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.height = 0;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            p.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            p.setMargins(dp(6), dp(6), dp(6), dp(6));
            grid.addView(b, p);
        }
        grid.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(grid);

        scoreText = new TextView(this);
        scoreText.setTextColor(Color.rgb(210, 210, 235));
        scoreText.setTextSize(15);
        scoreText.setGravity(Gravity.CENTER);
        root.addView(scoreText, new LinearLayout.LayoutParams(-1, -2));

        root.addView(new Space(this), new LinearLayout.LayoutParams(-1, dp(14)));

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button newGameBtn = makeActionButton("NEW GAME", Color.rgb(102, 187, 106), v -> newGame());
        modeBtn = makeActionButton("1P vs CPU", Color.rgb(84, 110, 190), v -> toggleMode());

        btnRow.addView(newGameBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        btnRow.addView(new Space(this), new LinearLayout.LayoutParams(dp(12), 0));
        btnRow.addView(modeBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(btnRow, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private Button makeActionButton(String label, int bg, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(dp(22));
        gd.setColor(bg);
        b.setBackground(gd);
        b.setPadding(0, dp(12), 0, dp(12));
        b.setOnClickListener(l);
        return b;
    }

    private void styleCell(Button b, int val) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(dp(18));
        if (val == EMPTY) {
            gd.setColor(CELL_BG);
            gd.setStroke(dp(2), Color.rgb(95, 95, 140));
        } else if (val == X) {
            gd.setColor(Color.rgb(70, 53, 34));
            gd.setStroke(dp(3), COLOR_X);
        } else {
            gd.setColor(Color.rgb(30, 58, 62));
            gd.setStroke(dp(3), COLOR_O);
        }
        b.setBackground(gd);
    }

    // ------------------------------------------------------------- state ----

    private void toggleMode() {
        vsComputer = !vsComputer;
        modeBtn.setText(vsComputer ? "1P vs CPU" : "2P");
        newGame();
    }

    private void newGame() {
        for (int i = 0; i < 9; i++) board[i] = EMPTY;
        for (Button b : cells) {
            b.setText("");
            styleCell(b, EMPTY);
        }
        gameOver = false;
        turn = X;
        status.setText(vsComputer ? "You are X — tap to start"
                : "Player X goes first");
        updateScore();
    }

    private void onCellTap(int i) {
        if (gameOver || board[i] != EMPTY) {
            vibrate(30);
            return;
        }
        place(i, turn);
    }

    private void place(int i, int player) {
        board[i] = player;
        boolean isX = player == X;
        cells[i].setText(isX ? "X" : "O");
        cells[i].setTextColor(isX ? COLOR_X : COLOR_O);
        styleCell(cells[i], player);
        popIn(cells[i]);
        sound.playMove();
        vibrate(18);

        if (checkWin(player)) {
            endGame(player);
            return;
        }
        if (isFull()) {
            drawGame();
            return;
        }
        turn = isX ? O : X;
        updateStatus();
        if (vsComputer && turn == O) {
            handler.postDelayed(this::computerMove, 420);
        }
    }

    private void updateStatus() {
        if (vsComputer) {
            status.setText(turn == X ? "Your turn (X)" : "Opponent thinking…");
        } else {
            status.setText(turn == X ? "Player X's turn" : "Player O's turn");
        }
    }

    // ------------------------------------------------------------- AI -----

    private void computerMove() {
        if (gameOver) return;
        int best = findBestMove(O);
        int pick = (best != -1) ? best : randomFree();
        if (pick != -1) place(pick, O);
    }

    private int randomFree() {
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (board[i] == EMPTY) free.add(i);
        return free.isEmpty() ? -1 : free.get(rnd.nextInt(free.size()));
    }

    /** Win if possible, otherwise block the opponent, otherwise fall back. */
    private int findBestMove(int player) {
        for (int[] p : WIN) {
            int c = 0, e = -1;
            for (int pos : p) {
                if (board[pos] == player) c++;
                else if (board[pos] == EMPTY) e = pos;
            }
            if (c == 2 && e != -1) return e;
        }
        int opp = (player == X) ? O : X;
        for (int[] p : WIN) {
            int c = 0, e = -1;
            for (int pos : p) {
                if (board[pos] == opp) c++;
                else if (board[pos] == EMPTY) e = pos;
            }
            if (c == 2 && e != -1) return e;
        }
        if (board[4] == EMPTY) return 4;
        return -1;
    }

    // ------------------------------------------------------- game ends -----

    private boolean checkWin(int player) {
        for (int[] p : WIN) {
            if (board[p[0]] == player && board[p[1]] == player && board[p[2]] == player) {
                return true;
            }
        }
        return false;
    }

    private boolean isFull() {
        for (int v : board) if (v == EMPTY) return false;
        return true;
    }

    private void endGame(int player) {
        gameOver = true;
        int[] winIdx = null;
        for (int[] p : WIN) {
            if (board[p[0]] == player && board[p[1]] == player && board[p[2]] == player) {
                winIdx = p;
                break;
            }
        }
        boolean humanWon = !(vsComputer && player == O);
        if (player == X) scoreX++;
        else scoreO++;

        highlightWin(winIdx, player);

        if (humanWon) {
            sound.playWin();
            fireConfetti();
        } else {
            sound.playLose();
        }

        String winner = (player == X) ? "X" : "O";
        status.setText(winner + " wins! 🎉");
        vibrate(60);
        updateScore();
    }

    private void drawGame() {
        gameOver = true;
        draws++;
        sound.playDraw();
        status.setText("It's a draw 🤝");
        for (Button b : cells) pulse(b, Color.rgb(170, 170, 190));
        vibrate(40);
        updateScore();
    }

    private void highlightWin(int[] idx, int player) {
        int col = (player == X) ? COLOR_X : COLOR_O;
        for (int pos : idx) {
            final int p = pos;
            cells[p].postDelayed(() -> pulse(cells[p], col), 150);
        }
    }

    private void updateScore() {
        scoreText.setText("X " + scoreX + "   ·   " + draws + " draws   ·   O " + scoreO);
    }

    // ------------------------------------------------------- effects -------

    private void popIn(View v) {
        AnimationSet set = new AnimationSet(true);
        ScaleAnimation sc = new ScaleAnimation(0.2f, 1f, 0.2f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        sc.setDuration(260);
        sc.setInterpolator(new OvershootInterpolator(2.2f));
        AlphaAnimation al = new AlphaAnimation(0.2f, 1f);
        al.setDuration(260);
        set.addAnimation(sc);
        set.addAnimation(al);
        v.startAnimation(set);
    }

    private void pulse(Button b, int col) {
        AnimationSet set = new AnimationSet(true);
        ScaleAnimation sc = new ScaleAnimation(1f, 1.08f, 1f, 1.08f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        sc.setRepeatCount(3);
        sc.setRepeatMode(Animation.REVERSE);
        sc.setDuration(140);
        AlphaAnimation al = new AlphaAnimation(1f, 0.55f);
        al.setRepeatCount(3);
        al.setRepeatMode(Animation.REVERSE);
        al.setDuration(140);
        set.addAnimation(sc);
        set.addAnimation(al);
        set.setInterpolator(new DecelerateInterpolator());
        b.startAnimation(set);
        GradientDrawable gd = (GradientDrawable) b.getBackground();
        gd.setStroke(dp(5), col);
    }

    private void fireConfetti() {
        int[] colors = {
                Color.rgb(255, 183, 77), Color.rgb(77, 208, 225),
                Color.rgb(255, 138, 128), Color.rgb(174, 213, 129),
                Color.rgb(255, 213, 79)
        };
        int width = root.getWidth();
        for (int i = 0; i < 46; i++) {
            View dot = new View(this);
            int size = dp(6 + rnd.nextInt(8));
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(colors[rnd.nextInt(colors.length)]);
            dot.setBackground(gd);
            float fromX = rnd.nextFloat() * (width > 0 ? width : 1080);
            dot.setTranslationX(fromX);
            dot.setTranslationY(-size * 2f);
            dot.setRotation(rnd.nextInt(360));
            root.addView(dot, new LinearLayout.LayoutParams(size, size));

            long dur = 900 + rnd.nextInt(900);
            ObjectAnimator y = ObjectAnimator.ofFloat(dot, "translationY", root.getHeight() + size);
            y.setDuration(dur);
            y.setInterpolator(new AccelerateInterpolator());
            y.setStartDelay(60);
            y.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator a) {
                    ((ViewGroup) root).removeView(dot);
                }
            });
            ObjectAnimator r = ObjectAnimator.ofFloat(dot, "rotation",
                    dot.getRotation(), dot.getRotation() + 720);
            r.setDuration(dur);
            r.setStartDelay(60);
            ObjectAnimator a = ObjectAnimator.ofFloat(dot, "alpha", 1f, 0f);
            a.setDuration(1200 + rnd.nextInt(600));
            a.setStartDelay(60);

            y.start();
            r.start();
            a.start();
        }
    }

    private void vibrate(int ms) {
        try {
            Vibrator vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vib == null || !vib.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) {
                vib.vibrate(VibrationEffect.createOneShot(ms, 30));
            } else {
                vib.vibrate(ms);
            }
        } catch (Exception ignored) {
        }
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }
}
