package com.example.loginsignup.databases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "usuarios.db";
    private static final int DATABASE_VERSION = 43;
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CLIENTS = "clients";
    public static final String TABLE_RELATION1 = "relation";
    public static final String TABLE_RECOVERY_TOKENS = "recovery_tokens";
    public  static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_NAME = "nombre";
    public static final String COLUMN_ADDRESS = "direccion";
    public static final String COLUMN_CITY = "poblacion";
    public static final String COLUMN_POSTAL_CODE = "codigo_postal";
    public static final String COLUMN_PHONE = "telefono";
    public static final String COLUMN_DELIVERY_START = "inicio_descarga";
    public static final String COLUMN_DELIVERY_END = "fin_descarga";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_TOKEN = "token";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static String newUserEmail;
    public static long newUserId;

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTableQuery = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_PASSWORD + " TEXT)";

        String createTableQuery1 = "CREATE TABLE IF NOT EXISTS " + TABLE_CLIENTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_ADDRESS + " TEXT NOT NULL, " +
                COLUMN_CITY + " TEXT, " +
                COLUMN_POSTAL_CODE + " INTEGER NOT NULL, " +
                COLUMN_PHONE  + " INTEGER DEFAULT 0, " +
                COLUMN_DELIVERY_START + " INTEGER DEFAULT 0," +
                COLUMN_DELIVERY_END + " INTEGER DEFAULT 0)";

        String createTableQuery2 = "CREATE TABLE IF NOT EXISTS " + TABLE_RELATION1 + " (" +
                COLUMN_EMAIL + " TEXT NOT NULL, " +
                COLUMN_USER_ID + " INTEGER NOT NULL, " +
                "PRIMARY KEY(" + COLUMN_EMAIL + ", " + COLUMN_USER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + "), " +
                "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " + TABLE_CLIENTS + "(" + COLUMN_ID + "))";


        db.execSQL(createTableQuery);
        db.execSQL(createTableQuery1);




        db.execSQL(createTableQuery2);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RELATION1);
        onCreate(db);
    }

    //si falla el problema de userId está aqui
    //convertir el metodo que devuelva void
    public void insertData(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        db.insert(TABLE_USERS, null, values);
        db.close();

    }

    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL + "=?",
                new String[]{email}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean checkEmailPassword(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",

                new String[]{email, password}, null, null, null);
        boolean correct = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return correct;
    }

    public void insertRelation(String email, long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_USER_ID, userId);
        db.insert(TABLE_RELATION1, null, values);
        db.close();
    }

    public void setNewUserEmail(String email) {
        newUserEmail = email;
    }

    public String getNewUserEmail() {
        return newUserEmail;
    }

    public void setNewUserId(long id) {
        newUserId = id;
    }


//    Insertar una nueva contraseña en la tabla de usuarios:
    public void insertPassword(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        db.insert(TABLE_USERS, null, values);
        db.close();
    }

//    Consultar la contraseña de un usuario dado su correo electrónico:
    public String getPasswordByEmail(String email) {
        String password = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_PASSWORD}, COLUMN_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_PASSWORD);
            if (columnIndex != -1) {
                password = cursor.getString(columnIndex);
            }
            cursor.close();
        }
        db.close();
        return password;
    }

//    Actualizar la contraseña de un usuario:
    public void updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);
        db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{email});
        db.close();
    }

//    Eliminar la contraseña de un usuario:
    public void deletePassword(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, COLUMN_EMAIL + "=?", new String[]{email});
        db.close();
    }




}