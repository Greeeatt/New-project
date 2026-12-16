# Safety rules for ADB, Fastboot and firmware operations

## Read-only first
Prefer adb devices, getprop, pm list packages, dumpsys, logcat, fastboot devices and fastboot getvar before any system modification. Commands run on a host PC unless an article explicitly says otherwise. Basic inspection usually needs an authorized ADB/fastboot transport and does not require root; some fields remain restricted by SELinux.

## Destructive operations
Bootloader unlock/relock, OTA sideload, package uninstall, slot changes, flash, erase, format, settings writes and modem operations can delete data or make Android unbootable. The app marks dangerous examples and does not provide generic partition-write commands for XT2527-3.

AOSP documents that bootloader unlocking normally triggers a factory reset. That does not prove that every Motorola SKU permits the standard command.

## Model isolation
Do not use firmware, boot images, modem data or recovery images from Moto G100 (2021), Moto G86, G86 Power or another XT2527 variant. Verify XT2527-3, region/software channel and exact build.

## Privacy
Before sharing logs, redact serial number, IMEI, IMSI, phone number, Wi-Fi/Bluetooth MAC, SSID/BSSID, cell IDs, account names, notification content, tokens and exact location.
