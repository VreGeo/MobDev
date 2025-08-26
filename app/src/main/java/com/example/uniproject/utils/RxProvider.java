package com.example.uniproject.utils;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.uniproject.data.AppDb;
import com.example.uniproject.data.dao.PrescriptionDrugDao;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RxProvider extends ContentProvider {
    // FIELDS:
    private static final String AUTHORITY = "com.example.uniproject.provider";
    private static final String TABLE_NAME = "prescription_drug";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + TABLE_NAME);
    private static final int DRUGS = 1;
    private static final int DRUG_ID = 2;
    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    private PrescriptionDrugDao drugDao;
    private ExecutorService executorService;

    static {
        uriMatcher.addURI(AUTHORITY, TABLE_NAME, DRUGS);
        uriMatcher.addURI(AUTHORITY, TABLE_NAME + "/#", DRUG_ID);
    }
    // METHODS:
    // ---> onCreate: Set up database and executor
    @Override
    public boolean onCreate() {
        AppDb db = AppDb.get(getContext());
        drugDao = db.drugDao();
        executorService = Executors.newSingleThreadExecutor();
        return true;
    }

    // ---> query: Get drugs or a single drug by ID, returns a Cursor
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        final Cursor[] cursor = new Cursor[1];
        CountDownLatch latch = new CountDownLatch(1);

        int match = uriMatcher.match(uri);
        executorService.execute(() -> {
            try {
                if (match == DRUGS) {
                    cursor[0] = drugDao.getAllAsCursor(); // You need to implement getAllAsCursor() in your DAO!
                } else if (match == DRUG_ID) {
                    int id = (int) ContentUris.parseId(uri);
                    cursor[0] = drugDao.getByIdAsCursor(id); // Implement getByIdAsCursor(int id)
                }
            } finally {
                latch.countDown();
            }
        });
        try { latch.await(); } catch (InterruptedException ignored) {}
        if (cursor[0] != null) cursor[0].setNotificationUri(Objects.requireNonNull(getContext()).getContentResolver(), uri);
        return cursor[0];
    }

    // ---> getType: Returns the type of data at the given URI (single item or list)
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case DRUGS:
                return "vnd.android.cursor.dir/" + AUTHORITY + "." + TABLE_NAME;
            case DRUG_ID:
                return "vnd.android.cursor.item/" + AUTHORITY + "." + TABLE_NAME;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    // ---> insert: Inserts new drug and returns URI of inserted row
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (uriMatcher.match(uri) != DRUGS)
            throw new IllegalArgumentException("Invalid URI for insert: " + uri);

        final long[] id = new long[1];
        CountDownLatch latch = new CountDownLatch(1);

        executorService.execute(() -> {
            id[0] = drugDao.insertFromContentValues(values); // Implement this method!
            latch.countDown();
        });
        try { latch.await(); } catch (InterruptedException ignored) {}
        if (id[0] != -1) {
            Objects.requireNonNull(getContext()).getContentResolver().notifyChange(uri, null);
            return ContentUris.withAppendedId(CONTENT_URI, id[0]);
        }
        throw new SQLException("Failed to insert row into " + uri);
    }

    // ---> update: Updates existing drug by ID
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        if (uriMatcher.match(uri) != DRUG_ID)
            throw new IllegalArgumentException("Invalid URI for update: " + uri);

        final int[] rows = new int[1];
        int id = (int) ContentUris.parseId(uri);
        CountDownLatch latch = new CountDownLatch(1);

        executorService.execute(() -> {
            rows[0] = drugDao.updateFromContentValues(id, values);
            latch.countDown();
        });
        try { latch.await(); } catch (InterruptedException ignored) {}
        if (rows[0] > 0) Objects.requireNonNull(getContext()).getContentResolver().notifyChange(uri, null);
        return rows[0];
    }

    // ---> delete: Deletes a drug by ID
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        if (uriMatcher.match(uri) != DRUG_ID)
            throw new IllegalArgumentException("Invalid URI for delete: " + uri);

        final int[] rows = new int[1];
        int id = (int) ContentUris.parseId(uri);
        CountDownLatch latch = new CountDownLatch(1);

        executorService.execute(() -> {
            rows[0] = drugDao.deleteById(id);
            latch.countDown();
        });
        try { latch.await(); } catch (InterruptedException ignored) {}
        if (rows[0] > 0) Objects.requireNonNull(getContext()).getContentResolver().notifyChange(uri, null);
        return rows[0];
    }
}