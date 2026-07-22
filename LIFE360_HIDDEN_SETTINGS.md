# Life360 Hidden & Developer Settings (v26.26.0)

> Reverse-engineered from the APK decompilation. All settings and debug screens documented below.

---

## How to Access the Debug Settings Menu

### Method 1: SharedPreferences Toggle (Root Required or Modified APK)

The debug menu is gated by a `SharedPreferences` flag:

```
File: SharedPreferences "UserDefaultPreferenceImpl"
Key:   "UserDefaultPreferenceImpl" = true (boolean)
```

When this key is `true`, the debug settings menu becomes visible. Individual debug toggles use:
```
Key: "UserDefaultPreferenceImpl_<FeatureName>" = true/false
```

**To enable via ADB** (requires root or debuggable APK):
```bash
adb shell
run-as com.life360.android.safetymapd
# Or with root:
# echo '<?xml version="1.0" encoding="utf-8" standalone="yes"?><map><boolean name="UserDefaultPreferenceImpl" value="true" /></map>' > /data/data/com.life360.android.safetymapd/shared_prefs/UserDefaultPreferenceImpl.xml
```

### Method 2: Platform Environment Override

Switch to **Develop** or **MockServer** environment to auto-enable debug options:

The `PlatformEnvironments` enum has 4 environments:
1. **Production** - Live production servers
2. **Staging** - Staging servers
3. **Develop** - Development servers (`.dev.` subdomains)
4. **MockServer** - Local mock server (`localhost:8080`)

Switching to Develop/Staging/MockServer exposes additional debug functionality.

### Method 3: Deep Links

These `life360://` deep links may navigate to debug screens:
- The debug navigation graph is at `res/navigation/debug_settings_graph.xml`

---

## Debug Settings Main Menu Categories

Found at: **Settings → Debug Settings** (once enabled)

| # | Category | String Resource | Description |
|---|---|---|---|
| 1 | **Platform Environment** | `debug_settings_platform_environment` | Switch between Prod/Dev/Staging/MockServer |
| 2 | **Unique Identifiers** | `debug_settings_unique_identifiers` | Shows User ID, Circle ID, Device ID, Access Token, FCM Token |
| 3 | **Developer Tools** | `debug_settings_developer_tools` | "Developer Experiments and Debugger Screens" |
| 4 | **Launch Control** | `debug_settings_launch_control` | "FlagsKit Settings" - Feature flag overrides |
| 5 | **Exposure Tracker** | `debug_settings_exposure_tracker` | "View and export Statsig flag evaluations" |
| 6 | **Deep Link** | `debug_settings_deep_link_tester` | "Test Deep Link" |
| 7 | **Braze Events** | `debug_settings_test_braze_events` | "Test sending Braze Event" |
| 8 | **Event Viewer** | `debug_settings_event_viewer` | View internal events |
| 9 | **User Defaults** | `debug_settings_user_defaults` | View/edit all UserDefault preferences |
| 10 | **App Locale** | `debug_settings_app_locale` | View current locale info |
| 11 | **Design Kit** | `debug_settings_playground` | Playground/Design Kit testing |

---

## Developer Tools Menu

Found at: **Settings → Debug Settings → Developer Tools**

This is the most powerful debug screen. It contains these tools (reconstructed from `DeveloperToolsFragment.java`):

### Mock Collision (Crash Detection Testing)
- **Send Mock Crash to Cloud**: Schedules a fake collision detection event via `DriverBehaviorService` with `EXTRA_SHOULD_SEND_MOCK_CRASH_EVENT_TO_CLOUD = true`
- The mock collision fires 10 seconds after triggered
- Action: `com.life360.android.safetymapd.DriverBehavior.MOCK_CRASH_DETECTED`
- Log tag: `ACR DeveloperToolsFragment`

Usage: Tap "Send A Crash" to trigger, "Cancel" to abort.

---

## Complete List of Debug Screens & Fragments

### Ad / Monetization Debug
| Fragment | Description |
|---|---|
| `AdsDebugToolFragment` | Main ads debug tool |
| `AdCarouselPlacementDebugFragment` | Ad carousel placement testing |
| `AdsContextualNotificationDebugFragment` | Contextual notification ads debug |
| `AdsPoiMapDebugFragment` | POI map ads debug |
| `PlaceAdDebugFragment` | Place ads debug |
| `RewardedAdsDebugFragment` | Rewarded ads testing |
| `NiftDebugFragment` | Nift partner integration debug |
| `AuxiaIamDebugFragment` | Auxia in-app messages debug |

