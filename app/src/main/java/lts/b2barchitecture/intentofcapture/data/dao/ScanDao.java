package lts.b2barchitecture.intentofcapture.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import lts.b2barchitecture.intentofcapture.data.models.ScanEntity;

@Dao
public interface ScanDao {

    @Insert
    void insert(ScanEntity scan);

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    LiveData<List<ScanEntity>> getAllScans();

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT 1")
    LiveData<ScanEntity> getLastScan();

    @Delete
    void delete(ScanEntity scan);

    @Query("DELETE FROM scan_history")
    void deleteAll();
}
