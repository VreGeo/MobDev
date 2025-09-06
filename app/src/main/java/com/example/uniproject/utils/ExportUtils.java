package com.example.uniproject.utils;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import com.example.uniproject.data.TimeTermStatus;
import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class ExportUtils {
    // Constructor:
    private ExportUtils() {}

    // METHODS:
    // ---> exportTxt: Exports drug list as .txt file in Downloads, returns Uri
    public static Uri exportTxt(Context ctx, List<PrescriptionDrugEntity> items) throws Exception {
        String name = "active_drugs_" + nowStamp() + ".txt";
        String body = buildTxt(items);
        return writeToDownloads(ctx, name, "text/plain", body);
    }

    // ---> exportHtml: Exports drug list as .html file in Downloads, returns Uri
    public static Uri exportHtml(Context ctx, List<PrescriptionDrugEntity> items) throws Exception {
        String name = "active_drugs_" + nowStamp() + ".html";
        String body = buildHtml(items);
        return writeToDownloads(ctx, name, "text/html", body);
    }

    // ---> buildTxt: Builds TXT content from drugs
    private static String buildTxt(List<PrescriptionDrugEntity> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("Active Prescription Drugs (").append(nowStamp()).append(")\n\n");
        for (PrescriptionDrugEntity d : items) {
            sb.append("#").append(d.uid).append(" · ").append(nz(d.short_name)).append("\n");
            sb.append("  Description : ").append(nz(d.description)).append("\n");
            sb.append("  Dates       : ").append(nz(d.start_date)).append(" → ").append(nz(d.end_date)).append("\n");
            sb.append("  Time term   : ").append(TimeTermStatus.values()[d.time_term_id - 1].name()).append("\n");
            sb.append("  Doctor      : ").append(nz(d.doctor_name)).append("\n");
            sb.append("  Location    : ").append(nz(d.doctor_location)).append("\n");
            sb.append("  Last taken  : ").append(nz(d.last_date_received)).append("\n");
            sb.append("  Today?      : ").append(d.has_received_today ? "Yes" : "No").append("\n");
            sb.append("\n");
        }
        return sb.toString();
    }

    // ---> buildHtml: Builds HTML content from drugs
    private static String buildHtml(List<PrescriptionDrugEntity> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!doctype html><html><head><meta charset='utf-8'>")
                .append("<title>Active Prescription Drugs</title>")
                .append("<style>body{font-family:sans-serif;padding:16px}"
                        + "h1{color:#138991} .card{border:1px solid #ddd;border-radius:12px;padding:12px;margin:10px 0}"
                        + ".k{display:inline-block;background:#e0f1f1;color:#138991;padding:3px 8px;border-radius:999px;margin-right:8px;font-weight:600}</style>")
                .append("</head><body>");
        sb.append("<h1>Active Prescription Drugs (").append(nowStamp()).append(")</h1>");
        for (PrescriptionDrugEntity d : items) {
            sb.append("<div class='card'>");
            sb.append("<div><span class='k'>ID: ").append(d.uid).append("</span>")
                    .append("<strong>").append(escape(nz(d.short_name))).append("</strong></div>");
            sb.append("<div><span class='k'>Dates</span>")
                    .append(escape(nz(d.start_date))).append(" → ").append(escape(nz(d.end_date))).append("</div>");
            sb.append("<div><span class='k'>Schedule</span>")
                    .append(escape(TimeTermStatus.values()[d.time_term_id - 1].name())).append("</div>");
            if (d.description != null) sb.append("<div><span class='k'>Description</span>").append(escape(d.description)).append("</div>");
            if (d.doctor_name != null) sb.append("<div><span class='k'>Doctor</span>").append(escape(d.doctor_name)).append("</div>");
            if (d.doctor_location != null) sb.append("<div><span class='k'>Location</span>").append(escape(d.doctor_location)).append("</div>");
            sb.append("<div><span class='k'>Last received</span>").append(escape(nz(d.last_date_received))).append("</div>");
            sb.append("<div><span class='k'>Received today</span>").append(d.has_received_today ? "Yes" : "No").append("</div>");
            sb.append("</div>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }

    // ---> writeToDownloads: Writes content to Downloads folder using MediaStore
    private static Uri writeToDownloads(Context ctx, String fileName, String mime, String content) throws Exception {
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        cv.put(MediaStore.Downloads.MIME_TYPE, mime);

        Uri uri = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            uri = ctx.getContentResolver()
                    .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
        }
        if (uri == null) throw new IllegalStateException("Failed to create file");

        try (OutputStream os = ctx.getContentResolver().openOutputStream(uri)) {
            if (os == null) throw new IllegalStateException("Cannot open output stream");
            os.write(content.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }
        return uri;
    }

    // HELPERS:
    // ---> nz: Returns "-" if null/empty, otherwise string
    private static String nz(String s) { return (s == null || s.trim().isEmpty()) ? "-" : s; }

    // ---> nowStamp: Returns current timestamp for file naming
    private static String nowStamp() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
    }
    // ---> escape: Escapes HTML special characters
    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}