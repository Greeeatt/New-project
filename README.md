# Motorola Moto G100 Pro — Technical Reference

Native offline Android technical encyclopedia for **Motorola moto g100 Pro, model XT2527-3**.

- Version 1.0.0
- Kotlin and native Android Views; no third-party runtime dependencies.
- Minimum Android 8.0 / API 26; target Android 15 / API 35.
- Offline JSON knowledge base bundled inside the APK.
- Floating overlay bubble, shuffled no-repeat article deck, search, categories, favourites, history and copyable ADB/Fastboot commands.
- No account, payment, ad SDK, tracker or network permission.

## Device identity and evidence

Lenovo identifies XT2527-3 as moto g100 Pro and lists MediaTek Dimensity 7300, 6.7-inch pOLED 2712×1220 at 120 Hz, 12 GB RAM / 256 GB storage, 6720 mAh battery and 30 W wired charging.

Official product information: https://item.lenovo.com.cn/product/1054573.html  
Official XT2527-3 manual/download page: https://m.lenovocare.com.cn/ProductDownloadList.aspx?productid=1054

Firmware-specific details such as unlock eligibility, partition layout, A/B behavior, init_boot, Camera2 levels, carrier IMS and GCam compatibility are not assumed. They must be checked on the current XT2527-3 build. Community observations are marked as such. Moto G100 (2021), Moto G86 and G86 Power are not treated as interchangeable.

## Install / use

1. Install the APK from the GitHub Actions artifact or release.
2. Open the app and tap **Плавающий круг**.
3. Grant **Display over other apps** permission.
4. Return to the app. A movable circular shortcut appears over other apps.
5. Tap it to remove the bubble and open the next article. To show it again, reopen the app and activate it again.

The app never kills other apps or processes. A foreground-service notification is shown while the bubble is active.

## Build

GitHub Actions validates all article JSON files, checks duplicate IDs and required fields, then builds an installable signed APK. The CI release build uses the Android debug signing key for sideload distribution. It is installable, but not a Play Store production signing identity.