### Driving & Collision
| Fragment | Description |
|---|---|
| `DriveBladeDebugFragment` | Drive blade details — copy drive ID, drive JSON, member ID, member JSON; filter by admin/non-admin, driver/passenger, speeding/racing/risky/distracted; wipe drive cache |
| `MockCollisionDebugFragment` | Simulate crash detection events |
| `DestinationPredictionDebugActivity` | Destination prediction testing |
| `DriveReportsDebugController` | Drive reports debugging |
| `TrainTripControlsFragment` | Train trip controls debug |
| `DebugParkingFragment` | Parking detection debug |

### Location & Places
| Fragment | Description |
|---|---|
| `LocationDataFragment` | View raw location data |
| `LocationStateDebuggerFragment` | Location state debugging |
| `LocationLogsController` / `LocationLogsView` | View detailed location logs |
| `LocationLogsFileDetailController` / `LocationLogsFileDetailView` | Location log file viewer |
| `PlacesWithInsightsDebuggerFragment` | Places with insights debug |
| `PlacesInsightInfoBottomSheetFragment` | Place insight detail sheet |
| `PoiRgcDebugFragment` | POI/RGC debugging |
| `PopDwellsDebuggerController` / `PopDwellsDebuggerView` | Population dwells data |
| `DwellStatusDebuggerFragment` | Dwell status debugging |
| `P2PLocationMessagesFragment` | Peer-to-peer location messages |

### History & Events
| Fragment | Description |
|---|---|
| `EventHistoryDebuggerFragment` | Event history viewer |
| `EventViewerFragment` | Event viewer |
| `HistorySessionEventsFragment` | History session events |
| `StructuredLogsInfoController` / `StructuredLogsInfoView` | Structured logs |

### Hardware / Tile Devices
| Fragment | Description |
|---|---|
| `TileDeviceDebugFragment` | Tile device debug — connection status, battery, signal |
| `TileFirmwareUpdateDebugFragment` | Tile firmware update testing |
| `WatchQrAuthFragment` | Wear OS QR authentication debug |
| `WatchOnboardingDebugFragment` | Watch onboarding testing |
| `WatchOverMeDebugFragment` | Watch Over Me feature debug |

### Pet GPS
| Fragment | Description |
|---|---|
| `PetSafetyDebugSettingsFragment` | Pet safety debug: toggle mock lost pet alert endpoints, view last location/live mode data |

### Membership & Social
| Fragment | Description |
|---|---|
| `MembershipToolDebuggerFragment` | Membership debugging tools |
| `DevToolsDebuggerFragment` | General developer tools |
| `IntroOfferDebuggerScreenFragment` | Intro offer debug |
| `ChallengeDebuggerFragment` | Circle challenges debug |
| `SoloCircleReminderDebugOptionsFragment` | Solo circle reminder options |
| `InviteExpiryReminderDebugFragment` | Invite expiry reminder |
| `JoinerV2DebugFragment` | Join flow v2 debug |
| `GoodMorningDebugFragment` | Good Morning feature debug |
| `BackOnGridDebugFragment` | Back-on-grid notification debug |

### Premium & Purchases
| Fragment | Description |
|---|---|
| `PremiumPurchaseToolFragment` | Premium purchase testing |
| `MicrotransactionSandboxFragment` | Microtransaction sandbox |
| `MondiaPartnerDebugFragment` | Mondia partner integration debug |

### Notifications & Push
| Fragment | Description |
|---|---|
| `DebugPushSenderFragment` | Send debug push notifications |
| `DebugFlightPushNotificationsFragment` | Flight push notification testing |
| `LostPetAlertNotificationDebugFragment` | Lost pet alert notification debug |
| `EmergencyCallIncidentsDebuggerFragment` | Emergency call incident testing |

### Feature Flags
| Fragment | Description |
|---|---|
| `FlagsKitDebugFragment` | FlagsKit main debug — view and toggle feature flags |
| `FlagsKitDebugFlagDetailsFragment` | Individual flag detail view |
| `ExposureLoggingTrackerFragment` | Flag exposure/event logging tracker |
| `FakeDoorTestDebuggerFragment` | Fake door (A/B test) debugging |
| `DeepLinkDebugFragment` | Deep link testing |

