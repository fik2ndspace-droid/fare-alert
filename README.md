# Fare Alert

Fare Alert watches fare and destination text shown by the Lalamove Driver app and displays a non-interactive alert for matching jobs. It does not tap or accept jobs.

## Build and install

1. Open the **Actions** tab and select the latest **build** run.
2. After it finishes successfully, download the **apk** artifact and unzip it.
3. Open `app-debug.apk` on your Android phone and approve installing from that source if Android asks.
4. Open Fare Alert, set the minimum fare and optional comma-separated destination filters, and tap **Save**.
5. Tap **Open Accessibility settings**, enable Fare Alert, and approve Android's warning. If Android blocks enabling it, open **Settings > Apps > Fare Alert > menu > Allow restricted settings**, then enable it again.

Android 8.0 (API 26) or later is required. The accessibility service is restricted to the Lalamove Driver package configured in `src/main/res/xml/service.xml`. Because Actions creates a debug-signed APK, uninstall the previous build before installing a newer one.
