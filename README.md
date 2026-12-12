# FreeTunnel

A free, open-source (GPL-2.0) Android VPN client. It connects to the volunteer-run public
relay servers of the **[VPN Gate](https://www.vpngate.net/) academic project**
(University of Tsukuba, Japan) over OpenVPN.

No account, no ads, no analytics, no trackers. The app fetches the public server list,
lets you pick a server (or takes the fastest), and hands its OpenVPN profile to the
embedded OpenVPN engine.

> **Honest privacy note:** VPN Gate servers are run by volunteers. Most of them keep
> connection logs, and the project keeps logs too. FreeTunnel helps you get around network
> blocks and hides your IP from the sites you visit. It is **not** an anonymity tool;
> use Tor for that. The app says this on first launch. See `PRIVACY.md`.

FreeTunnel is an independent project. It is not affiliated with VPN Gate or the
University of Tsukuba.

## Download

**[FreeTunnel 1.0.0 (APK, about 52 MB)](https://github.com/rizzSheikh/FreeTunnel/releases/download/v1.0.0/FreeTunnel-1.0.0.apk)**

Android 8.0 or newer. Open the file on your phone and allow installs from that source when asked.

## Screens

| First launch | Pick a server | Connect and disconnect | Settings |
|:---:|:---:|:---:|:---:|
| <img src="docs/media/onboarding.gif" width="200" alt="Privacy disclosure, then the home screen"> | <img src="docs/media/servers.gif" width="200" alt="Scrolling, filtering, searching and picking a server"> | <img src="docs/media/connect.gif" width="200" alt="Connecting with an amber pulse, connected in green, then disconnecting"> | <img src="docs/media/settings.gif" width="200" alt="Settings screen"> |

## What it does

- Fetches the live VPN Gate server list over HTTPS and parses each server's OpenVPN config
- Server list with country, ping, search, filters and refresh
- One-tap connect to the selected or fastest server, with cancel while connecting
- Connected screen with status, duration, new IP and download/upload speed
- Privacy disclosure shown before first use
- The tunnel keeps running after the app is closed; the app picks up its state when reopened

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3, single Activity, dark theme |
| Architecture | Feature-based packages, MVVM, unidirectional data flow |
| DI | Koin |
| Navigation | Navigation Compose with type-safe `@Serializable` routes |
| Async | Kotlin Coroutines + Flow |
| Networking | Ktor client (Android engine) |
| VPN engine | [ics-openvpn](https://github.com/schwabe/ics-openvpn) (OpenVPN for Android), GPL, as a git submodule |
| Tests | JUnit4, Koin Test, hand-written fakes |
| Build | Android Gradle Plugin 9, version catalog, minSdk 26, target/compile SDK 37 |

### OpenVPN

The engine is ics-openvpn, the code behind the "OpenVPN for Android" app. It is included
unmodified as the `openvpn/upstream/` git submodule (tag v0.7.69). The `openvpn/` module builds
its `skeleton` flavour as a library (`:openvpn`): the OpenVPN 2 engine with OpenSSL, built
natively with the NDK and CMake, with no UI and no OpenVPN 3.

The app talks to the engine only through `OpenVpnController`
(package `core.vpn`, in the `:openvpn` module):

1. The VPN Gate config is parsed with the engine's `ConfigParser` into a `VpnProfile`
   (custom options from the network are dropped).
2. `VPNLaunchHelper.startOpenVpn` starts `OpenVPNService`, which runs OpenVPN in its own
   `:openvpn` process.
3. The engine's status and byte counts come back through `VpnStatus` and are turned into
   UI state (`Disconnected`, `Connecting`, `Connected`, `Error`).

Setup details are in `docs/OPENVPN_SETUP.md`.

## Project structure

```
FreeTunnel/
├── app/              The Android app (Compose UI, ViewModels, notification, widget)
├── vpn-provider/     Pure Kotlin/JVM: the Server model and the VPN Gate implementation
├── openvpn/          :openvpn module: VpnController, its OpenVPN implementation, engine build
│   └── upstream/     git submodule: schwabe/ics-openvpn
├── docs/             OPENVPN_SETUP.md
└── gradle/           libs.versions.toml (all dependency versions)
```

### `:vpn-provider` (`com.droid.freetunnel.provider`)

```
├── Server                 Provider-neutral server model
├── ServerProvider         suspend fetchServers()
└── vpngate/               VPN Gate CSV API client and parser
```

Everything VPN Gate-specific stays here. Swapping providers means one new
`ServerProvider` and one Koin binding in `di/AppModule`.

### `:app` (`com.droid.freetunnel`)

```
├── FreeTunnelApp          Application: starts Koin and the engine's status relay
├── MainActivity           Single activity: theme + NavHost
├── navigation/            App NavHost and bottom bar (Connect, Servers, Settings)
├── di/                    AppModule: core + feature Koin modules
├── core/
│   ├── designsystem/      theme/ (Color, Type, Theme) and shared components/
│   ├── vpn/               VpnController, OpenVpnController, ConnectionTracker, VpnSessionStore
│   ├── servers/           ServerRepository (in-memory cache, sorting, refresh)
│   ├── model/             SelectedServerStore
│   └── datastore/         AppPreferences (onboarding accepted, selected server)
└── feature/
    ├── onboarding/        Privacy disclosure, first launch only
    ├── home/              Power button, status, timer, speeds, selected server
    ├── servers/           Server list, search, filters, refresh
    └── settings/          Connection options, about, links
```

Each feature has the same layout: `ui/` (stateless `Screen` + `components/`),
`viewmodel/` (`ViewModel` + `UiState`), `navigation/` (`Route` + type-safe destination)
and one `<Name>Module.kt` Koin module. Features never import each other; shared code
lives in `core/`.

## Design

Figma: https://www.figma.com/design/vcH5yereicmXfqoMuOrRi8

Screens: privacy intro, home (disconnected / connected), server list, settings. Colors
come from the Figma `Color` variables and match `core/designsystem/theme/Color.kt`.

## Building

```bash
git clone --recurse-submodules https://github.com/rizzSheikh/FreeTunnel.git
cd FreeTunnel
./gradlew assembleDebug
```

### Release APK

Create a signing key once, and keep a backup of it outside the repo:

```bash
keytool -genkeypair -v -keystore freetunnel-release.jks -alias freetunnel \
  -keyalg RSA -keysize 4096 -validity 10000
```

Add `keystore.properties` in the project root (git ignores it and `*.jks`):

```properties
storeFile=freetunnel-release.jks
storePassword=your-password
keyAlias=freetunnel
keyPassword=your-password
```

Then `./gradlew :app:assembleRelease` writes `app/build/outputs/apk/release/app-release.apk`.

Already cloned? Run `git submodule update --init --recursive`.

You need JDK 17+, Android SDK 37, NDK 30.0.14904198 and CMake 3.22.1 (the engine builds
OpenVPN and OpenSSL natively). Open the folder in the latest stable Android Studio.

Tests (must pass before every commit):

```bash
./gradlew :vpn-provider:test :openvpn:testSkeletonDebugUnitTest :app:testDebugUnitTest
```

End-to-end UI tests (Compose testing, on an unlocked phone or emulator). They use a fake
server list and a fake tunnel, so no network or real VPN is involved:

```bash
./gradlew :app:installDebug :app:installDebugAndroidTest
adb shell am instrument -w com.droid.freetunnel.test/androidx.test.runner.AndroidJUnitRunner
```

`./gradlew :app:connectedDebugAndroidTest` also works, but uninstalls the app afterwards.
The tests allow the VPN and notification permissions for the app on that device.

## License

GPL-2.0. FreeTunnel embeds ics-openvpn, which is GPL-licensed, so the whole app is
distributed under the GPL with its source published. See `LICENSE`.

## Contributing

See `CONTRIBUTING.md`. Issues and pull requests are welcome.
