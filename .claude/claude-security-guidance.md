# Security and privacy guidance for this project

This app stores health (bowel, meals), financial (accounting), location and home-photo data on the device.
Treat GDPR Article 9 special-category data as the default for anything an addon stores.

Flag any change that:
- adds a location permission or API beyond ADR-0018 (one-shot, foreground, on a user tap), or logs coordinates;
- adds the Android `INTERNET` permission, a networking API or library, or any SDK that can send data
  (analytics, crash reporting, ads, Play services location);
- logs, prints or puts into a notification any user-entered content, health or financial values, or coordinates;
- stores data outside app-private storage, or allows Android backup / iCloud backup of app data;
- writes an export file unencrypted, or exports without the user choosing the destination;
- adds a table or file to an addon without covering it in that addon's `export()` and `deleteAllData()`;
- weakens the app lock (biometric/PIN) or iOS complete file protection;
- uses real personal data in tests, fixtures or screenshots.
