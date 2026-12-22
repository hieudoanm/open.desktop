# Troubleshooting

## No applications appear in the launcher

- Confirm applications expose launcher activities.
- Pull the desktop context menu open with secondary click/long press and choose refresh.
- Reinstall or update the target application.
- Check whether the Android build restricts package visibility or home applications.

## An application does not launch

Some applications do not expose a normal launcher activity or may be restricted by Android. OpenDesktop reports unavailable launch activities instead of silently failing.

## No external display is detected

- Verify that the device hardware supports video output.
- Test another cable, dock or monitor input.
- Check whether the manufacturer requires a specific desktop mode or accessory.
- Open Android system display settings if available.
- Remember: USB-C does not guarantee DisplayPort Alternate Mode.

## The external display appears but windows do not behave like DeX

OpenDesktop's application-level presentation is not a privileged window manager. Real third-party window placement depends on Android or manufacturer desktop-windowing support.

## Files are not visible

- Choose a storage tree in the file manager.
- Confirm the tree still exists and the storage provider is available.
- Re-grant access if Android or the provider revoked the permission.
- OpenDesktop cannot bypass scoped-storage restrictions.

## Notifications are empty

Notification access is a special Android permission. Open Android's notification listener settings from the notification panel and explicitly enable OpenDesktop.

## Desktop settings were reset or icons disappeared

Check whether OpenDesktop data was cleared by Android or a device cleaner. Workspace shortcuts and positions are stored locally in application preferences; uninstalling or clearing app data removes them.

## Reporting bugs

Use the GitHub bug-report template and include device model, Android build, external-display state, reproduction steps and relevant logs with personal data removed.
