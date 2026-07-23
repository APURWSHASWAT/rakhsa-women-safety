# RAKSHA - Women's Safety & Emergency Guard 🛡️

**RAKSHA** is a complete, production-ready Android application built with Kotlin and Jetpack Compose for women's personal safety, SOS emergency dispatch, live location tracking, vehicle journey protection, fake call simulation, and offline incident logging.

---

## Key Features

1. **Mandatory First-Launch Safety Disclaimer**
   - Mandatory agreement modal warning users regarding genuine emergency usage before granting access to SOS dispatch.

2. **Large Animated SOS Emergency Button**
   - Pulsing crimson button with 5-second countdown & safe cancellation PIN option.
   - Instantly acquires GPS coordinates, address, and battery level.
   - Generates live Google Maps sharing link (`https://maps.google.com/?q=lat,lng`).
   - Dispatches emergency SMS to up to 10 trusted contacts.

3. **Live Location Sharing**
   - Automatically updates current location every 2 minutes.
   - Generates a fresh Google Maps link for trusted contacts.
   - Full offline support: caches location updates locally when offline and auto-syncs when re-connected.

4. **Vehicle Journey Guard**
   - Records Vehicle Number, Driver Name, Destination, and Purpose.
   - Dispatches automatic journey alert SMS to trusted contacts upon journey start.
   - Tracks active journey on Home Screen and updates location every 10 minutes until stopped.

5. **Trusted Emergency Contacts Manager**
   - Supports up to 10 trusted contacts (Name, Phone Number, Relationship, Primary Badge).
   - Direct call and SMS shortcuts.

6. **112 National Emergency & Nearby Police Stations**
   - 1-Tap direct call button for National Emergency 112.
   - Direct dialers for Women Helpline (1091), Domestic Violence Helpline (181), and Cyber Crime (1930).
   - Displays nearby police stations with distance, call button, and Google Maps turn-by-turn navigation launcher.

7. **Fake Call Simulator**
   - Schedule fake incoming calls after 10s, 30s, or 1 minute.
   - Realistic incoming call overlay screen with caller photo avatar, answer/decline slider, and active call timer.

8. **Loud Alarm Siren & Strobe Flashlight**
   - Plays loud alarm tone at maximum device volume stream.
   - Flashes device LED camera torch in strobe pattern to deter attackers.

9. **Offline Mode & Emergency History**
   - Full offline functionality for GPS location, local SMS dispatch, and Room Database storage.
   - View past emergency alerts with timestamps, addresses, battery levels, and maps links.

10. **Device Hardware Quick Access Documentation**
    - **Power Button 5 Presses**: Supported via Android 12+ Emergency SOS system integration.
    - **Quick Settings Tile**: Add RAKSHA tile to notification shade for 1-tap lock screen access.

---

## Tech Stack & Architecture

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Architecture**: Clean Architecture / MVVM (`ViewModel`, `StateFlow`, `Coroutines`)
- **Local Persistence**: Room Database (`KSP`, `Flow`)
- **Location & Sensors**: Google Play Services Location (`FusedLocationProviderClient`), `Geocoder`, `BatteryManager`, `CameraManager`
- **Networking**: `ConnectivityManager` (Online/Offline State Flow), `Retrofit`
- **Navigation**: Navigation Compose

---

## Building and Installing

1. Open project root in **Android Studio** (2024.1+ recommended).
2. Sync Gradle dependencies.
3. Build APK: `Build -> Build Bundle(s) / APK(s) -> Build APK(s)`
