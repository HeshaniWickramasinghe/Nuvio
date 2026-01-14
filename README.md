# Nuvio Wellness App

A comprehensive Android wellness application that helps users manage their daily health routines, track mood, and maintain proper hydration.

## Features

### 1. Daily Habit Tracker
- Add, edit, and delete daily wellness habits
- Track completion progress for each day
- Visual progress indicators
- Weekly completion statistics

### 2. Mood Journal with Emoji Selector
- Log mood entries with date/time
- Choose from 5 emoji options (😢 😔 😐 😊 😄)
- Add optional notes to mood entries
- View recent mood history
- Today's mood display

### 3. Hydration Reminder
- Set daily hydration goals
- Track water intake with simple tap interface
- Configurable reminder intervals using WorkManager
- Visual progress indicators
- Notification-based reminders

### 4. Home-screen Widget
- Shows today's habit completion percentage
- Displays completed vs total habits
- Tap to open the app
- Auto-updates every 5 minutes

### 5. Responsive Design
- Optimized for both phones and tablets
- Bottom navigation for phones
- Navigation drawer for tablets
- Material Design 3 components

## Technical Implementation

### Architecture
- **Fragments/Activities**: Modular screen architecture
- **Navigation Component**: Seamless navigation between screens
- **MVVM Pattern**: Clean separation of concerns

### Data Persistence
- **SharedPreferences**: Local data storage without databases
- **Gson**: JSON serialization for complex objects
- **DataManager**: Centralized data management

### Key Technologies
- **Kotlin**: Primary programming language
- **Material Design 3**: Modern UI components
- **WorkManager**: Background task scheduling
- **Navigation Component**: Fragment navigation
- **RecyclerView**: Efficient list displays
- **App Widgets**: Home screen integration

### Permissions
- `POST_NOTIFICATIONS`: For hydration reminders
- `WAKE_LOCK`: For background work
- `RECEIVE_BOOT_COMPLETED`: For persistent reminders

## Project Structure

```
app/src/main/java/com/example/nuvio/
├── MainActivity.kt                 # Main activity with navigation
├── data/
│   ├── DataManager.kt             # Data persistence layer
│   ├── Habit.kt                   # Habit data model
│   ├── MoodEntry.kt               # Mood entry data model
│   └── HydrationSettings.kt       # Hydration settings model
├── fragments/
│   ├── HabitsFragment.kt          # Habit tracking screen
│   ├── MoodFragment.kt            # Mood journal screen
│   ├── HydrationFragment.kt       # Hydration tracking screen
│   └── SettingsFragment.kt        # App settings screen
├── adapters/
│   ├── HabitsAdapter.kt           # Habits list adapter
│   └── MoodEntriesAdapter.kt      # Mood entries list adapter
└── widgets/
    └── HabitsWidgetProvider.kt    # Home screen widget
```

## Installation & Setup

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run on device/emulator

## Usage

### Adding Habits
1. Navigate to the Habits tab
2. Tap the + button
3. Enter habit name, description, and target count
4. Save to start tracking

### Logging Mood
1. Go to the Mood Journal tab
2. Tap the + button
3. Select an emoji and add optional note
4. Save to log your mood

### Setting Hydration Reminders
1. Open the Hydration tab
2. Enable reminders toggle
3. Set interval (minimum 15 minutes)
4. Save settings

### Adding Widget
1. Long press on home screen
2. Select "Widgets"
3. Find "Nuvio" widget
4. Add to home screen

## Data Export

Users can export their data through the Settings screen:
- All habits and completion history
- Mood entries with timestamps
- Hydration settings and goals
- Formatted text export for sharing

## Requirements Met

✅ **Daily Habit Tracker** - Complete with add/edit/delete functionality  
✅ **Mood Journal with Emoji Selector** - 5 emoji options with notes  
✅ **Hydration Reminder** - WorkManager-based notifications  
✅ **Home-screen Widget** - Shows habit completion percentage  
✅ **Responsive UI** - Works on phones and tablets  
✅ **Data Persistence** - SharedPreferences without databases  
✅ **Navigation** - Fragment-based architecture  
✅ **State Management** - Settings persist across sessions  

## Future Enhancements

- Mood trend charts using MPAndroidChart
- Step counter integration
- Cloud backup functionality
- Social sharing features
- Advanced analytics and insights

## License

This project is developed for educational purposes as part of a Mobile Application Development course.
"# Nuvio" 
"# Nuvio" 
