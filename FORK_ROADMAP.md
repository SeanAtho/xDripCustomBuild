# Fork roadmap

Personal fork of [xDrip+](https://github.com/NightscoutFoundation/xDrip), based on upstream `master` at `b20dbda` (5 Dec 2026).
This app reads a CGM and raises alarms, so every change here gets tested on a second phone or alongside fingersticks before it is relied on.

## How this fork is run

- **Stay mergeable with upstream.** Keep changes small and in their own commits, and mark fork-only code with a `// Fork:` comment. Pull upstream in about once a month, so sensor and firmware fixes keep arriving.
- **Same app ID** (`com.eveningoutpost.dexdrip`). Watch faces, AAPS and other companion apps keep working. Because this build is signed with your own key, the first install needs official xDrip+ uninstalled. **Before that, export your database** (menu > Import / Export features > Export database), then import it after installing.
- **Builds run on GitHub Actions** (`.github/workflows/build-fork-apk.yml`). A signed build from `master` appears as the `fork-latest` pre-release under Releases.
- **Licence:** xDrip+ is GPLv3. Keep the licence, and keep the source public if you share the APK with anyone.

## Done

| Change | Why |
|---|---|
| `FireReceiver` ignores commands unless **Inter-app settings > Accept Tasker commands** is on (default off) | The receiver is exported with no permission. Any app on the phone could silently calibrate xDrip (`CAL 2.0 0`), turn low alerts off indefinitely (`SNOOZE_LOW -1`) or restart it. The local web service's `/tasker/` route reaches the same code. |
| Tasker calibrations also need **Accept Calibrations** | The NSClient and Aidex receivers already check this setting. Tasker skipped the check. |
| Fork build workflow | Produces an installable, signed APK from the fork. |

## Security (next)

1. **Local web service trusts every app on the phone.** `XdripWebService.java:276` only asks for the secret from non-loopback addresses, so any app can read glucose and treatments on `127.0.0.1:17580` with no secret. Add an option to require the secret from loopback too. Keep it optional, because watch faces use this route.
2. **Glucose broadcasts go to any app.** "Send without permission" is on by default, and broadcasts go to every app unless *Identify receiver* is set. Set *Identify receiver* to your dosage app's package, and change the fork's default to send with permission.
3. **Network config** (`res/xml/network_security_config.xml`) trusts user-installed CAs and allows cleartext everywhere. Restrict cleartext to the hosts that need it (local/Tailscale Nightscout), and trust user CAs only in debug builds.
4. **Other exported components with no permission.** The manifest has 29 components explicitly exported and more exported implicitly by intent filters. Most are gated by the chosen data source, but they accept data from any sender once enabled. The Broadcast Service API identifies callers by a self-declared key, which another app can copy.
5. **Old Google libraries** (`play-services-*` and `firebase-messaging` 15.0.0, 2018). Update them, or remove them if you don't use Google Drive backup or GCM follower sync.

## Dosage suggester integration

Before choosing a route, I need to know what the app is: its platform, how it gets glucose now, and whether it should only read from xDrip or also write treatments back.

xDrip+ already has the pieces such an app needs:

- **Inputs:** IOB and COB (`models/Iob.java`, `models/Treatments.java`), insulin profiles (`insulin/`) and basal profiles (`profileeditor/`).
- **Ways to share data:**
  - **Broadcast Service API** (`services/broadcastservice/`): sends BG and statistics, and accepts `add_treatment` and `snooze_alarm`.
  - **BgEstimate broadcast:** each reading, sent to one package if *Identify receiver* is set.
  - **Content provider** (`receiver/InfoContentProvider.java`): read, and write if enabled.
  - **Local web service:** `/sgv.json`, `/treatments.json`.

Recommended shape: the suggester stays a separate app and reads from xDrip over one private channel locked to its package. Its suggestion appears in xDrip, and **you confirm every dose**. Nothing is logged as a treatment without a tap. Keep a record of each suggestion and what was actually taken, which is useful for your endo too.

## Bluetooth and connectivity

- **BLE library:** RxAndroidBle 1.12.1 (2020). Newer releases fix GATT error handling and Android 14+ behaviour. Upgrade and test on each sensor type you use.
- **Dexcom collector size:** `Ob1G5CollectionService` (2,630 lines) and `Ob1G5StateMachine` (2,184 lines). Change these only with logs from real sensor sessions.
- **Gather evidence first.** Turn on xDrip's extra logging for a week, then target the reconnect and missed-reading cases that actually happen on your phone, rather than guessing.

## Notifications

`utilitymodels/Notifications.java` (1,113 lines), `AlertPlayer.java` and `NotificationChannels.java`. Candidates:

- Clearer, actionable alert notifications (snooze options, and the reason the alert fired)
- A per-alert-type channel layout, so Android's Do Not Disturb rules can be set sensibly
- A test-alarm button for each alert, so you know an alert will actually sound

## UI and UX

- `Home.java` is 3,872 lines and `Preferences.java` 3,373 lines. Split screens out of them before redesigning anything.
- **UI library versions:** AppCompat 1.0.0 and Material 1.1.0 (2019). Moving to Material 3 starts with updating these.
- Start with the screens you use daily (home graph, treatment entry, alert list). The settings tree is deep, so add search or a "my settings" shortcut page.

## The big decision: `targetSdkVersion 26`

Upstream deliberately targets Android 8. That keeps background collection and alarms reliable under old rules, but it also misses Android's newer security defaults. Raising the target touches Bluetooth permissions, foreground service types, exact alarms, the notification permission and component exports all at once. **Leave it at 26 until the work above is done.** Then raise it on a separate branch, with a test phone.
