package com.calllogtask.ui.adapters;

import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.calllogtask.data.CallLogEntity;
import com.calllogtask.databinding.ItemCallLogBinding;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CallLogAdapter extends RecyclerView.Adapter<CallLogAdapter.CallLogViewHolder> {
    
    private List<CallLogEntity> callLogs;
    private OnCallLogClickListener listener;
    private OnLoadMoreListener loadMoreListener;
    
    public interface OnCallLogClickListener {
        void onCallLogClick(CallLogEntity callLog);
    }
    
    public interface OnLoadMoreListener {
        void onLoadMore();
    }
    
    public CallLogAdapter(OnCallLogClickListener listener, OnLoadMoreListener loadMoreListener) {
        this.listener = listener;
        this.loadMoreListener = loadMoreListener;
    }
    
    @NonNull
    @Override
    public CallLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCallLogBinding binding = ItemCallLogBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new CallLogViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CallLogViewHolder holder, int position) {
        if (callLogs == null || position >= callLogs.size()) {
            return;
        }
        
        CallLogEntity callLog = callLogs.get(position);
        holder.bind(callLog);
        
        // Trigger load more when reaching near the end
        if (position >= callLogs.size() - 5 && loadMoreListener != null) {
            loadMoreListener.onLoadMore();
        }
    }
    
    @Override
    public int getItemCount() {
        return callLogs != null ? callLogs.size() : 0;
    }
    
    public void updateCallLogs(List<CallLogEntity> newCallLogs) {
        this.callLogs = newCallLogs;
        notifyDataSetChanged();
    }
    
    class CallLogViewHolder extends RecyclerView.ViewHolder {
        private ItemCallLogBinding binding;
        
        public CallLogViewHolder(ItemCallLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            binding.getRoot().setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null && callLogs != null && position < callLogs.size()) {
                    listener.onCallLogClick(callLogs.get(position));
                }
            });
        }
        
        public void bind(CallLogEntity callLog) {
            if (callLog == null) return;
            
            // Display contact name or phone number
            if (callLog.getContactName() != null && !callLog.getContactName().isEmpty()) {
                binding.contactName.setText(callLog.getContactName());
                binding.phoneNumber.setText(callLog.getPhoneNumber());
                binding.phoneNumber.setVisibility(View.VISIBLE);
            } else {
                binding.contactName.setText(callLog.getPhoneNumber());
                binding.phoneNumber.setVisibility(View.GONE);
            }
            
            // Call type
            binding.callType.setText(getCallTypeText(callLog.getCallType()));
            
            // Duration
            if (callLog.getDuration() > 0) {
                long totalSeconds = callLog.getDuration();
                long minutes = totalSeconds / 60;
                long seconds = totalSeconds % 60;
                binding.duration.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            } else {
                binding.duration.setText("--");
            }
            
            // Date and time
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            binding.dateTime.setText(sdf.format(new java.util.Date(callLog.getDate())));
        }
        
        private String getCallTypeText(int callType) {
            switch (callType) {
                case CallLog.Calls.INCOMING_TYPE:
                    return "Incoming";
                case CallLog.Calls.OUTGOING_TYPE:
                    return "Outgoing";
                case CallLog.Calls.MISSED_TYPE:
                    return "Missed";
                case CallLog.Calls.VOICEMAIL_TYPE:
                    return "Voicemail";
                case CallLog.Calls.REJECTED_TYPE:
                    return "Rejected";
                case CallLog.Calls.BLOCKED_TYPE:
                    return "Blocked";
                default:
                    return "Unknown";
            }
        }
    }
}
