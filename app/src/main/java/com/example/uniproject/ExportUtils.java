package com.example.uniproject;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;

import com.example.uniproject.data.PrescriptionDrugEntity;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ExportUtils {
    public static void exportTxt(Context ctx, List<PrescriptionDrugEntity> list) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("Active drugs (today)\n\n");
        for (PrescriptionDrugEntity d : list) {
            sb.append("#").append(d.uid).append(" · ").append(d.shortName)
                    .append(" (term=").append(d.timeTermId).append(")")
                    .append(" [").append(d.startDate).append(" → ").append(d.endDate).append("]")
                    .append("\n");
        }
        writeToDownloads(ctx, "active_drugs.txt", "text/plain", sb.toString());
    }

    public static void exportHtml(Context ctx, List<PrescriptionDrugEntity> list) throws Exception {
        StringBuilder h = new StringBuilder();
        h.append("<!doctype html><meta charset='utf-8'><title>Active drugs</title>");
        h.append("<h2>Active drugs (today)</h2><ul>");
        for (PrescriptionDrugEntity d : list) {
            h.append("<li>#").append(d.uid).append(" · ").append(escape(d.shortName))
                    .append(" (term=").append(d.timeTermId).append(")")
                    .append(" [").append(d.startDate).append(" → ").append(d.endDate).append("]")
                    .append("</li>");
        }
        h.append("</ul>");
        writeToDownloads(ctx, "active_drugs.html", "text/html", h.toString());
    }

    private static void writeToDownloads(Context ctx, String name, String mime, String data) throws Exception {
        ContentValues v = new ContentValues();
        v.put(MediaStore.Downloads.DISPLAY_NAME, name);
        v.put(MediaStore.Downloads.MIME_TYPE, mime);
        Uri uri = ctx.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (uri == null) throw new IllegalStateException("Cannot create download entry");
        try (OutputStream os = ctx.getContentResolver().openOutputStream(uri)) {
            if (os == null) throw new IllegalStateException("Cannot open output stream");
            os.write(data.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
