# FilTarPro + FilTarView (by filmtarget)

Two apps in one repo.

- **FilTarPro** (`app/`): pro Camera2 filmmaking camera. Flat/Log, focus assist, LUT looks, aspect-ratio frame with bars, level meter, rack focus, gamepad, monitor extender.
- **FilTarView** (`view/`): install on a second phone/tablet. Shows FilTarPro's live view and controls it remotely (touch or PS4/PS5 controller).

FilTarPro also has an optional **Sony a6400 USB monitor** in Settings → Mirrorless Camera. It uses Android USB Host/PTP: connect the phone and camera with a data-capable OTG/USB cable, then set the a6400's USB Connection to **PC Remote**. In that screen, the phone displays the camera's USB live view, taps set the AF point, and the controls adjust exposure and other settings the camera reports. If FilTarView is connected, the USB live view is forwarded to it too. The a6400 PTP live-view stream is camera-generated JPEG preview, so its frame rate and resolution are limited by the camera's USB preview mode; it is not an HDMI capture feed.

## Build
Push to GitHub; Actions (`.github/workflows/build-apk.yml`) builds both. Download artifacts `FilTarPro-apk` and `FilTarView-apk`.
These are debug builds signed with the build machine's key. If Android refuses to install over your old copy, uninstall the old app first.

## 2.0.31
- **Sony lens calibration:** FilTarPro (Sony mode) -> Settings -> MIRRORLESS CAMERA -> SONY LENS CALIBRATION. It measures the lens through the live view and, once saved, FOCUS -> SYNC NEAR / SYNC FAR turns the slider into a focus-position control. The camera reports no focus position, so accuracy is estimated, not guaranteed. Slide fully to either end to re-sync. Sync again after autofocus or turning the focus ring. Calibrate per lens and zoom setting. Tested only against a simulated lens.
- **Autofocus after manual focus:** a tap (and AF PRESS / AF HOLD) switches the camera back to Continuous AF. The tap half-press is held longer.
- **Focus delay:** focus commands no longer get overtaken by live-view requests on the USB link.

## 2.0.30
- **Aspect ratio:** photos and video are saved cropped to the selected frame. Video that needs cropping goes through a GPU crop stage and is 8-bit (Full frame keeps 10-bit HDR). The ratio is locked while recording. RAW stays uncropped.
- **Photo exposure:** the shot reuses the preview's exposure; looks that only exist on the monitor are added to the saved JPEG.
- **Tap:** focuses and follows in auto focus, with no mark. **Hold 2 s:** saves mark A/B/C. **Focus slider:** SET 1-4 manual marks. **Hold 3 s** on a mark or its button to remove it.
- **Sony a6400:** ISO / shutter / aperture / EV are stepped like a dial and read back; WB; focus NEAR/FAR; card REC button in the Sony monitor window; TRACKING SETUP (focus mode, focus area, tracking method including App follow).

## Connect
1. In FilTarPro tap **MON** (top centre): note the address and PIN. Optionally switch Bluetooth link on.
2. Open FilTarView, pick the discovered device (or type address + PIN), Connect.
3. Wi-Fi/hotspot: both devices on the same network. Bluetooth: pair in Android settings first (slower, smaller picture).
