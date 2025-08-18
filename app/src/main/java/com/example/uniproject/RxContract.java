package com.example.uniproject;

import android.net.Uri;

public final class RxContract {
    private RxContract() {}
    public static final String AUTHORITY = "com.example.uniproject.provider";
    public static final Uri BASE = Uri.parse("content://" + AUTHORITY);

    public static final class Drugs {
        public static final String TABLE = "prescription_drug";
        public static final Uri CONTENT_URI = BASE.buildUpon().appendPath("drugs").build();
        public static final String _ID = "uid";
        public static final String SHORT_NAME = "short_name";
        public static final String DESCRIPTION = "description";
        public static final String START_DATE = "start_date";
        public static final String END_DATE = "end_date";
        public static final String TIME_TERM_ID = "time_term_id";
        public static final String DOCTOR_NAME = "doctor_name";
        public static final String DOCTOR_LOCATION = "doctor_location";
        public static final String IS_ACTIVE = "is_active";
        public static final String LAST_DATE_RECEIVED = "last_date_received";
        public static final String HAS_RECEIVED_TODAY = "has_received_today";
    }
}