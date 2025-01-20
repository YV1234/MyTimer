package com.example.mytimer;
import java.util.*;
public class Scramble {
    ScrambleListener scrambleListener;
    public void setScrambleListener(ScrambleListener scrambleListener) {
        this.scrambleListener = scrambleListener;
    }
    public void generate() {
        Thread generator = new Thread(()-> {
            int amtMoves = 1;
            String move;
            String lastMove = "";
            Random random = new Random();
            String scramble = "";
            String[] moves = {"R", "F", "U"};
            String[] modifiers = {"", "'", "2"};
            move = moves[random.nextInt(moves.length)] + modifiers[random.nextInt(modifiers.length)];
            lastMove = move;
            scramble = move + " ";

            while (amtMoves != 11) {
                move = moves[random.nextInt(moves.length)] + modifiers[random.nextInt(modifiers.length)];
                if(lastMove.charAt(0) == (move.charAt(0))) {
                    continue;
                }
                lastMove = move;
                scramble += move + " ";
                amtMoves += 1;
            }

            if(scrambleListener != null) {
                scrambleListener.onGenScramble(scramble);
            }


        });generator.start();
    }

    public void checkScram(String scramble) {
        //Update later
    }
}
