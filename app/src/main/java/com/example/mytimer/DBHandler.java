package com.example.mytimer;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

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

    // below variable is for our course name column
    private static final String SCR_COL = "scramble";

    // below variable is for our id column.
    private static final String TIME_COL = "time";

    private static final String PLUS2_COL = "plus";
    private static final String DNF_COL = "dnf";
    // creating a constructor for our database handler.
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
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
                + PLUS2_COL + " INTEGER)";

        // at last we are calling a exec sql 
        // method to execute above sql query
        db.execSQL(query);
    }

    // this method is use to add new course to our sqlite database.
    public void addSolve(String scramble, String time, Boolean isDnf, Boolean isPlus) {
        int dnf;
        int plus;

        // on below line we are creating a variable for 
        // our sqlite database and calling writable method 
        // as we are writing data in our database.
        SQLiteDatabase db = this.getWritableDatabase();

        // on below line we are creating a 
        // variable for content values.
        ContentValues values = new ContentValues();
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
    public String getLastSolve() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM solves ORDER BY id DESC LIMIT 1", null);
        String result = null;

        if(cursor.moveToFirst()) {
            result = cursor.getString(cursor.getColumnIndex(SCR_COL));
        }

        return result;
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}