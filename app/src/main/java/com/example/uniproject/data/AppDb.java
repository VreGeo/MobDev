package com.example.uniproject.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.uniproject.data.dao.PrescriptionDrugDao;
import com.example.uniproject.data.dao.TimeTermDao;
import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import com.example.uniproject.data.entity.TimeTermEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {PrescriptionDrugEntity.class, TimeTermEntity.class},
        version = 3,
        exportSchema = true
)
@TypeConverters()
public abstract class AppDb extends RoomDatabase {

    public abstract PrescriptionDrugDao drugDao();
    public abstract TimeTermDao timeTermDao();

    private static volatile AppDb INSTANCE;
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();

    // Singleton Getter: Returns the singleton database instance, creating it if needed
    public static AppDb get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDb.class) {
                if (INSTANCE == null) {
                    // Creating DB called rd.db
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDb.class, "rx.db")
                            .fallbackToDestructiveMigration()   // If needed, the database will be cleared and rebuilt
                            .addCallback(new Callback() {
                                @Override public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    DB_EXECUTOR.execute(() -> {
                                        AppDb appDb = get(context.getApplicationContext());
                                        appDb.timeTermDao().insertAll(defaultTimeTerms());
                                    });
                                }
                                @Override public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    DB_EXECUTOR.execute(() -> {
                                        AppDb appDb = get(context.getApplicationContext());
                                        if (appDb.timeTermDao().countSync() == 0) {
                                            appDb.timeTermDao().insertAll(defaultTimeTerms());
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // Background thread executor Getter
    public static ExecutorService io() { return DB_EXECUTOR; }

    // Used when DB is first created or when the TimeTerm table is empty
    public static List<TimeTermEntity> defaultTimeTerms() {
        List<TimeTermEntity> list = new ArrayList<>();
        list.add(new TimeTermEntity(1, TimeTermStatus.BEFORE_BREAKFAST, 1));
        list.add(new TimeTermEntity(2, TimeTermStatus.AT_BREAKFAST, 2));
        list.add(new TimeTermEntity(3, TimeTermStatus.AFTER_BREAKFAST, 3));
        list.add(new TimeTermEntity(4, TimeTermStatus.BEFORE_LUNCH, 4));
        list.add(new TimeTermEntity(5, TimeTermStatus.AT_LUNCH, 5));
        list.add(new TimeTermEntity(6, TimeTermStatus.AFTER_LUNCH, 6));
        list.add(new TimeTermEntity(7, TimeTermStatus.BEFORE_DINNER, 7));
        list.add(new TimeTermEntity(8, TimeTermStatus.AT_DINNER, 8));
        list.add(new TimeTermEntity(9, TimeTermStatus.AFTER_DINNER, 9));
        return list;
    }
}