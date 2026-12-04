# Amber Cockpit — BMW X3 F25 (2013) Android Car Launcher

Dedykowany Car Launcher (Kotlin + Jetpack Compose) w stylistyce **BMW X3 F25 (2013)** pod tablet **Samsung Galaxy Tab A11 (8.7", 1340×800, zawsze w poziomie)**.

![Ekran główny Twin-Dial BMW F25](docs/twin-dial-home.png)

## Główne funkcje

- **Stylistyka BMW X3 F25 (2013):** czerwono-pomarańczowe podświetlenie 605 nm (`#FF3D14` / `#FF6E2E`), matowy antracyt, satynowe pierścienie zegarów i tryby `COMFORT / SPORT / NIGHT` + nocny ściemniacz ekranu.
- **Widok Twin-Dial (domyślny):** lewy zegar muzyczny (Spotify / YT Music / głośność), środkowa scena BMW X3 F25 z pogodą i napięciem baterii, prawy prędkościomierz GPS (`0–260 km/h`).
- **Automatyczny Split-Screen 50/50 w poziomie:** każde uruchomienie aplikacji (Google Maps, Waze, Yanosik, Spotify, YT Music i innych) otwiera ją obok launchera w podziale 50/50 (`FLAG_ACTIVITY_LAUNCH_ADJACENT`).
- **Prędkościomierz GPS + Komputer Podróży (`KOMPUTER PODRÓŻY`):** pomiar prędkości w czasie rzeczywistym przez `play-services-location` (`FusedLocationProviderClient`), dystans przejechany, średnia prędkość jazdy, kalkulacja ETA z godziną przyjazdu, regulacja dystansu celu (`−/+ 25 km`) i przycisk resetu `NOWA TRASA`.
- **Integracja z Android Auto (`AA • 50/50`):** automatyczne wykrywanie odbiorników **Headunit Reloaded (`gb.xxy.hr` / `gb.xxy.trial`)**, **Carlinkit AutoKit**, **ZLink** i **CarbitLink** z wyborem trybu `SPLIT 50/50` lub `PEŁNY EKRAN`.

| Komputer podróży i GPS (135 km/h) | Kafelek Android Auto (HUR / AutoKit) |
| --- | --- |
| ![Komputer podróży i prędkościomierz GPS](docs/grid-trip-computer-gps.png) | ![Kafelek Android Auto](docs/grid-android-auto.png) |

## Budowanie APK

Wymagane: JDK 11+ (testowano na OpenJDK 25 / JBR z Android Studio) oraz Android SDK (`compileSdk 36.1`).

```bash
cd bmw-x3-f25/launcher
./gradlew assembleDebug testDebugUnitTest
```

Wynikowy pakiet debugowy trafia do `app/build/outputs/apk/debug/app-debug.apk` (`applicationId`: `com.aistudio.ambercockpit.bmxkqr`, główna aktywność: `com.bmw.carlauncher.MainActivity`).
