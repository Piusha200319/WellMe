# WellMe - Personal Wellness App

## 📱 App Overview
**WellMe** is a personal wellness app that helps users manage daily health routines through habit tracking, mood journaling, and hydration reminders — all in one place.

**Tagline:** "Your daily path to balance and wellness"

## 🎨 Theme
- **Primary Color:** #7B2CBF (Deep royal purple)
- **Secondary Color:** #9D4EDD (Soft lavender)
- **Accent Color:** #F6C90E (Warm golden yellow)
- **Background (Light):** #F9F6FF
- **Background (Dark):** #1E1B2E

## 🏠 App Structure
The app uses a **Bottom Navigation Bar** with 5 main sections:

1. **HomeFragment** – Daily summary of habits, mood, and hydration progress
2. **HabitsFragment** – Add/Edit/Delete daily habits and view completion progress
3. **MoodFragment** – Mood journal with emoji selector and list/calendar view
4. **HydrationFragment** – Track daily water intake and set reminders
5. **SettingsFragment** – Manage preferences like theme, reminders, and reset data

## ⚙️ Core Features

### ✅ Daily Habit Tracker
- Add, edit, and delete daily habits (e.g., "Drink Water", "Meditate", "Walk")
- Display completion progress for each day (progress bar or checkbox)
- Summary card showing "You completed X/Y habits today"
- Uses SharedPreferences to save habits and their completion state
- Auto-reset habit completion at midnight

### 😊 Mood Journal with Emoji Selector
- Log mood entries with date/time and chosen emoji
- Optional notes for each entry
- View past moods in list format
- Share mood summary using implicit Intent
- Store all data in SharedPreferences
- **Advanced Feature:** Mood trend chart using MPAndroidChart

### 💧 Hydration Reminder
- Let user set a daily water goal (e.g., 8 glasses)
- Add water glasses manually via + button
- Use AlarmManager for hydration reminders at chosen intervals
- Show circular progress bar for daily goal completion
- Reset daily progress automatically

### 🌟 Advanced Features
- **Mood Trend Chart:** Weekly mood visualization using MPAndroidChart
- **Theme Support:** Light/Dark theme toggle
- **Notifications:** Hydration reminders using AlarmManager

### ⚙️ Settings
- Toggle Light/Dark theme
- Set hydration reminder intervals
- Reset all data (habits, moods, hydration)
- "About WellMe" section with version info
- Persist user settings with SharedPreferences

## 📲 Technical Requirements
- **Language:** Kotlin
- **Architecture:** Activities + Fragments for screens
- **Data Persistence:** SharedPreferences (no database)
- **Intents:** Explicit for navigation, Implicit for sharing mood summary
- **State Management:** Retain user settings across sessions
- **Responsive UI:** Works on tablets & phones, portrait & landscape
- **Notifications:** For hydration reminders using AlarmManager
- **Charts:** MPAndroidChart for mood visualization

## 🧭 Navigation & UI
- Uses BottomNavigationView with icons (home, checklist, smile, water, settings)
- Modern Material3 components: Cards, FloatingActionButton, Progress Indicators
- Motivational quote and streak badge on Home screen
- Purple gradient backgrounds and card borders
- Toast and Snackbar feedback after adding/deleting items

## 🧩 Code Quality
- Organized project with clear naming conventions (camelCase, PascalCase)
- Separate functions and classes logically
- No redundant code or unused imports
- Comments explaining the purpose of functions and key code blocks
- Proper use of Fragments, SharedPreferences, Intents, and Notifications

## 🧪 Testing & Functionality
- Each feature works without crash
- Data persists between sessions
- All buttons and inputs are validated (non-empty names, valid intervals)
- Responsive layout on multiple screen sizes
- Documented code with comments for explanation

## 📄 Technologies Used
- **Kotlin** - Programming language
- **Android Views** - UI framework
- **Fragments** - Screen management
- **SharedPreferences** - Data persistence
- **AlarmManager** - Hydration reminders
- **MPAndroidChart** - Mood visualization
- **Material3** - UI components
- **Navigation Components** - Fragment navigation

## 🎯 Features Implemented
✅ Daily Habit Tracker with CRUD operations  
✅ Mood Journal with emoji selector and notes  
✅ Hydration tracking with reminders  
✅ Mood trend chart visualization  
✅ Light/Dark theme support  
✅ Data persistence with SharedPreferences  
✅ Responsive design for phones and tablets  
✅ Modern Material3 UI with purple theme  

## 🚀 Getting Started
1. Open the project in Android Studio
2. Sync the project with Gradle files
3. Run the app on an Android device or emulator
4. Start tracking your wellness journey!

## 📱 Screenshots
The app includes 5 main screens:
- **Home:** Daily summary dashboard
- **Habits:** Habit management with progress tracking
- **Mood:** Mood logging with emoji selector and trend chart
- **Hydration:** Water intake tracking with reminders
- **Settings:** App preferences and data management

---

**WellMe** - Your daily path to balance and wellness! 🌟
