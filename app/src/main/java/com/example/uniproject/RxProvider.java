package com.example.uniproject;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.uniproject.data.AppDb;

import androidx.sqlite.db.SupportSQLiteDatabase;

public class RxProvider extends ContentProvider {
    private static final int DRUGS = 1;
    private static final int DRUG_ID = 2;
    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        MATCHER.addURI(RxContract.AUTHORITY, "drugs", DRUGS);
        MATCHER.addURI(RxContract.AUTHORITY, "drugs/#", DRUG_ID);
    }

    @Override public boolean onCreate() { return true; }

    private SupportSQLiteDatabase db() {
        return AppDb.get(getContext()).getOpenHelper().getWritableDatabase();
    }

    @Nullable @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] proj, @Nullable String sel,
                        @Nullable String[] selArgs, @Nullable String order) {
        int m = MATCHER.match(uri);
        String table = RxContract.Drugs.TABLE;
        String where = sel;
        String[] args = selArgs;

        if (m == DRUG_ID) {
            long id = ContentUris.parseId(uri);
            where = (where == null || where.isEmpty()) ? RxContract.Drugs._ID + " = ?" : ("(" + where + ") AND " + RxContract.Drugs._ID + " = ?");
            args = (selArgs == null) ? new String[]{ String.valueOf(id) } : concat(selArgs, String.valueOf(id));
        } else if (m != DRUGS) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }

        Cursor c = db().query("SELECT " + (proj == null ? "*" : join(proj)) +
                " FROM " + table +
                (where == null ? "" : " WHERE " + where) +
                (order == null ? "" : " ORDER BY " + order), args);
        if (getContext() != null) c.setNotificationUri(getContext().getContentResolver(), uri);
        return c;
    }

    @Nullable @Override
    public String getType(@NonNull Uri uri) {
        switch (MATCHER.match(uri)) {
            case DRUGS:  return "vnd.android.cursor.dir/vnd.uniproject.drug";
            case DRUG_ID:return "vnd.android.cursor.item/vnd.uniproject.drug";
            default: throw new IllegalArgumentException("Unknown URI " + uri);
        }
    }

    @Nullable @Override
    public Uri insert(@NonNull Uri uri, @NonNull ContentValues values) {
        if (MATCHER.match(uri) != DRUGS) throw new IllegalArgumentException("Insert URI must be /drugs");
        long id = db().insert(RxContract.Drugs.TABLE, 0, values);
        if (id <= 0) return null;
        Uri out = ContentUris.withAppendedId(RxContract.Drugs.CONTENT_URI, id);
        notify(uri);
        return out;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String sel, @Nullable String[] selArgs) {
        int m = MATCHER.match(uri);
        String where = sel;
        String[] args = selArgs;
        if (m == DRUG_ID) {
            long id = ContentUris.parseId(uri);
            where = (where == null || where.isEmpty()) ? RxContract.Drugs._ID + " = ?" : ("(" + where + ") AND " + RxContract.Drugs._ID + " = ?");
            args = (selArgs == null) ? new String[]{ String.valueOf(id) } : concat(selArgs, String.valueOf(id));
        } else if (m != DRUGS) throw new IllegalArgumentException("Unknown URI " + uri);
        int rows = db().delete(RxContract.Drugs.TABLE, where, args);
        if (rows > 0) notify(uri);
        return rows;
    }

    @Override
    public int update(@NonNull Uri uri, @NonNull ContentValues values, @Nullable String sel, @Nullable String[] selArgs) {
        int m = MATCHER.match(uri);
        String where = sel;
        String[] args = selArgs;
        if (m == DRUG_ID) {
            long id = ContentUris.parseId(uri);
            where = (where == null || where.isEmpty()) ? RxContract.Drugs._ID + " = ?" : ("(" + where + ") AND " + RxContract.Drugs._ID + " = ?");
            args = (selArgs == null) ? new String[]{ String.valueOf(id) } : concat(selArgs, String.valueOf(id));
        } else if (m != DRUGS) throw new IllegalArgumentException("Unknown URI " + uri);
        int rows = db().update(RxContract.Drugs.TABLE, 0, values, where, args);
        if (rows > 0) notify(uri);
        return rows;
    }

    private void notify(Uri uri) {
        if (getContext() != null) getContext().getContentResolver().notifyChange(uri, null);
    }
    private static String join(String[] a){ StringBuilder b=new StringBuilder(); for(int i=0;i<a.length;i++){ if(i>0)b.append(','); b.append(a[i]); } return b.toString(); }
    private static String[] concat(String[] a, String v){ String[] r=new String[(a==null?0:a.length)+1]; int i=0; if(a!=null){ for(String s:a) r[i++]=s; } r[i]=v; return r; }
}
