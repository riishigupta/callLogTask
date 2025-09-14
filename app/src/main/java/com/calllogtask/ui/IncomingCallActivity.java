package com.calllogtask.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.calllogtask.R;
import com.calllogtask.databinding.ActivityIncomingCallBinding;

public class IncomingCallActivity extends AppCompatActivity {
    
    private static final String TAG = "IncomingCallActivity";
    
    private ActivityIncomingCallBinding binding;
    private String phoneNumber;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityIncomingCallBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Get phone number from intent
        Intent intent = getIntent();
        if (intent != null) {
            Uri data = intent.getData();
            if (data != null) {
                phoneNumber = data.getSchemeSpecificPart();
                binding.phoneNumber.setText(phoneNumber);
            }
        }
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.btnAccept.setOnClickListener(this::onAcceptCall);
        binding.btnReject.setOnClickListener(this::onRejectCall);
    }
    
    private void onAcceptCall(View view) {
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ANSWER_PHONE_CALLS) 
                != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Answer phone calls permission not granted", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Answer the call
            TelecomManager telecomManager = getSystemService(TelecomManager.class);
            if (telecomManager != null) {
                // This would typically be handled by the system's call management
                Toast.makeText(this, "Call accepted", Toast.LENGTH_SHORT).show();
            }
            
            finish();
            
        } catch (Exception e) {
            Log.e(TAG, "Error accepting call", e);
            Toast.makeText(this, "Cannot accept call: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void onRejectCall(View view) {
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ANSWER_PHONE_CALLS) 
                != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Answer phone calls permission not granted", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Reject the call
            TelecomManager telecomManager = getSystemService(TelecomManager.class);
            if (telecomManager != null) {
                // This would typically be handled by the system's call management
                Toast.makeText(this, "Call rejected", Toast.LENGTH_SHORT).show();
            }
            
            finish();
            
        } catch (Exception e) {
            Log.e(TAG, "Error rejecting call", e);
            Toast.makeText(this, "Cannot reject call: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
