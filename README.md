# XRXPWD - Zeus Password Reset Tool

A modern Android application for generating 12-digit password reset codes for Xerox devices, featuring a stylish dark UI with Zeus-themed branding and animated thunderbolt splash screen.

## Features

- **12-Digit Code Generation**: Computes reset codes using the Xerox Admin Password Reset Tool algorithm
- **Modern Dark UI**: Material 3 design with Zeus gold accent colors
- **Animated Splash Screen**: Zeus lightning bolt with strike animation and continuous glow pulse
- **Auto Family Detection**: Automatically detects product family from serial number
- **Clipboard Integration**: One-tap copy to clipboard
- **Input Validation**: Real-time validation with error states

## Technical Details

- **App Name**: XRXPWD
- **Package**: tn.hamzeus.android
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Language**: Kotlin
- **Architecture**: MVVM-ready, ViewBinding, Material 3
- **Algorithm**: Port of Xerox FUN_00403bf0 (VB6 binary reverse-engineered)

## Building

### Requirements
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17+
- Android SDK 34

### Build Commands
```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

### Install on Device
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

```
ZeusPasswordReset/
├── app/
│   ├── src/main/
│   │   ├── java/tn/hamzeus/android/
│   │   │   ├── ZeusApplication.kt
│   │   │   ├── CodeCalculator.kt      # Core algorithm
│   │   │   ├── MainActivity.kt        # Main UI
│   │   │   └── SplashActivity.kt      # Animated splash
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── activity_splash.xml
│   │   │   ├── drawable/
│   │   │   │   ├── ic_zeus_lightning.xml
│   │   │   │   └── splash_background.xml
│   │   │   ├── anim/
│   │   │   │   ├── lightning_strike.xml
│   │   │   │   └── lightning_glow.xml
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   ├── xml/
│   │   │   │   ├── data_extraction_rules.xml
│   │   │   │   └── backup_rules.xml
│   │   │   └── mipmap-*/
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
├── gradle.properties
└── gradlew
```

## Algorithm Details

The code calculator replicates the Xerox Admin Password Reset Tool (Create12digit5-18):

```kotlin
// Core formula
result = (PAGE_COUNT_WCHAR + serial_last6 + page_divisor) * MULTIPLIER

// Family constants (from binary analysis)
First:  pageCountWchar=1104, multiplier=0x409E4A851EB851EC
Second: pageCountWchar=1005, multiplier=0x406839EDD052934B
Third:  pageCountWchar=911,  multiplier=0x409011851EB851EC

// Only "First" family uses page_divisor = floor(pageCount / 100)
// Output: 12-digit code with "4343" prefix
```

## UI Features

### Splash Screen
- Zeus lightning bolt strike animation (overshoot interpolator)
- Continuous glow pulse (scale + alpha)
- Subtle continuous rotation (±5°)
- App title fade-in with slide

### Main Screen
- Zeus icon header
- Material 3 outlined text fields with gold accents
- Auto-complete family selector
- Real-time input validation
- Result card with copy button
- Smooth entrance animations

## Colors

| Color | Hex | Usage |
|-------|-----|-------|
| Zeus Black | #0A0A0A | Background |
| Zeus Dark Gray | #1A1A1A | Cards/Surfaces |
| Zeus Gold | #FFD700 | Primary Accent |
| Zeus Gold Dark | #E6C200 | Pressed States |
| Zeus Text Primary | #E0E0E0 | Primary Text |
| Zeus Text Secondary | #B0B0B0 | Secondary Text |

## License

Internal tool - Xerox password reset algorithm replication for authorized use only.