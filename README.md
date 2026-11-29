# Ai luncher

**Ai luncher** is an Android home-screen launcher prototype built with Kotlin and Jetpack Compose. It features a dark glass-inspired interface, app drawer, app search, configurable grid, theme accents, and developer information.

> Project status: early development / prototype. Some cards are illustrative UI only; see the feature notes below.

## Developer

- **Name:** khader abo salha
- **Email:** mankhader@gmail.com

## Features currently included

- Android `HOME` launcher activity (select it from Android's default Home app settings).
- Custom adaptive launcher icon.
- Installed-app discovery and launch using Android launcher intents.
- App drawer with live text filtering.
- Home screen with clock/date and a sample weather card.
- Bottom dock shortcuts for dialer, messaging, camera, and app drawer.
- Dark/light appearance toggle.
- Four accent colors.
- Configurable app grid columns (3, 4, or 5).
- Settings for clock, sample weather card, and app labels.
- About screen with developer name and email.
- Simple horizontal swipe between home and app drawer.

## Not implemented yet

The following should not be advertised as working features until they are developed and tested:

- Live weather data and location-aware forecasts.
- AI assistant or AI-powered search.
- Theme/icon marketplace and downloadable icon packs.
- Live wallpapers and 3D home-screen transitions.
- Configurable gesture actions.
- App lock, biometric protection, and hidden apps.
- Notification badges / unread counts.
- Cloud backup and restore.
- Music widgets and media controls.

## Requirements

- Android Studio (recent stable version).
- JDK 17.
- Android SDK Platform 35.
- Gradle 8.9 (the GitHub Actions workflow uses this version).

## Build locally

1. Clone this repository:
   ```bash
   git clone https://github.com/YOUR-USERNAME/AiLuncher.git
   cd AiLuncher
   ```
2. Open the project folder in Android Studio.
3. Allow Gradle sync to finish.
4. Connect an Android device or start an emulator.
5. Press **Run**.

To build a debug APK from a terminal with Gradle 8.9 installed:

```bash
gradle assembleDebug
```

The APK is created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Set as the default launcher

After installing the app, open Android Settings → Apps → Default apps → Home app, then choose **Ai luncher**. The exact menu names vary by Android manufacturer.

## Upload this project to GitHub

1. Create a new empty repository on GitHub, for example `AiLuncher`.
2. Extract this ZIP archive.
3. Open a terminal inside the extracted `AiLuncher` folder.
4. Run:

   ```bash
   git init
   git add .
   git commit -m "Initial release: Ai luncher 2.0"
   git branch -M main
   git remote add origin https://github.com/YOUR-USERNAME/AiLuncher.git
   git push -u origin main
   ```

   Replace `YOUR-USERNAME` with your GitHub username.

Alternatively, use GitHub's **Add file → Upload files** page and upload the extracted project contents.

## Continuous integration

A GitHub Actions workflow is included at `.github/workflows/android-build.yml`. It builds the debug variant whenever code is pushed or a pull request is opened, and uploads the APK as a workflow artifact.

## Privacy and permissions

The current prototype does not request runtime permissions or send user data to a remote server. The weather panel is sample content and is not a live forecast. Review the manifest and privacy disclosures again before adding network, location, notification, or other sensitive features.

## License

This project is distributed under the MIT License. See `LICENSE`.


## Build fix
The GitHub Actions Kotlin compilation error `Unresolved reference: border` is fixed by importing
`androidx.compose.foundation.border` in `MainActivity.kt`. Push this updated project to GitHub
to trigger a new build.
