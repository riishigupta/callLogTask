# Call Log Task - Android Dialer App

A comprehensive Android dialer application with call logs management, built with Java and Room database.

## Features

### 1. Call Logs Management
- **Fetch call logs** from device/system call logs
- **Batch loading** with infinite scroll (20 records per batch)
- **Fast loading** (< 1 second) with efficient pagination
- **Display information**: Contact Name/Number, Call Type, Duration, Date/Time
- **Sync with system** call logs and maintain local database

### 2. Default Dialer Setup
- **Request default dialer** permission flow
- **Graceful handling** of user denial
- **Make calls** with app data integration
- **Support call rejection/acceptance**

### 3. Call Handling
- **Incoming call** acceptance/rejection
- **Outgoing call** initiation
- **Call log** recording and management

## Technical Implementation

### Architecture
- **MVVM Pattern** with ViewModel and LiveData
- **Room Database** for local call logs storage
- **Repository Pattern** for data management
- **RecyclerView** with infinite scroll for call logs display

### Database Schema
```sql
CREATE TABLE call_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    phone_number TEXT,
    contact_name TEXT,
    call_type INTEGER, -- 1=Incoming, 2=Outgoing, 3=Missed
    duration INTEGER, -- in seconds
    date INTEGER, -- timestamp
    is_synced BOOLEAN -- whether synced with system
);
```

### Permissions Required
- `READ_CALL_LOG` - Read call history
- `WRITE_CALL_LOG` - Write call logs
- `CALL_PHONE` - Make phone calls
- `READ_PHONE_STATE` - Read phone state
- `READ_PHONE_NUMBERS` - Read phone numbers
- `READ_CONTACTS` - Read contacts
- `MANAGE_OWN_CALLS` - Manage calls
- `ANSWER_PHONE_CALLS` - Answer incoming calls

## Project Structure

```
CallLogTask/
├── data/
│   ├── entity/          # Room entities
│   ├── dao/             # Data Access Objects
│   ├── database/        # Room database
│   └── repository/      # Data repositories
├── ui/
│   ├── adapters/        # RecyclerView adapters
│   ├── viewmodels/      # ViewModels
│   ├── MainActivity.java # Main call logs screen
│   ├── DialerActivity.java # Call handling
│   └── IncomingCallActivity.java # Incoming call UI
└── utils/               # Utility classes
```

## Key Components

### CallLogEntity
Room entity representing a call log entry with all necessary fields.

### CallLogRepository
Handles data operations including:
- Syncing with system call logs
- Paginated data retrieval
- CRUD operations

### CallLogViewModel
Manages UI state and business logic:
- Pagination handling
- Loading states
- Error handling

### CallLogAdapter
RecyclerView adapter with:
- Infinite scroll support
- Call log display
- Click handling

## Usage

1. **Grant Permissions**: App requests necessary permissions on first launch
2. **View Call Logs**: Scrollable list with infinite loading
3. **Make Calls**: Tap on call log entries to initiate calls
4. **Set Default Dialer**: Use "Set as Default" button to make app the default dialer
5. **Handle Incoming Calls**: Accept/reject calls through the app interface

## Performance Features

- **Efficient Pagination**: Loads 20 records at a time
- **Background Sync**: Syncs with system call logs in background
- **Fast Loading**: Optimized queries for < 1 second load times
- **Memory Efficient**: Proper RecyclerView recycling

## Security & Privacy

- **Permission-based**: Only accesses data with user consent
- **Local Storage**: Call logs stored locally in encrypted Room database
- **No Data Collection**: No external data transmission

## Requirements

- **Android API 24+** (Android 7.0)
- **Java 17**
- **Room Database 2.6.1**
- **Material Design Components**

## Build Instructions

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on device/emulator

## Testing

- Test on physical device for call functionality
- Verify permissions are properly requested
- Test infinite scroll performance
- Validate call log sync accuracy
