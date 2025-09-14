package com.calllogtask.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.calllogtask.data.CallLogEntity;
import com.calllogtask.databinding.ActivityMainBinding;
import com.calllogtask.ui.adapters.CallLogAdapter;
import com.calllogtask.ui.viewmodels.CallLogViewModel;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    
    private static final String TAG = "MainActivity";
    
    private ActivityMainBinding binding;
    private CallLogAdapter adapter;
    private CallLogViewModel viewModel;
    
    private ActivityResultLauncher<String[]> permissionLauncher = 
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            boolean allGranted = true;
            for (Boolean granted : result.values()) {
                if (!granted) {
                    allGranted = false;
                    break;
                }
            }
            
            if (allGranted) {
                Toast.makeText(this, "Permissions granted! Loading call logs...", Toast.LENGTH_SHORT).show();
                viewModel.loadCallLogs();
            } else {
                showPermissionDeniedDialog();
            }
        });
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize ViewModel
        viewModel = new CallLogViewModel(getApplication());
        
        setupRecyclerView();
        setupClickListeners();
        setupObservers();
        checkPermissions();
    }
    
    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.recyclerView.setLayoutManager(layoutManager);
        
        adapter = new CallLogAdapter(this::onCallLogClick, this::onLoadMore);
        binding.recyclerView.setAdapter(adapter);
        
        // Add scroll listener for infinite scroll
        binding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                if (dy > 0) { // Scrolling down
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int pastVisibleItems = layoutManager.findFirstVisibleItemPosition();
                    
                    if ((visibleItemCount + pastVisibleItems) >= totalItemCount) {
                        // Load more data
                        if (viewModel.hasMoreData() && viewModel.getLoading().getValue() != Boolean.TRUE) {
                            Log.d(TAG, "Loading more call logs...");
                            viewModel.loadMoreCallLogs();
                        }
                    }
                }
            }
        });
    }
    
    private void setupClickListeners() {
        binding.btnSetDefaultDialer.setOnClickListener(this::onSetDefaultDialerClick);
        binding.btnRefresh.setOnClickListener(v -> {
            Log.d(TAG, "Refresh button clicked - triggering call log sync");
            viewModel.refreshCallLogs();
        });
    }
    
    private void setupObservers() {
        viewModel.getCallLogs().observe(this, this::onCallLogsUpdated);
        viewModel.getLoading().observe(this, this::onLoadingChanged);
        viewModel.getError().observe(this, this::onError);
    }
    
    private void onCallLogsUpdated(List<CallLogEntity> callLogs) {
        Log.d(TAG, "Call logs updated: " + (callLogs != null ? callLogs.size() : "null") + " items");
        
        if (callLogs == null) {
            callLogs = new ArrayList<>();
        }
        
        adapter.updateCallLogs(callLogs);
        
        if (callLogs.isEmpty()) {
            Log.d(TAG, "Showing empty state - no call logs found");
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.recyclerView.setVisibility(View.GONE);
        } else {
            Log.d(TAG, "Showing call logs list with " + callLogs.size() + " items");
            binding.emptyState.setVisibility(View.GONE);
            binding.recyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    private void onLoadingChanged(Boolean isLoading) {
        if (isLoading) {
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.progressBar.setVisibility(View.GONE);
        }
    }
    
    private void onError(String errorMessage) {
        if (errorMessage != null && !errorMessage.isEmpty()) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
            Log.e(TAG, "Error: " + errorMessage);
        }
    }
    
    private void checkPermissions() {
        String[] permissions = {
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CONTACTS
        };
        
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }
        
        if (allGranted) {   
            Log.d(TAG, "All permissions granted - loading call logs");
            viewModel.loadCallLogs();
        } else {
            Log.d(TAG, "Permissions not granted - showing permission dialog");
            showPermissionDialog();
        }
    }
    
    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Permissions Required")
            .setMessage("This app needs call log and phone permissions to function properly.")
            .setPositiveButton("Grant Permissions", (dialog, which) -> {
                String[] permissions = {
                    Manifest.permission.READ_CALL_LOG,
                    Manifest.permission.CALL_PHONE,
                    Manifest.permission.READ_PHONE_STATE,
                    Manifest.permission.READ_CONTACTS
                };
                permissionLauncher.launch(permissions);
            })
            .setNegativeButton("Cancel", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
    
    private void onCallLogClick(CallLogEntity callLog) {
        if (callLog != null && callLog.getPhoneNumber() != null && !callLog.getPhoneNumber().isEmpty()) {
            makeCall(callLog.getPhoneNumber());
        }
    }
    
    private void onLoadMore() {
        if (viewModel.hasMoreData() && viewModel.getLoading().getValue() != Boolean.TRUE) {
            viewModel.loadMoreCallLogs();
        }
    }
    
    private void makeCall(String phoneNumber) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) 
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Call permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(callIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot make call: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Permission Denied")
            .setMessage("This app needs call log permission to function. Please grant permission in settings.")
            .setPositiveButton("Settings", (dialog, which) -> {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.fromParts("package", getPackageName(), null));
                startActivity(intent);
            })
            .setNegativeButton("Cancel", (dialog, which) -> finish())
            .show();
    }
    
    public void onSetDefaultDialerClick(View view) {
        try {
            Intent intent = new Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER);
            intent.putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, getPackageName());
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open dialer settings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}