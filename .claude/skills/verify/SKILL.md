---
name: verify
description: Build, launch, and drive the WorldClock Android app on an emulator to verify changes at the UI surface.
---

# Verifying WorldClock changes

## Build + launch (Android emulator)

```bash
emulator -list-avds                          # e.g. Small_Phone
emulator -avd Small_Phone -no-snapshot-save -no-boot-anim &   # background
adb wait-for-device
adb shell 'while [ "$(getprop sys.boot_completed)" != "1" ]; do sleep 1; done'
./gradlew :app-android:installDebug
adb shell am start -n com.dgmltn.worldclock/.MainActivity
adb exec-out screencap -p > shot.png         # capture evidence
```

## Driving (720x1280 portrait, Small_Phone)

- Bottom tabs: Clock ≈ (124, 1160), List ≈ (360, 1160), Settings ≈ (595, 1160).
- Cold-restart to test persistence: `adb shell am force-stop com.dgmltn.worldclock` then `am start`.
- Flip device 12/24h clock: `adb shell settings put system time_12_24 24` (delete to reset).
  Note: `rememberIs24HourFormat()` caches per process — restart the app to see it take effect.

## Useful compile/test tasks

- Android compile task in KMP-library modules is `:module:compileAndroidMain`
  (NOT `compileDebugKotlinAndroid`).
- Tests: `./gradlew :domain:jvmTest :data:jvmTest :ui:testAndroidHostTest`
- iOS check: `./gradlew :app-ios:compileKotlinIosSimulatorArm64`

## Cleanup

`adb emu kill` when done with an emulator you started.
