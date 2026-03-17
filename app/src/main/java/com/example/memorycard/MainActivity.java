package com.example.memorycard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    GridLayout gridLayout;
    TextView tvMoves;
    Button btnRestart;

    int moves = 0;
    int matchedPairs = 0;

    ArrayList<Integer> cards = new ArrayList<>();

    ImageView firstCard, secondCard;
    int firstPos = -1, secondPos = -1;

    boolean isBusy = false;

    int[] images = {
            R.drawable.img,
            R.drawable.img_1,
            R.drawable.img_2,
            R.drawable.img_3,
            R.drawable.img_4,
            R.drawable.img_5,
            R.drawable.img_6,
            R.drawable.img_7,
            R.drawable.img_8
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridLayout = findViewById(R.id.gridLayout);
        tvMoves = findViewById(R.id.tvMoves);
        btnRestart = findViewById(R.id.btnRestart);

        btnRestart.setOnClickListener(v -> restartGame());

        setupGame();
    }

    private void restartGame() {
        moves = 0;
        matchedPairs = 0;
        tvMoves.setText("Moves: 0");
        setupGame();
    }

    private void setupGame() {
        cards.clear();
        gridLayout.removeAllViews();

        firstCard = null;
        secondCard = null;

        // Create pairs
        for (int img : images) {
            cards.add(img);
            cards.add(img);
        }

        Collections.shuffle(cards);

        for (int i = 0; i < cards.size(); i++) {

            ImageView card = new ImageView(this);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);

            card.setLayoutParams(params);
            card.setScaleType(ImageView.ScaleType.CENTER_CROP);
            card.setImageResource(R.drawable.card_back);

            int position = i;

            card.setOnClickListener(v -> onCardClicked(card, position));

            gridLayout.addView(card);
        }
    }

    private void onCardClicked(ImageView card, int position) {

        if (isBusy || card == firstCard || !card.isEnabled())
            return;

        // Flip animation
        card.animate().rotationY(180).setDuration(200).start();

        card.setImageResource(cards.get(position));

        if (firstCard == null) {
            firstCard = card;
            firstPos = position;
        } else {
            secondCard = card;
            secondPos = position;

            moves++;
            tvMoves.setText("Moves: " + moves);

            checkMatch();
        }
    }

    private void checkMatch() {
        isBusy = true;

        new Handler().postDelayed(() -> {

            if (cards.get(firstPos).equals(cards.get(secondPos))) {

                // Match → fade effect
                firstCard.setAlpha(0.3f);
                secondCard.setAlpha(0.3f);

                firstCard.setEnabled(false);
                secondCard.setEnabled(false);

                matchedPairs++;

                if (matchedPairs == images.length) {
                    showWinDialog();
                }

            } else {
                // Flip back
                firstCard.setImageResource(R.drawable.card_back);
                secondCard.setImageResource(R.drawable.card_back);
            }

            firstCard = null;
            secondCard = null;
            isBusy = false;

        }, 700);
    }

    private void showWinDialog() {
        new AlertDialog.Builder(this)
                .setTitle("🎉 You Win!")
                .setMessage("Completed in " + moves + " moves")
                .setCancelable(false)
                .setPositiveButton("Play Again", (dialog, which) -> restartGame())
                .show();
    }
}