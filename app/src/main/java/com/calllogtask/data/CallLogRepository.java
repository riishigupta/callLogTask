package com.calllogtask.data;

import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.CallLog;
import android.util.Log;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CallLogRepository {
    
    private static final String TAG = "CallLogRepository";
    private static final int PAGE_SIZE = 20;
    
    private CallLogDao callLogDao;
    private ExecutorService executor;
    private MutableLiveData<List<CallLogEntity>> callLogsLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> error = new MutableLiveData<>();
    
    public CallLogRepository(Context context) {
        callLogDao = CallLogDatabase.getInstance(context).callLogDao();
        executor = Executors.newFixedThreadPool(2);
    }
    
    public LiveData<List<CallLogEntity>> getCallLogs() {
        return callLogsLiveData;
    }
    
    public LiveData<Boolean> getLoading() {
        return isLoading;
    }
    
    public LiveData<String> getError() {
        return error;
    }
    
    public void loadCallLogsPaged(int page) {
        isLoading.postValue(true);
        error.postValue(null);
        
        executor.execute(() -> {
            try {
                int offset = page * PAGE_SIZE;
                Log.d(TAG, "Loading page " + page + " with offset " + offset);
                
                List<CallLogEntity> callLogs = callLogDao.getCallLogsPaged(PAGE_SIZE, offset);
                
                if (callLogs == null) {
                    callLogs = new ArrayList<>();
                    Log.d(TAG, "Call logs from DAO was null, using empty list");
                }
                
                callLogsLiveData.postValue(callLogs);
                isLoading.postValue(false);
                
                Log.d(TAG, "Loaded page " + page + " with " + callLogs.size() + " call logs");
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading call logs page " + page, e);
                error.postValue("Failed to load call logs: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }
    
    public void syncWithSystemCallLogs(Context context) {
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CALL_LOG) 
            != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "READ_CALL_LOG permission not granted");
            error.postValue("Call log permission not granted");
            return;
        }
        
        executor.execute(() -> {
            try {
                Log.d(TAG, "Syncing with system call logs...");
                
                Cursor cursor = context.getContentResolver().query(
                    CallLog.Calls.CONTENT_URI,
                    new String[]{
                        CallLog.Calls.NUMBER,
                        CallLog.Calls.CACHED_NAME,
                        CallLog.Calls.TYPE,
                        CallLog.Calls.DURATION,
                        CallLog.Calls.DATE
                    },
                    null,
                    null,
                    CallLog.Calls.DATE + " DESC"
                );
                
                List<CallLogEntity> systemCallLogs = new ArrayList<>();
                
                if (cursor != null) {
                    int count = cursor.getCount();
                    Log.d(TAG, "Found " + count + " system call logs");
                    
                    while (cursor.moveToNext()) {
                        String phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));
                        String contactName = cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));
                        int callType = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));
                        long duration = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION));
                        long date = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE));
                        
                        CallLogEntity entity = new CallLogEntity(
                            phoneNumber != null ? phoneNumber : "Unknown",
                            contactName != null ? contactName : "",
                            callType,
                            duration,
                            date
                        );
                        entity.setSyncedWithSystem(true);
                        systemCallLogs.add(entity);
                    }
                    
                    cursor.close();
                }
                
                // Save to database
                callLogDao.insertCallLogs(systemCallLogs);
                Log.d(TAG, "Inserted " + systemCallLogs.size() + " call logs to database");
                
                // Load first page
                loadCallLogsPaged(0);
                
                Log.d(TAG, "Synced " + systemCallLogs.size() + " call logs to database");
                
            } catch (SecurityException e) {
                Log.e(TAG, "SecurityException: Permission denied", e);
                error.postValue("Permission denied: " + e.getMessage());
            } catch (Exception e) {
                Log.e(TAG, "Error syncing call logs", e);
                error.postValue("Error syncing call logs: " + e.getMessage());
            }
        });
    }
    
    public void refreshCallLogs(Context context) {
        syncWithSystemCallLogs(context);
    }
}
