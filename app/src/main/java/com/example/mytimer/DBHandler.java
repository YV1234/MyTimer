package com.example.mytimer;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import java.util.ArrayList;

public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "timeList";

    // below int is our database version
    private static final int DB_VERSION = 1;

    // below variable is for our table name.
    private static final String TABLE_NAME = "solves";

    // below variable id for our course duration column.
    private static final String ID_COL = "id";
    private static final String DATE_COL = "date";
    private static final String COMMENT_COL = "comment";
    private static final String SESSION_COL = "session";
    // below variable is for our course name column
    private static final String SCR_COL = "scramble";

    // below variable is for our id column.
    private static final String TIME_COL = "time";

    private static final String PLUS2_COL = "plus";
    private static final String DNF_COL = "dnf";

    // creating a constructor for our database handler.
    private float biggest;
    private float smallest;
    private Context contextS;
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.contextS = context;
    }

    // below method is for creating a database by running a sqlite query
    @Override
    public void onCreate(SQLiteDatabase db) {
        // on below line we are creating 
        // an sqlite query and we are 
        // setting our column names
        // along with their data types.
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                +  ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + SCR_COL + " TEXT, "
                + TIME_COL + " TEXT, "
                + DNF_COL + " INTEGER, "
                + PLUS2_COL + " INTEGER, "
                + SESSION_COL + " TEXT, "
                + COMMENT_COL + " TEXT DEFAULT '', "
                + DATE_COL + " TEXT DEFAULT (datetime('now','localtime'))) ";

        // at last we are calling a exec sql 
        // method to execute above sql query
        db.execSQL(query);
    }

    // this method is use to add new course to our sqlite database.
    public void addSolve(String scramble, String time, Boolean isDnf, Boolean isPlus, Context context) {
        int dnf;
        int plus;
        SharedPreferences prefs = context.getSharedPreferences("app_preferences", MODE_PRIVATE);
        SQLiteDatabase db = this.getWritableDatabase();


        ContentValues values = new ContentValues();

        String session = prefs.getString("session", "Normal");

        if(isDnf){
            dnf = 1;
        } else {
            dnf = 0;
        }

        if(isPlus) {
            plus = 1;
        } else {
            plus = 0;
        }
        // on below line we are passing all values 
        // along with its key and value pair.
        values.put(SCR_COL, scramble);
        values.put(TIME_COL, time);
        values.put(DNF_COL, dnf);
        values.put(PLUS2_COL, plus);
        values.put(SESSION_COL, session);

        // after adding all values we are passing
        // content values to our table.
        db.insert(TABLE_NAME, null, values);

        // at last we are closing our
        // database after adding database.
        db.close();
    }

    @SuppressLint("Range")
    public String getSolve(String scr) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE scramble = ?", new String[]{scr});

        String result = null;
        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
        }


        db.close();
        cursor.close();
        return result;
    }

    @SuppressLint("Range")
    public String getLastTime() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        Cursor cursor = db.rawQuery("SELECT * FROM solves ORDER BY id DESC LIMIT 1 ", null);
        String result;

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
        } else {
            cursor.close();
            db.close();
            return "DNF";
        }


        db.close();
        cursor.close();
        return result;

    }


    @SuppressLint("Range")
    public void updateSolveTime(int isPlus, int isDnf, String newTime, int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        Cursor cursor;
        if(id == 0) {
            cursor = db.rawQuery("SELECT * FROM solves ORDER BY id DESC LIMIT 1 ", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM solves WHERE id = ?", new String[]{String.valueOf(id)});
        }

        String result;

        values.put(DNF_COL, isDnf);
        values.put(PLUS2_COL, isPlus);
        values.put(TIME_COL, newTime);

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(ID_COL));
        } else {
            cursor.close();
            db.close();
            return;
        }

        db.update(TABLE_NAME, values, "id = ?", new String[]{result});
        db.close();
        cursor.close();
    }

    @SuppressLint("Range")
    public void deleteLastSolve() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves ORDER BY id DESC LIMIT 1 ", null);
        String result;

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(ID_COL));
        } else {
            cursor.close();
            db.close();
            return;
        }

        db.delete(TABLE_NAME, "id = ?", new String[]{result});
        db.close();
        cursor.close();

    }

    public int getSolvesCount() {
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE session = ?", new String[]{prefs.getString("session", "Normal")});
//        Cursor cursor = db.rawQuery("SELECT * FROM solves", null);
        int count = 1;

        if(!cursor.moveToFirst()) {
            return 0;
        }

        while(cursor.moveToNext()) {
            count += 1;
        }

        db.close();
        cursor.close();
         return count;
    }

    @SuppressLint({"DefaultLocale", "Range"})
    public String getBestTime() {
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE dnf = ? AND session = ?", new String[]{"0", prefs.getString("session", "Normal")});
        String bestText = "DNF";
        float best = Integer.MAX_VALUE;
        float currentTime;
        String result;
        int where;
        String minutes = "";
        String rest = "";

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
            bestText = result;
            if(result.contains(":")) {
                where = 0;
            } else {
                where = 1;
                minutes = "0";
            }

            for(int i = 0 ; i < result.length() ; i++) {
                if(result.charAt(i) == ':') {
                    where = i;
                } else if (where == 0) {
                    minutes += result.charAt(i);
                } else {
                    rest += result.charAt(i);
                }
            }

            currentTime = (Integer.valueOf(minutes))*60 + Float.parseFloat(rest);
            best = currentTime;

            while (cursor.moveToNext()) {
                minutes = "";
                rest = "";
                result = cursor.getString(cursor.getColumnIndex(TIME_COL));
                if(result.contains(":")) {
                    where = 0;
                } else {
                    where = 1;
                    minutes = "0";
                }
                for(int i = 0 ; i < result.length() ; i++) {
                    if(result.charAt(i) == ':') {
                        where = i;
                    } else if (where == 0) {
                        minutes += result.charAt(i);
                    } else {
                        rest += result.charAt(i);
                    }
                }

                currentTime = (Integer.valueOf(minutes))*60 + Float.parseFloat(rest);

                if(currentTime<best) {
                    best = currentTime;
                    bestText = result;
                }
            }

        }  else {
            return "DNF";
        }

        cursor.close();
        db.close();
        return bestText;
    }

    public void resetDb(String[] session) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM solves WHERE session = ?", session);
        db.close();
    }

    @SuppressLint("Range")
    public int getLastId() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MAX(CAST(id AS INTEGER)) FROM solves", null);
        int id;

        if(cursor.moveToFirst()) {
            id = cursor.getInt(0);
        } else {
            id = 0;
        }

        db.close();
        cursor.close();
        return id;
    }

    public void deleteSolve(int id, Context context) {
        SharedViewModel viewModel = new ViewModelProvider((ViewModelStoreOwner) context).get(SharedViewModel.class);
        if(id == getLastId()) {
            viewModel.setDeletedLast(true);
        } else {
            viewModel.setDeletedLast(false);
        }

        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM solves WHERE id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    @SuppressLint("Range")
    public TimeAdapter resetRecycleView(Context context, EditText searchBar, FrameLayout frameDelete, ImageButton more, ArrayList<String> items) {
        ArrayList solvesList = new ArrayList<>();
        TimeAdapter timeAdapter = new TimeAdapter(solvesList, context, searchBar, frameDelete, more, items);
        String result;
        String date;
        String hour;
        String year;
        String scramble;
        String comment;
        int dnf;
        int plus;
        int id;
        SQLiteDatabase db = this.getReadableDatabase();
        SharedPreferences prefs = context.getSharedPreferences("app_preferences", MODE_PRIVATE);
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE session = ?", new String[]{prefs.getString("session", "Normal")});

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
            date = cursor.getString(cursor.getColumnIndex(DATE_COL));
            hour = extractHour(date);
            year = extractYear(date);
            date = extractDate(date);
            scramble = cursor.getString(cursor.getColumnIndex(SCR_COL));
            comment = cursor.getString(cursor.getColumnIndex(COMMENT_COL));
            dnf = cursor.getInt(cursor.getColumnIndex(DNF_COL));
            plus = cursor.getInt(cursor.getColumnIndex(PLUS2_COL));
            id = cursor.getInt(cursor.getColumnIndex(ID_COL));

            Solve solve = new Solve(result,scramble, date, hour, year, comment, dnf, plus, id);
            timeAdapter.addTime(solve);
        } else {
            return timeAdapter;
        }

        while(cursor.moveToNext()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
            date = cursor.getString(cursor.getColumnIndex(DATE_COL));
            hour = extractHour(date);
            year = extractYear(date);
            date = extractDate(date);
            scramble = cursor.getString(cursor.getColumnIndex(SCR_COL));
            comment = cursor.getString(cursor.getColumnIndex(COMMENT_COL));
            dnf = cursor.getInt(cursor.getColumnIndex(DNF_COL));
            plus = cursor.getInt(cursor.getColumnIndex(PLUS2_COL));
            id = cursor.getInt(cursor.getColumnIndex(ID_COL));
            Solve solve = new Solve(result,scramble, date, hour, year, comment, dnf, plus, id);
            timeAdapter.addTime(solve);
        }
        db.close();
        cursor.close();
        timeAdapter.refreshBackup();
        return timeAdapter;
    }

    public void updateComment(String newComment, int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE solves SET comment = ? WHERE id = ?", new Object[]{newComment, id});
        db.close();
    }

    @SuppressLint({"Range", "DefaultLocale"})
    public String getPbAvgOfNum(boolean mean, int averageOf) {

        int num = getSolvesCount();
        if (num < averageOf) return "DNF";
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM solves WHERE session = ? ORDER BY id DESC LIMIT ?",
                new String[]{prefs.getString("session", "Normal"),String.valueOf(num)}
        );        float smallestAvg = Float.MAX_VALUE;

        if (!cursor.moveToFirst()) {
            cursor.close();
            db.close();
            return "DNF";
        }

        String result;
        int dnf;
        String minutes, seconds, millie, pureResult;
        int amtOfSeconds;
        int j;
        float average;
        String[] times = new String[averageOf];

        for (int i = 0; i <= num - averageOf; i++) {
            boolean valid = true;

            for (int count = 0; count < averageOf; count++) {
                if (!cursor.moveToPosition(i + count)) {
                    valid = false;
                    break;
                }

                result = cursor.getString(cursor.getColumnIndex(TIME_COL));
                dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));

                if (dnf == 1 || result == null || !result.contains(".")) {
                    times[count] = "DNF";
                    continue;
                }

                minutes = "";
                seconds = "";
                millie = "";
                j = 0;

                if (result.contains(":")) {
                    while (result.charAt(j) != ':') {
                        minutes += result.charAt(j++);
                    }
                    j++;
                }

                while (j < result.length() && result.charAt(j) != '.') {
                    seconds += result.charAt(j++);
                }
                j++;

                while (j < result.length()) {
                    millie += result.charAt(j++);
                }

                if (minutes.isEmpty()) minutes = "0";
                if (seconds.isEmpty()) seconds = "0";
                while (millie.length() < 3) millie += "0"; // pad to 3 digits

                try {
                    amtOfSeconds = Integer.parseInt(minutes) * 60 + Integer.parseInt(seconds);
                    pureResult = amtOfSeconds + "." + millie;
                    times[count] = pureResult;
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (!valid) continue;

            average = calcAvgOfNum(times, mean, false);

            if (average != -1 && average < smallestAvg) {
                smallestAvg = average;
            }
        }

        cursor.close();
        db.close();

        if (smallestAvg == Float.MAX_VALUE) return "DNF";
        if (smallestAvg > 60) return fixTime(smallestAvg);
        return String.format("%.2f", smallestAvg);
    }



    @SuppressLint({"Range", "DefaultLocale"})
    public String getAverageOfNum(int num, boolean mean) {
        boolean allSolves = false;
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);

        if(num == -1) {
            num = getSolvesCount();
            allSolves = true;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE session = ? ORDER BY id DESC LIMIT " + num, new String[]{prefs.getString("session", "Normal")});
        String result;
        int dnf;
        int plus;
        String minutes;
        String seconds;
        String millie;
        String pureResult;
        int amtOfSeconds;
        float sum = 0;
        int j;
        String[] times = new String[num];


        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(TIME_COL));
            dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
            plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));
        } else {
            cursor.close();
            db.close();
            return "DNF";
        }

        for(int i = 0 ; i < num ; i++) {
            j = 0;
            amtOfSeconds = 0;
            seconds = "";
            minutes = "";
            millie = "";

            if(dnf == 1) {
                times[i] = "(" + result + ")" + " DNF";
                if(cursor.moveToPosition(i+1)) {
                    result = cursor.getString(cursor.getColumnIndex(TIME_COL));
                    dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
                    plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));
                } else if(i != num-1) {
                    return "DNF";
                }
                continue;
            }


            if(result.contains(":")) {
                while(result.charAt(j) != ':') {
                    minutes += result.charAt(j);
                    j++;
                }
                j++;
            }

            while(result.charAt(j) != '.') {
                seconds += result.charAt(j);
                j++;
            }
            j++;

            while(j != result.length()) {
                millie += result.charAt(j);
                j++;
            }

            if(!minutes.isBlank()) {
                amtOfSeconds += Integer.parseInt(minutes)*60;
            }

            amtOfSeconds += Integer.parseInt(seconds);
            pureResult = amtOfSeconds + "." + millie;
            times[i] = pureResult;
            sum += Float.parseFloat(pureResult);
            if(cursor.moveToPosition(i+1)) {
                result = cursor.getString(cursor.getColumnIndex(TIME_COL));
                dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
                plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));
            } else if(i != num-1) {
                return "DNF";
            }
        }

        cursor.close();
        db.close();

        float average = calcAvgOfNum(times, mean, allSolves);

        if(average == -1) {
            return "DNF";
        }

        if(average > 60) {
            return fixTime(average);
        }

        return String.format("%.2f", average);
    }

    @SuppressLint("Range")
    public String cpySingle(boolean specific, int solId, boolean scrambles) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        Cursor cursor;
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);

        if(specific) {
            cursor = db.rawQuery("SELECT * FROM solves WHERE id = ? LIMIT 1 ", new String[]{String.valueOf(solId)});
        } else {
            cursor = db.rawQuery("SELECT * FROM solves WHERE session = ? ORDER BY id DESC LIMIT 1 ",
                    new String[]{prefs.getString("session", "Normal")});
        }

        String cpySingle = "Generated By YV Timer\nsingle: ";
        String time;
        String scramble;
        int dnf;
        int plus;

        if(cursor.moveToFirst()) {
            time = cursor.getString(cursor.getColumnIndex(TIME_COL));
            scramble = cursor.getString(cursor.getColumnIndex(SCR_COL));
            dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
            plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));
        } else {
            return "";
        }

        if(dnf == 1) {
            time = "DNF " + "(" + time + ")";
        } else if(plus == 1) {
            time += "+";
        }

        cpySingle += time + "\n\nTime List:\n  1. " + time;
        if(scrambles) {
            cpySingle += "   " + scramble;
        }

        db.close();
        cursor.close();
        return cpySingle;
    }

    @SuppressLint("Range")
    public String cpyAverageOfNum(int num, boolean scrambles) {
        SharedPreferences prefs = contextS.getSharedPreferences("app_preferences", MODE_PRIVATE);
        String average = getAverageOfNum(num, false);
        String cpyAverage = "Generated By YV Timer\nAverage of " + num + ": " + average + "\n\nTime List:\n";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves WHERE session = ? ORDER BY id DESC LIMIT " + num,
                new String[]{prefs.getString("session", "Normal")});
        String solve;
        String scramble;
        int dnf;
        int plus;
        String smallestSolve = fixTime(smallest);
        String biggestSolve;
        if(biggest == Integer.MAX_VALUE){
            biggestSolve = "DNF";
        } else {
            biggestSolve = fixTime(biggest);
        }
        boolean gaveBig = false;
        boolean gaveSmall = false;
        int count = 2;

        if(cursor.moveToLast()) {
            solve = cursor.getString(cursor.getColumnIndex(TIME_COL));
            scramble = cursor.getString(cursor.getColumnIndex(SCR_COL));
            dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
            plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));

            if(dnf == 1) {
                solve = "DNF " + "(" + solve + ")";
            } else if(plus == 1) {
                solve += "+";
            }

            if((solve.contains(biggestSolve)) && !gaveBig) {
                solve = "(" + solve + ")";
                gaveBig = true;
            } else if (solve.equals(smallestSolve) && !gaveSmall) {
                solve = "(" + solve + ")";
                gaveSmall = true;
            }



            if(scrambles) {
                cpyAverage += "  1. " + solve;
                cpyAverage += "   " + scramble + "\n";
            } else {
                cpyAverage += "   " + solve + ", ";
            }

        } else {
            cursor.close();
            db.close();
            return "";
        }

        while(cursor.moveToPrevious()) {
            solve = cursor.getString(cursor.getColumnIndex(TIME_COL));
            scramble = cursor.getString(cursor.getColumnIndex(SCR_COL));
            dnf = Integer.parseInt(cursor.getString(cursor.getColumnIndex(DNF_COL)));
            plus = Integer.parseInt(cursor.getString(cursor.getColumnIndex(PLUS2_COL)));

            if(dnf == 1) {
                solve = "DNF " + "(" + solve + ")";
            } else if(plus == 1) {
                solve += "+";
            }

            if(solve.contains(biggestSolve) && !gaveBig) {
                solve = "(" + solve + ")";
                gaveBig = true;
            } else if (solve.contains(smallestSolve) && !gaveSmall) {
                solve = "(" + solve + ")";
                gaveSmall = true;
            }


            if(scrambles) {
                cpyAverage += "  " + count + ". " + solve;
                cpyAverage += "   " + scramble;
            } else {
                cpyAverage += solve;
            }

            if (count != num) {
                if(scrambles) {
                    cpyAverage += "\n";
                } else {
                    cpyAverage += ", ";
                }
            }
            count += 1;
        }

        if(count != num+1) {
            return "";
        }

        db.close();
        cursor.close();

        return cpyAverage;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }


    private String fixTime(float seconds) {
        String text;
        int minutes;

        if(seconds >= 60) {
            minutes = (int) (seconds/60);
            seconds -= minutes*60;
            text = Integer.toString(minutes) + ':';
            if(seconds < 10) {
                text += '0';
            }
            text += String.format("%.2f", seconds);

        } else {
            text = String.format("%.2f", seconds);
        }

        return text;
    }



    private float calcAvgOfNum(String[] times, boolean mean, boolean allSolves) {
        int dnfLimit = 2;
        int amtOfDnfs = 0;
        float average;
        int timesLen = times.length;
        smallest = Integer.MAX_VALUE;
        biggest = Integer.MIN_VALUE;
        float sum = 0;

        if(times.length == 100) {
            dnfLimit = 10;
        } else if (times.length == 50) {
            dnfLimit = 5;
        }

        for(int i = 0 ; i < times.length ; i++) {
            if(times[i].contains("DNF")) {
                amtOfDnfs += 1;
                if(mean && allSolves) {
                    if(timesLen == 1) {
                        return -1;
                    }
                    timesLen -= 1;
                    continue;
                }

                if(mean) return -1;
                biggest = Integer.MAX_VALUE;
                if(amtOfDnfs >= dnfLimit) {
                    return -1;
                }
                continue;
            }


            if(Float.parseFloat(times[i]) < smallest) {
                smallest = Float.parseFloat(times[i]);
            }

            if(Float.parseFloat(times[i]) > biggest) {
                biggest = Float.parseFloat(times[i]);
            }

            sum += Float.parseFloat(times[i]);
        }

        if(!mean) {
            sum -= smallest;
            if(biggest != Integer.MAX_VALUE) {
                sum -= biggest;
            }

            average = sum/(timesLen-2);
        } else {
            average = sum/(timesLen);
        }

        return average;
    }

    public String extractDate(String date) {
        String finalDate;

        finalDate = "" + date.charAt(5) + date.charAt(6) + "/" + date.charAt(8) + date.charAt(9);

        return finalDate;
    }

    public String extractHour(String date) {
        String hour;
        String minutes;
        String finalHour;

        if(date.charAt(11) == '0' && date.charAt(12) != '0') {
            hour = "" + date.charAt(12);
        } else {
            hour = "" + date.charAt(11) + date.charAt(12);
        }

        minutes = "" + date.charAt(14) + date.charAt(15);
        finalHour = hour + ":" + minutes;

        return finalHour;
    }

    public String extractYear(String date) {
        String year = "";

        for(int i = 0 ; i < 4 ; i++) {
            year += "" + date.charAt(i);
        }

        return year;
    }
}