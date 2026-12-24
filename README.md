# PROJECT ALPHA — Android starter project

A dark-mode personal development tracker designed around a 9:30 AM–6:30 PM office day and CFA study blocks.

## Included
- Today dashboard with daily checklist and completion progress
- Default weekday schedule
- Personality challenge bank
- Seven-day completion analytics
- Local on-device persistence using SharedPreferences
- Scheduled Android notifications (morning plan + task reminders)
- Re-schedules reminders after device reboot

## Build an APK
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder (`project_alpha`) in Android Studio.
3. Let Gradle sync and install any prompted SDK components.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Choose Build > Build Bundle(s) / APK(s) > Build APK(s).
6. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## First launch
- Allow notifications when Android asks.
- Open the app once after installation so reminders are scheduled.
- On Android 12+, if exact alarms are restricted, reminders use Android's inexact idle-safe scheduling. For punctual alarms, allow "Alarms & reminders" for PROJECT ALPHA in Android settings if the option is shown.
- Android battery optimisation may delay background notifications on some devices. Allow background activity / unrestricted battery use if reminders are delayed.

## Personalisation notes
The default schedule is a starter template: 6:30 AM wake-up, morning CFA, 9:30 AM–6:30 PM office, evening activity, CFA revision and 10:15 PM review. Edit the task list and reminder times in `MainActivity.kt` before building if your actual routine differs.

## Data and privacy
Records are stored locally in app SharedPreferences. This starter does not sync to cloud or back up records across devices. Uninstalling or clearing app storage can erase the records.

## Limitations
This is a source project, not a precompiled APK. A build environment with Android Studio/Android SDK is required to compile and sign the APK. Notification delivery depends on Android permission and battery settings.
