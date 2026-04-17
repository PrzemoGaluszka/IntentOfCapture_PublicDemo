# Intent of Capture

A proof-of-concept Android application that integrates with **Samsung Knox Capture** to receive barcode and QR-code payloads. The project exercises all three Knox Capture *Intent Output* delivery modes through dedicated components:

- **Activity** — `startActivity`
- **Foreground Service** — `startForegroundService`
- **Broadcast Receiver** — `sendBroadcast`

Every scan is parsed from the SmartScan bundle payload, persisted in a local Room database, and rendered in a history view together with the component that received it. This makes the app suitable for validating a Knox Capture profile end-to-end on a real device.

## Features

- Three independent Knox Capture delivery paths wired to dedicated Android components.
- Local, persistent scan history backed by Room 2.6.1.
- Material 3 drawer navigation with Home, Settings, and Instructions screens.
- Optional sticky foreground service that keeps the *Service* path available across cold starts.
- In-app configuration cheat sheet with clipboard helpers and a deep-link to the official Samsung Knox documentation.
- Test-mode banner on the Home screen whenever the last scan originated from Knox Capture test mode.
- Clear-history action and toggle visibility of secondary fields (symbology, scanner type, scan source, raw hex).

## Requirements

- **JDK 17** — provided via the Gradle toolchain; the Foojay resolver may download it automatically on first sync.
- **Android SDK, API level 35** — `ANDROID_SDK_ROOT` and `ANDROID_HOME` must be set for command-line builds.
- **Samsung device** with Knox Capture or SmartScan configured for the intent contract described below. Emulators cannot deliver real Knox scans.
- **Gradle 9.3.1**, matching [gradle/wrapper/gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties). The repository does not ship the `gradlew` / `gradlew.bat` wrapper scripts; use Android Studio or a local Gradle installation.

## Project layout

Sources live under [app/src/main/java/lts/b2barchitecture/intentofcapture/](app/src/main/java/lts/b2barchitecture/intentofcapture/):

| Package / class | Responsibility |
|---|---|
| [MainActivity](app/src/main/java/lts/b2barchitecture/intentofcapture/MainActivity.java) | Hosts the drawer UI and handles Knox intents delivered via `startActivity`. |
| [services/ScanForegroundService](app/src/main/java/lts/b2barchitecture/intentofcapture/services/ScanForegroundService.java) | Handles Knox intents delivered via `startForegroundService`; maintains a sticky notification. |
| [receivers/ScanBroadcastReceiver](app/src/main/java/lts/b2barchitecture/intentofcapture/receivers/ScanBroadcastReceiver.java) | Handles Knox intents delivered via `sendBroadcast`. |
| [utils/KnoxIntentParser](app/src/main/java/lts/b2barchitecture/intentofcapture/utils/KnoxIntentParser.java) | Parses the SmartScan bundle payload into a `ScanData` instance. |
| [data/](app/src/main/java/lts/b2barchitecture/intentofcapture/data/) | Room database, DAO, entity and DTO definitions. |
| [fragments/](app/src/main/java/lts/b2barchitecture/intentofcapture/fragments/) | Home, Settings and Instructions fragments. |
| [adapters/ScanHistoryAdapter](app/src/main/java/lts/b2barchitecture/intentofcapture/adapters/ScanHistoryAdapter.java) | RecyclerView adapter for the scan history list. |

Component registration (intent filters, exported flags, foreground service type, permissions) is declared in [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml).

## Build and install

### Android Studio

1. Open the repository root in Android Studio and let Gradle sync.
2. Run the `app` configuration on a connected Samsung device.

### Command line

```bash
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n lts.b2barchitecture.intentofcapture/.MainActivity
```

### deploy.sh (Linux/macOS)

[deploy.sh](deploy.sh) automates build, install, launch and filtered logcat capture. Update the `ANDROID_SDK_ROOT` and `GRADLE` variables at the top of the script to match your workstation before running it.

## Knox Capture configuration

Configure the Knox Capture **Intent Output** profile with the following values:

| Setting | Value |
|---|---|
| Target package | `lts.b2barchitecture.intentofcapture` |
| Action | `lts.b2barchitecture.intentofcapture.SCAN_ACTION` |
| Category | `android.intent.category.DEFAULT` |
| Delivery mode | `Send via startActivity`, `Send via startForeground`, or `Broadcast Intent` |

Test one delivery mode at a time so that log output can be attributed unambiguously.

To keep the foreground-service path available after an app cold start, open the in-app **Settings** screen and enable **Keep scan service running**. The preference is restored on launch and controls the service that is registered in the manifest for Knox.

## Intent contract

A valid Knox scan intent is identified by the presence of the extra `com.samsung.smartscan.scanned_bundle_list`. Intents without that extra are ignored silently so that unrelated intents sharing the same action do not pollute logs or the database.

Within the first bundle of that list, the parser reads:

| Extra key | Meaning |
|---|---|
| `com.samsung.smartscan.unprocessed_string_data` | Decoded payload — primary barcode / QR content. |
| `com.samsung.smartscan.symblogy_type` | Symbology name (the key is spelled as shipped by Samsung). |
| `com.samsung.smartscan.scanner_type` | Scanner hardware / source type. |
| `com.samsung.smartscan.scan_source` | Scan source identifier. |
| `com.samsung.smartscan.unprocessed_raw_data` | Raw byte array — persisted as a hex string. |

The top-level extra `intent_in_testmode` is propagated to the database and drives the test-mode banner on the Home screen.

## Verifying behavior

- **Logcat:** `adb logcat -s KnoxCaptureApp:*`. Each receiving component logs `Intent received via Activity | Service | Broadcast`.
- **UI:** The Home screen lists every persisted scan together with its delivery method, so the component that Knox invoked can be confirmed visually.

If SmartScan reports **No active profile**, the Knox profile on the device is not ready. That condition originates upstream of this app and must be resolved in the Knox Capture configuration before scans can be delivered.

## Tech stack

- **Language:** Java, toolchain JDK 17
- **compileSdk / minSdk / targetSdk:** 35
- **Android Gradle Plugin:** 9.1.1 (see [build.gradle](build.gradle))
- **Gradle:** 9.3.1 (see [gradle/wrapper/gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties))
- **UI:** Material 3, `DrawerLayout`, AndroidX Navigation 2.8.5
- **Persistence:** Room 2.6.1
- **In-app messaging:** AndroidX `LocalBroadcastManager` for service-to-UI updates

## License

No license file is included in this repository. Add one before distributing or open-sourcing the project.
