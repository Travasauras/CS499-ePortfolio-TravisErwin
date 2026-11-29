package com.example.weighttracker4000;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WeightDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "weight_tracker.db";
    // Version 3 adds the calories table.
    // Version 4 adds foreign keys, CHECK constraints, unique goal/notification rows and composite indexes.
    private static final int DATABASE_VERSION = 4;


// set up the database and create the tables
    public WeightDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // SQLite leaves foreign keys off unless they are turned on each time the database is opened
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    private static final class UserTable {
        private static final String TABLE_NAME = "users";
        private static final String COLUMN_ID = "_id";
        private static final String COLUMN_USERNAME = "username";
        private static final String COLUMN_PASSWORD = "password";
    }

    private static final class WeightTable {
        private static final String TABLE_NAME = "weights";
        private static final String COLUMN_ID = "_id";
        private static final String COLUMN_USER_ID = "user_id";
        private static final String COLUMN_DATE = "date";
        private static final String COLUMN_WEIGHT = "weight";
    }

    private static final class GoalTable {
        private static final String TABLE_NAME = "goals";
        private static final String COLUMN_ID = "_id";
        private static final String COLUMN_USER_ID = "user_id";
        private static final String COLUMN_TARGET_WEIGHT = "target_weight";
    }

    private static final class NotificationTable {
        private static final String TABLE_NAME = "notifications";
        private static final String COLUMN_ID = "_id";
        private static final String COLUMN_USER_ID = "user_id";
        private static final String COLUMN_ENABLED = "enabled";
    }

    private static final class CalorieTable {
        private static final String TABLE_NAME = "calories";
        private static final String COLUMN_ID = "_id";
        private static final String COLUMN_USER_ID = "user_id";
        private static final String COLUMN_DATE = "date";
        private static final String COLUMN_CALORIES = "calories";
    }

    // Foreign key to users: rows for missing users are rejected, and deleting a user deletes their rows
    private static final String REFERENCES_USER = " references " + UserTable.TABLE_NAME +
            "(" + UserTable.COLUMN_ID + ") on delete cascade";


    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create table for user login information
        db.execSQL("create table " + UserTable.TABLE_NAME + " (" +
                UserTable.COLUMN_ID + " integer primary key autoincrement, " +
                UserTable.COLUMN_USERNAME + " text not null unique, " +
                UserTable.COLUMN_PASSWORD + " text not null);");

        createWeightTable(db, WeightTable.TABLE_NAME);
        createGoalTable(db, GoalTable.TABLE_NAME);
        createNotificationTable(db, NotificationTable.TABLE_NAME);
        createCalorieTable(db, CalorieTable.TABLE_NAME);
        createIndexes(db);
    }

    // Each create method takes the table name so onUpgrade can build a new copy beside the old table.
    // CHECK constraints block impossible values; InputValidator enforces the stricter limits users see.

    private void createWeightTable(SQLiteDatabase db, String tableName) {
        db.execSQL("create table " + tableName + " (" +
                WeightTable.COLUMN_ID + " integer primary key autoincrement, " +
                WeightTable.COLUMN_USER_ID + " integer not null" + REFERENCES_USER + ", " +
                WeightTable.COLUMN_DATE + " text not null, " +
                WeightTable.COLUMN_WEIGHT + " real not null check (" + WeightTable.COLUMN_WEIGHT + " > 0));");
    }

    // UNIQUE user_id: one goal per user
    private void createGoalTable(SQLiteDatabase db, String tableName) {
        db.execSQL("create table " + tableName + " (" +
                GoalTable.COLUMN_ID + " integer primary key autoincrement, " +
                GoalTable.COLUMN_USER_ID + " integer not null unique" + REFERENCES_USER + ", " +
                GoalTable.COLUMN_TARGET_WEIGHT + " real not null check (" + GoalTable.COLUMN_TARGET_WEIGHT + " > 0));");
    }

    // UNIQUE user_id: one setting per user
    private void createNotificationTable(SQLiteDatabase db, String tableName) {
        db.execSQL("create table " + tableName + " (" +
                NotificationTable.COLUMN_ID + " integer primary key autoincrement, " +
                NotificationTable.COLUMN_USER_ID + " integer not null unique" + REFERENCES_USER + ", " +
                NotificationTable.COLUMN_ENABLED + " integer not null check (" + NotificationTable.COLUMN_ENABLED + " in (0, 1)));");
    }

    private void createCalorieTable(SQLiteDatabase db, String tableName) {
        db.execSQL("create table " + tableName + " (" +
                CalorieTable.COLUMN_ID + " integer primary key autoincrement, " +
                CalorieTable.COLUMN_USER_ID + " integer not null" + REFERENCES_USER + ", " +
                CalorieTable.COLUMN_DATE + " text not null, " +
                CalorieTable.COLUMN_CALORIES + " integer not null check (" + CalorieTable.COLUMN_CALORIES + " >= 0));");
    }

    // Composite indexes: queries filter by user and then match or group by date,
    // so SQLite can go straight to that user's rows instead of scanning the whole table
    private void createIndexes(SQLiteDatabase db) {
        db.execSQL("create index idx_weights_user_date on " + WeightTable.TABLE_NAME +
                " (" + WeightTable.COLUMN_USER_ID + ", " + WeightTable.COLUMN_DATE + ");");
        db.execSQL("create index idx_calories_user_date on " + CalorieTable.TABLE_NAME +
                " (" + CalorieTable.COLUMN_USER_ID + ", " + CalorieTable.COLUMN_DATE + ");");
    }

    // Only add what is new, so existing data is kept. Android runs this in a transaction,
    // so if any step fails the whole upgrade is undone.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            createCalorieTable(db, CalorieTable.TABLE_NAME);
        }
        if (oldVersion < 4) {
            addConstraintsAndIndexes(db);
        }
    }

    // SQLite can't add constraints to an existing table, so each table is rebuilt with them.
    // Rows the constraints would reject are left out: rows for deleted users, weights or goals
    // of 0 or less, and negative calories. Only the newest goal and notification row per user is kept.
    // The SQL uses the version 3 column names directly, since this upgrade is for that exact schema.
    private void addConstraintsAndIndexes(SQLiteDatabase db) {
        String userExists = "user_id in (select _id from users)";

        rebuildTable(db, "weights", name -> createWeightTable(db, name),
                "_id, user_id, date, weight", userExists + " and weight > 0");
        rebuildTable(db, "calories", name -> createCalorieTable(db, name),
                "_id, user_id, date, calories", userExists + " and calories >= 0");
        rebuildTable(db, "goals", name -> createGoalTable(db, name),
                "_id, user_id, target_weight", userExists +
                " and _id in (select max(_id) from goals where target_weight > 0 group by user_id)");
        // Any non-zero value meant "on", so it is saved as 1 to fit the new CHECK
        rebuildTable(db, "notifications", name -> createNotificationTable(db, name),
                "_id, user_id, enabled != 0", userExists +
                " and _id in (select max(_id) from notifications group by user_id)");

        createIndexes(db);
    }

    // Create the new table, copy the matching rows (keeping their IDs), then swap it in for the old one
    private void rebuildTable(SQLiteDatabase db, String table, Consumer<String> createTable,
                              String columns, String where) {
        String newTable = table + "_new";
        createTable.accept(newTable);
        db.execSQL("insert into " + newTable + " select " + columns + " from " + table + " where " + where);
        db.execSQL("drop table " + table);
        db.execSQL("alter table " + newTable + " rename to " + table);
    }

    // Add a new user account
    public long addUser(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(UserTable.COLUMN_USERNAME, username);
        values.put(UserTable.COLUMN_PASSWORD, password);

        return db.insert(UserTable.TABLE_NAME, null, values);
    }

    // Check login credentials and return the matching user ID
    public int checkLogin(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + UserTable.COLUMN_ID +
                        " FROM " + UserTable.TABLE_NAME +
                        " WHERE " + UserTable.COLUMN_USERNAME + " = ? AND " +
                        UserTable.COLUMN_PASSWORD + " = ?",
                new String[]{username, password}
        );

        int userID = -1;

        if (cursor.moveToFirst()) {
            userID = cursor.getInt(0);
        }

        cursor.close();
        return userID;
    }

    // Add a new weight entry for the current user
    public long addWeight(int userId, String date, double weight) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COLUMN_USER_ID, userId);
        values.put(WeightTable.COLUMN_DATE, date);
        values.put(WeightTable.COLUMN_WEIGHT, weight);

        return db.insert(WeightTable.TABLE_NAME, null, values);
    }

    // Get all weight entries for the current user as a list of WeightEntry objects
    public List<WeightEntry> getWeights(int userID) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + WeightTable.TABLE_NAME +
                        " WHERE " + WeightTable.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userID)}
        );

        List<WeightEntry> entries = new ArrayList<>();

        while (cursor.moveToNext()) {
            entries.add(new WeightEntry(
                    cursor.getInt(cursor.getColumnIndexOrThrow(WeightTable.COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COLUMN_DATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(WeightTable.COLUMN_WEIGHT))
            ));
        }

        cursor.close();
        return entries;
    }

    // Get the user's most recent weight by date, or 0 if there are no entries.
    // MM/dd/yyyy text doesn't sort by date, so each date is rearranged into yyyyMMdd first.
    public double getCurrentWeight(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + WeightTable.COLUMN_WEIGHT +
                        " FROM " + WeightTable.TABLE_NAME +
                        " WHERE " + WeightTable.COLUMN_USER_ID + " = ?" +
                        " ORDER BY substr(" + WeightTable.COLUMN_DATE + ", 7, 4) || " +
                        "substr(" + WeightTable.COLUMN_DATE + ", 1, 2) || " +
                        "substr(" + WeightTable.COLUMN_DATE + ", 4, 2) DESC, " +
                        WeightTable.COLUMN_ID + " DESC" +
                        " LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        double currentWeight = 0;

        if (cursor.moveToFirst()) {
            currentWeight = cursor.getDouble(0);
        }

        cursor.close();
        return currentWeight;
    }

    // Update an existing weight entry
    public int updateWeight(int weightID, String date, double weight) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WeightTable.COLUMN_DATE, date);
        values.put(WeightTable.COLUMN_WEIGHT, weight);

        return db.update(
                WeightTable.TABLE_NAME,
                values,
                WeightTable.COLUMN_ID + " = ?",
                new String[]{String.valueOf(weightID)}
        );
    }

    // Delete a selected weight entry
    public int deleteWeight(int weightId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                WeightTable.TABLE_NAME,
                WeightTable.COLUMN_ID + " = ?",
                new String[]{String.valueOf(weightId)}
        );
    }

    // Add a new calorie entry for the current user
    public long addCalories(int userId, String date, int calories) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CalorieTable.COLUMN_USER_ID, userId);
        values.put(CalorieTable.COLUMN_DATE, date);
        values.put(CalorieTable.COLUMN_CALORIES, calories);

        return db.insert(CalorieTable.TABLE_NAME, null, values);
    }

    // Get all calorie entries for the current user as a list of CalorieEntry objects
    public List<CalorieEntry> getCalories(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + CalorieTable.TABLE_NAME +
                        " WHERE " + CalorieTable.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        List<CalorieEntry> entries = new ArrayList<>();

        while (cursor.moveToNext()) {
            entries.add(new CalorieEntry(
                    cursor.getInt(cursor.getColumnIndexOrThrow(CalorieTable.COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(CalorieTable.COLUMN_DATE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(CalorieTable.COLUMN_CALORIES))
            ));
        }

        cursor.close();
        return entries;
    }

    // Get the total calories the user logged on one date
    public int getTotalCalories(int userId, String date) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + CalorieTable.COLUMN_CALORIES + ")" +
                        " FROM " + CalorieTable.TABLE_NAME +
                        " WHERE " + CalorieTable.COLUMN_USER_ID + " = ? AND " +
                        CalorieTable.COLUMN_DATE + " = ?",
                new String[]{String.valueOf(userId), date}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        return total;
    }

    // SQLite's date functions need yyyy-MM-dd, so MM/dd/yyyy dates are rearranged with substr
    private static final String CALORIE_ISO_DATE =
            "(substr(" + CalorieTable.COLUMN_DATE + ", 7, 4) || '-' || " +
            "substr(" + CalorieTable.COLUMN_DATE + ", 1, 2) || '-' || " +
            "substr(" + CalorieTable.COLUMN_DATE + ", 4, 2))";

    // The Sunday starting the date's week (matches WeekGrouper): back 6 days, then forward to Sunday
    private static final String CALORIE_WEEK_START = "date(" + CALORIE_ISO_DATE + ", '-6 days', 'weekday 0')";

    // Get the user's calorie totals for each day, newest day first
    public List<CalorieTotal> getDailyCalorieTotals(int userId) {
        return getCalorieTotals(userId, CALORIE_ISO_DATE);
    }

    // Get the user's calorie totals for each Sunday-Saturday week, newest week first
    public List<CalorieTotal> getWeeklyCalorieTotals(int userId) {
        return getCalorieTotals(userId, CALORIE_WEEK_START);
    }

    // Totals the user's calories with SUM and GROUP BY, one row per day or week (periodStart).
    // Only real dates are counted: date() must give back the same date, which rules out
    // unreadable ones like 1/5/2026 and impossible ones like 02/30/2026.
    private List<CalorieTotal> getCalorieTotals(int userId, String periodStart) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + periodStart + " AS period_start, " +
                        "SUM(" + CalorieTable.COLUMN_CALORIES + "), " +
                        "COUNT(*), " +
                        "COUNT(DISTINCT " + CalorieTable.COLUMN_DATE + ")" +
                        " FROM " + CalorieTable.TABLE_NAME +
                        " WHERE " + CalorieTable.COLUMN_USER_ID + " = ?" +
                        " AND length(" + CalorieTable.COLUMN_DATE + ") = 10" +
                        " AND date(" + CALORIE_ISO_DATE + ") = " + CALORIE_ISO_DATE +
                        " GROUP BY period_start" +
                        " ORDER BY period_start DESC",
                new String[]{String.valueOf(userId)}
        );

        List<CalorieTotal> totals = new ArrayList<>();

        while (cursor.moveToNext()) {
            totals.add(new CalorieTotal(
                    LocalDate.parse(cursor.getString(0)),
                    cursor.getInt(1),
                    cursor.getInt(2),
                    cursor.getInt(3)
            ));
        }

        cursor.close();
        return totals;
    }

    // Update an existing calorie entry
    public int updateCalories(int calorieId, String date, int calories) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CalorieTable.COLUMN_DATE, date);
        values.put(CalorieTable.COLUMN_CALORIES, calories);

        return db.update(
                CalorieTable.TABLE_NAME,
                values,
                CalorieTable.COLUMN_ID + " = ?",
                new String[]{String.valueOf(calorieId)}
        );
    }

    // Delete a selected calorie entry
    public int deleteCalories(int calorieId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                CalorieTable.TABLE_NAME,
                CalorieTable.COLUMN_ID + " = ?",
                new String[]{String.valueOf(calorieId)}
        );
    }

    // Save the user's goal weight with an upsert: insert it, or if the user already has a goal
    // (UNIQUE user_id), update that row instead
    public void setGoalWeight(int userId, double goalWeight) {
        getWritableDatabase().execSQL(
                "insert into " + GoalTable.TABLE_NAME +
                        " (" + GoalTable.COLUMN_USER_ID + ", " + GoalTable.COLUMN_TARGET_WEIGHT + ") values (?, ?)" +
                        " on conflict(" + GoalTable.COLUMN_USER_ID + ") do update set " +
                        GoalTable.COLUMN_TARGET_WEIGHT + " = excluded." + GoalTable.COLUMN_TARGET_WEIGHT,
                new Object[]{userId, goalWeight}
        );
    }

    // Get the saved goal weight for the current user
    public double getGoalWeight(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "select " + GoalTable.COLUMN_TARGET_WEIGHT +
                        " from " + GoalTable.TABLE_NAME +
                        " where " + GoalTable.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        double goalWeight = 0;

        if (cursor.moveToFirst()) {
            goalWeight = cursor.getDouble(0);
        }

        cursor.close();
        return goalWeight;
    }

    // Check whether the user has already chosen SMS notification settings
    public boolean hasNotificationSettings(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "select * from " + NotificationTable.TABLE_NAME +
                        " where " + NotificationTable.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();
        return exists;
    }

    // Save the user's SMS notification setting with an upsert (insert, or update the existing row)
    public void saveNotificationSettings(int userId, boolean enabled) {
        getWritableDatabase().execSQL(
                "insert into " + NotificationTable.TABLE_NAME +
                        " (" + NotificationTable.COLUMN_USER_ID + ", " + NotificationTable.COLUMN_ENABLED + ") values (?, ?)" +
                        " on conflict(" + NotificationTable.COLUMN_USER_ID + ") do update set " +
                        NotificationTable.COLUMN_ENABLED + " = excluded." + NotificationTable.COLUMN_ENABLED,
                new Object[]{userId, enabled ? 1 : 0}
        );
    }

    // Check whether SMS notifications are enabled for the current user
    public boolean notificationsEnabled(int userId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "select " + NotificationTable.COLUMN_ENABLED +
                        " from " + NotificationTable.TABLE_NAME +
                        " where " + NotificationTable.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        boolean enabled = false;

        if (cursor.moveToFirst()) {
            enabled = cursor.getInt(0) == 1;
        }

        cursor.close();
        return enabled;
    }

    // Replaces the demo account with fresh data and returns its user ID. Used by DemoDataSeeder.
    // Deleting the old demo user also deletes all of its data through the ON DELETE CASCADE foreign keys.
    // One transaction makes the ~3,600 inserts a single write to storage (almost instant instead of
    // several seconds), and if anything fails, nothing is saved.
    public int replaceDemoAccount(String username, String password, List<WeightEntry> weights,
                                  List<CalorieEntry> calories, double goalWeight) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();

        try {
            db.delete(UserTable.TABLE_NAME, UserTable.COLUMN_USERNAME + " = ?", new String[]{username});

            ContentValues userValues = new ContentValues();
            userValues.put(UserTable.COLUMN_USERNAME, username);
            userValues.put(UserTable.COLUMN_PASSWORD, password);
            int userId = (int) db.insertOrThrow(UserTable.TABLE_NAME, null, userValues);

            // Each INSERT is compiled once and reused for every row
            SQLiteStatement insertWeight = db.compileStatement(
                    "insert into " + WeightTable.TABLE_NAME + " (" + WeightTable.COLUMN_USER_ID + ", " +
                            WeightTable.COLUMN_DATE + ", " + WeightTable.COLUMN_WEIGHT + ") values (?, ?, ?)");
            for (WeightEntry weight : weights) {
                insertWeight.bindLong(1, userId);
                insertWeight.bindString(2, weight.getDate());
                insertWeight.bindDouble(3, weight.getWeight());
                insertWeight.executeInsert();
            }
            insertWeight.close();

            SQLiteStatement insertCalories = db.compileStatement(
                    "insert into " + CalorieTable.TABLE_NAME + " (" + CalorieTable.COLUMN_USER_ID + ", " +
                            CalorieTable.COLUMN_DATE + ", " + CalorieTable.COLUMN_CALORIES + ") values (?, ?, ?)");
            for (CalorieEntry calorie : calories) {
                insertCalories.bindLong(1, userId);
                insertCalories.bindString(2, calorie.getDate());
                insertCalories.bindLong(3, calorie.getCalories());
                insertCalories.executeInsert();
            }
            insertCalories.close();

            setGoalWeight(userId, goalWeight);
            // SMS off, so logging in goes straight to the main menu instead of asking for permission
            saveNotificationSettings(userId, false);

            db.setTransactionSuccessful();   // without this, endTransaction() undoes everything
            return userId;
        } finally {
            db.endTransaction();
        }
    }
}
