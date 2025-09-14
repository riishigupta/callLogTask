package com.calllogtask.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CallLogDao {
    
    @Query("SELECT * FROM call_logs ORDER BY date DESC LIMIT :limit OFFSET :offset")
    List<CallLogEntity> getCallLogsPaged(int limit, int offset);
    
    @Query("SELECT * FROM call_logs ORDER BY date DESC")
    LiveData<List<CallLogEntity>> getAllCallLogs();
    
    @Query("SELECT COUNT(*) FROM call_logs")
    LiveData<Integer> getCallLogsCount();
    
    @Query("SELECT * FROM call_logs WHERE phoneNumber = :phoneNumber ORDER BY date DESC")
    LiveData<List<CallLogEntity>> getCallLogsByNumber(String phoneNumber);
    
    @Query("SELECT * FROM call_logs WHERE callType = :callType ORDER BY date DESC")
    LiveData<List<CallLogEntity>> getCallLogsByType(int callType);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCallLog(CallLogEntity callLog);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCallLogs(List<CallLogEntity> callLogs);
    
    @Update
    void updateCallLog(CallLogEntity callLog);
    
    @Query("DELETE FROM call_logs WHERE id = :id")
    void deleteCallLog(long id);
    
    @Query("DELETE FROM call_logs")
    void deleteAllCallLogs();
    
    @Query("SELECT * FROM call_logs WHERE syncedWithSystem = 0")
    List<CallLogEntity> getUnsyncedCallLogs();
    
    @Query("UPDATE call_logs SET syncedWithSystem = 1 WHERE id = :id")
    void markAsSynced(long id);
}
