package com.calllogtask.ui.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.calllogtask.data.CallLogEntity;
import com.calllogtask.data.CallLogRepository;

import java.util.ArrayList;
import java.util.List;

public class CallLogViewModel extends AndroidViewModel {
    
    private static final String TAG = "CallLogViewModel";
    
    private CallLogRepository repository;
    private MutableLiveData<List<CallLogEntity>> allCallLogs = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> error = new MutableLiveData<>();
    
    private int currentPage = 0;
    private boolean hasMoreData = true;
    
    public CallLogViewModel(Application application) {
        super(application);
        repository = new CallLogRepository(application);
        
        // Observe repository data
        repository.getCallLogs().observeForever(this::onCallLogsReceived);
        repository.getLoading().observeForever(isLoading::setValue);
        repository.getError().observeForever(error::setValue);
    }
    
    private void onCallLogsReceived(List<CallLogEntity> newCallLogs) {
        List<CallLogEntity> currentLogs = allCallLogs.getValue();
        if (currentLogs == null) {
            currentLogs = new ArrayList<>();
        }
        
        if (currentPage == 0) {
            // First page - replace all data
            currentLogs.clear();
        }
        
        currentLogs.addAll(newCallLogs);
        allCallLogs.setValue(currentLogs);
        
        // Check if we have more data
        hasMoreData = newCallLogs.size() == 20; // PAGE_SIZE
        
        Log.d(TAG, "Received " + newCallLogs.size() + " call logs. Total: " + currentLogs.size());
    }
    
    public LiveData<List<CallLogEntity>> getCallLogs() {
        return allCallLogs;
    }
    
    public LiveData<Boolean> getLoading() {
        return isLoading;
    }
    
    public LiveData<String> getError() {
        return error;
    }
    
    public void loadCallLogs() {
        currentPage = 0;
        hasMoreData = true;
        // First sync with system call logs, then load from database
        repository.syncWithSystemCallLogs(getApplication());
    }
    
    public void loadMoreCallLogs() {
        if (!hasMoreData || isLoading.getValue() == Boolean.TRUE) {
            return;
        }
        
        currentPage++;
        repository.loadCallLogsPaged(currentPage);
    }
    
    public void refreshCallLogs() {
        repository.refreshCallLogs(getApplication());
    }
    
    public boolean hasMoreData() {
        return hasMoreData;
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
    }
}