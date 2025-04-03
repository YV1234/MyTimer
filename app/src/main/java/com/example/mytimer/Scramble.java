package com.example.mytimer;

import android.util.Log;

import java.util.*;
public class Scramble {
    ScrambleListener scrambleListener;
    char[] faceU1;
    char[] faceU2;
    char[] faceU3;
    char[] faceR1;
    char[] faceR2;
    char[] faceR3;
    char[] faceF1;
    char[] faceF2;
    char[] faceF3;

    public void setScrambleListener(ScrambleListener scrambleListener) {
        this.scrambleListener = scrambleListener;
    }
    public void generate(String existingScramble) {
        Thread generator = new Thread(()-> {
            int amtMoves = 1;
            int amt = 1;
            String move;
            String lastMove;
            Random random = new Random();
            String scramble;
            String[] moves = {"R", "F", "U"};
            String[] scramMoves = new String[11];
            String[] modifiers = {"", "'", "2"};
            boolean isExist = existingScramble.equals("no");


            move = moves[random.nextInt(moves.length)] + modifiers[random.nextInt(modifiers.length)];
            lastMove = move;
            scramble = move + " ";
            scramMoves[0] = move;

            while (amtMoves != 11) {
                if(!isExist) {
                    break;
                }
                move = moves[random.nextInt(moves.length)] + modifiers[random.nextInt(modifiers.length)];
                if(lastMove.charAt(0) == (move.charAt(0))) {
                    continue;
                }
                lastMove = move;
                scramble += move;
                if(amtMoves != 10) {
                    scramble += " ";
                }
                scramMoves[amtMoves] = move;
                amtMoves += 1;
            }

            if (!isExist) {
                String[] existingMoves = existingScramble.split(" "); // Split into moves
                for (int i = 0; i < existingMoves.length && i < scramMoves.length; i++) {
                    scramMoves[i] = existingMoves[i];
                }
                scramble = existingScramble;
            }

            this.faceU1 = new char[]{'W', 'W', 'W', 'W'};
            this.faceF1 = new char[]{'G', 'G', 'G', 'G'};
            this.faceR1 = new char[]{'R', 'R', 'R', 'R'};
            this.faceU2 = new char[]{'G', 'O', 'B', 'R'};
            this.faceF2 = new char[]{'W', 'R', 'Y', 'O'};
            this.faceR2 = new char[]{'W', 'B', 'Y', 'G'};
            this.faceU3 = new char[]{'G', 'O', 'B', 'R'};
            this.faceF3 = new char[]{'W', 'R', 'Y', 'O'};
            this.faceR3 = new char[]{'W', 'B', 'Y', 'G'};

            for(int i = 0; i < scramMoves.length; i++) {
                if(scramMoves[i].contains("'")) {
                    amt = 3;
                } else if(scramMoves[i].contains("2")) {
                    amt = 2;
                } else {
                    amt = 1;
                }


                for(int j = 0; j < amt ; j++) {
                    if (scramMoves[i].contains("U")) {
                        moveU();
                    } else if (scramMoves[i].contains("R")) {
                        moveR();
                    } else {
                        moveF();
                    }
                }
            }

            if(scrambleListener != null && isExist) {
                scrambleListener.onGenScramble(scramble);
            }


        });generator.start();
    }

    public void moveU() {

        char backup1 = faceU1[3];
        char backup2 = faceU2[3];
        char backup3 = faceU3[3];
        for(int i = 3; i > 0; i--) {
            faceU1[i] = faceU1[i-1];
            faceU2[i] = faceU2[i-1];
            faceU3[i] = faceU3[i-1];
        }

        faceU1[0] = backup1;
        faceU2[0] = backup2;
        faceU3[0] = backup3;

        faceF1[0] = faceU2[0];
        faceF1[3] = faceU3[0];
        faceF2[3] = faceU2[1];
        faceF3[1] = faceU3[3];
        faceF2[0] = faceU1[0];
        faceF3[0] = faceU1[1];

        faceR2[0] = faceU1[0];
        faceR3[3] = faceU2[0];
        faceR1[0] = faceU3[3];
        faceR1[1] = faceU2[3];
        faceR2[1] = faceU3[2];
        faceR3[0] = faceU1[3];
    }

    public void moveR() {

        char backup1 = faceR1[3];
        char backup2 = faceR2[3];
        char backup3 = faceR3[3];
        for(int i = 3; i > 0; i--) {
            faceR1[i] = faceR1[i-1];
            faceR2[i] = faceR2[i-1];
            faceR3[i] = faceR3[i-1];
        }

        faceR1[0] = backup1;
        faceR2[0] = backup2;
        faceR3[0] = backup3;

        faceU1[0] = faceR2[0];
        faceU1[3] = faceR3[0];
        faceU2[3] = faceR1[1];
        faceU2[0] = faceR3[3];
        faceU3[3] = faceR1[0];
        faceU3[2] = faceR2[1];

        faceF2[1] = faceR1[3];
        faceF3[2] = faceR3[2];
        faceF1[0] = faceR3[3];
        faceF1[1] = faceR2[3];
        faceF2[0] = faceR2[0];
        faceF3[1] = faceR1[0];
    }

    public void moveF() {

        char backup1 = faceF1[3];
        char backup2 = faceF2[3];
        char backup3 = faceF3[3];
        for(int i = 3; i > 0; i--) {
            faceF1[i] = faceF1[i-1];
            faceF2[i] = faceF2[i-1];
            faceF3[i] = faceF3[i-1];
        }

        faceF1[0] = backup1;
        faceF2[0] = backup2;
        faceF3[0] = backup3;

        faceU1[0] = faceF2[0];
        faceU1[1] = faceF3[0];
        faceU2[1] = faceF2[3];
        faceU2[0] = faceF1[0];
        faceU3[0] = faceF1[3];
        faceU3[3] = faceF3[1];

        faceR2[0] = faceF2[0];
        faceR3[3] = faceF1[0];
        faceR1[0] = faceF3[1];
        faceR1[3] = faceF2[1];
        faceR2[3] = faceF1[1];
        faceR3[2] = faceF3[2];
    }

    public void checkScram(String scramble) {
        //Update later
    }
}
