# Monke Mod Manager — Android companion prototype

This is a native Android rebuild scaffold based on the uploaded MonkeModManager 1.3.1 source. It provides a touch UI for browsing GitHub releases and downloading release assets to the Android Downloads folder.

## Build an APK without a computer (GitHub Actions)

1. On your Android phone, open GitHub in a browser and sign in (or create an account).
2. Create a new **public or private repository** named `MonkeModManagerAndroid`.
3. Extract this ZIP on your phone. Open the extracted `MonkeModManagerAndroid` folder.
4. Upload the **contents** of that folder to the root of your GitHub repository. Make sure the `.github/workflows/build-apk.yml` file is included. If the GitHub mobile page cannot upload folders, use GitHub's browser site in desktop mode and upload the files/folders.
5. Open the repository's **Actions** tab. Select **Build Android APK**, then tap **Run workflow** if it has not started automatically.
6. Wait for the run to finish successfully. Open the completed run, scroll to **Artifacts**, and download `MonkeModManager-debug-apk`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Tap it to install. Android may ask you to allow installs from that browser or file manager.

The APK is a debug build, not a Play Store release. Only install it from the build you initiated in your own GitHub repository.

## Compatibility warning
The uploaded 2021 project is a Windows Forms application. Its bundled `mods.json` lists legacy PC/Steam Gorilla Tag mods and Windows-oriented BepInEx files. Those are **not Quest/Android mods** and must not be installed into the Quest game. This Android app intentionally does not import or auto-install that PC catalog.

## Current prototype scope
- Search one GitHub repository by `owner/name`.
- Display up to 20 published releases and their assets.
- Download selected assets using Android DownloadManager.
- Downloads are saved to the Android Downloads folder.
- No Quest mod installation, game patching, BMBF/MBF integration, or automatic dependency resolution is implemented.

Use only repositories that explicitly state Quest/Android compatibility. A Windows/Steam `.dll` or `.exe` is not made Quest-compatible by downloading it on Android.
