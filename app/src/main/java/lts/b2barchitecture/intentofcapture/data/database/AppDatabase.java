package lts.b2barchitecture.intentofcapture.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import lts.b2barchitecture.intentofcapture.data.dao.ScanDao;
import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;

@Database(entities = {ScanEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ScanDao scanDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "scan_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