### UI / Design
| Fragment | Description |
|---|---|
| `TierThemeUIDebuggerFragment` | Tier theme UI debugger |
| `AnimationUtilDebugFragment` | Animation utilities debug |
| `StaticMapDebugFragment` | Static map rendering debug |
| `UmeDebugScreenFragment` | Unified Maps Engine debug |

### Misc
| Fragment | Description |
|---|---|
| `AgeGatingDebugFragment` | Age gating debug |
| `IntlDebugSettingsController` | Internationalization debug — override MCC, locale, language |
| `BatteryOptimizationDemoFragment` | Battery optimization demo |
| `SensorRecordingFragment` | Sensor recording |
| `SensorRecordingSessionsFragment` | Sensor recording sessions |
| `SensorRecordingTaggingFragment` | Sensor recording tagging |
| `MetricEventsController` / `MetricEventsView` | Metric events |
| `NetworkAggregateInfoController` / `NetworkAggregateInfoView` | Network analysis aggregate |
| `NetworkAnomaliesController` / `NetworkAnomalyView` | Network anomaly detection |
| `UserDefaultFragment` | User defaults viewer/editor |
| `FakeDoorTestDebuggerFragment` | Fake door test debugger |

---

## UserDefaultPreference System

The debug system uses a special preference store:

```
SharedPreferences name: "UserDefaultPreferenceImpl"
Master key:              "UserDefaultPreferenceImpl" (boolean)
Per-feature key:         "UserDefaultPreferenceImpl_<FeatureName>" (boolean)
Override value key:      "<FeatureName>" (string)
```

### How It Works (from `ac1/a.java`):
1. Check if master switch is enabled
2. If enabled, check per-feature switch
3. If per-feature is enabled, read the override string value
4. Return the override; otherwise return the default

This allows developers to override individual feature states at runtime.

---

## Platform Environment Switching

The `DebugSettingsFragment` lets you switch between environments without rebuilding the app:

| Environment | CloudFront API |
|---|---|
| **Production** | `https://api-cloudfront.life360.com` |
| **Staging** | `https://api-cdn.stg.life360.com` |
| **Develop** | `https://api-cdn.dev.life360.com` |
| **MockServer** | `https://localhost:8080` |

⚠️ **Warning**: Switching to non-production requires signing out first, then signing in with a dev/staging account. Production accounts will return 404s on dev/staging endpoints.

---

## Hidden Feature Flags

Notable feature flags found in the codebase:

### Casper Flags (Feature Gating)
- `MqttDisabledDebug` - Disable MQTT
- `FeatureDebugOptions` - Per-feature debug options
- `DvbSupportDeviceDebug` - DVB support device debug
- `SpeedUpAddressReminderDebug` - Speed up address reminders
- `NovaDebugBypassMembershipStateCheck` - Bypass membership checks
- `DebugOptionsEnabled` - Master debug options gate

### Hardware/Device Flags
- `TileDiagnosticsDebugEnabled` - Tile diagnostics
- `TileReverseRingDebugEnabled` - Reverse ring testing
- `TileLeftBehindAlertsDebugEnabled` - Left-behind alerts
- `TileGpsTetherDebugEnabled` - GPS tether
- `TileGpsAgnssDebugNotifEnabled` - AGNSS notifications
- `TileFirmwareUpdateDebugEnabled` - Firmware updates
- `TileDebugInfoEnabled` - Debug info overlay
- `CircleCommandsDebugEnabled` - Circle commands

### Location/Driving Flags
- `ContextualSpeedingNewMap` - Speeding detection new map
- `InsetDebugView` - Map inset debug view

---

## Uber Integration Debug

Found at `UberIntegrationDebugActivity`:
- Mock user activity selection
- Test the full Uber integration flow
- Requires dev environment

---

## Important Safety Notes

1. **Most of these debug screens only appear when the `UserDefaultPreferenceImpl` flag is enabled.** They are hidden from normal users.

2. **Mock collision sends REAL emergency alerts** if the "Send to Cloud" flag is enabled. The code comment warns: "WARNING !!!" dialog is shown before triggering.

3. **Platform environment switching requires dev/staging accounts.** Production credentials won't work on dev/staging endpoints.

4. **The mocked Tile/test device actions** (activate, hide, unhide, deactivate, firmware update) can affect your real devices if not careful.

5. **Root access or a modified APK** is required to set the SharedPreferences flag that enables the debug menu on a production app.
