# Doomsday-Countdown

Android home screen countdown widget.

The widget displays months, days, hours, minutes, and seconds. Tap the
wallpaper area of the widget to choose an image from your phone. The original
image is displayed without downscaling; a small translucent panel sits behind
the countdown numbers for readability. The default wallpaper is the image in
`app/src/main/res/drawable-nodpi/doomsday_wallpaper.png`. Tap the countdown to
choose whether to turn the live timer on or off. Android asks for notification
permission when enabling per-second updates because the live timer runs as a
foreground service and uses more battery.

## Download the APK

Download and install [New-DoomsdayWidget.apk](./New-DoomsdayWidget.apk). The APK
is also included when downloading this repository as a ZIP file.

## Windows PC version

The portable Windows widget uses the same HD wallpaper and countdown. It keeps
a 3:1 ratio, updates every second, and has no taskbar icon. Download and run
[New-DoomsdayWidget-PC.exe](https://github.com/rudrapundir04/Doomsday-Countdown/releases/latest/download/New-DoomsdayWidget-PC.exe).

For a live desktop wallpaper, run
[New-DoomsdayLiveWallpaper-PC.exe](https://github.com/rudrapundir04/Doomsday-Countdown/releases/latest/download/New-DoomsdayLiveWallpaper-PC.exe).
It uses the same wallpaper and continuously updating countdown in a 16:9
desktop layer, with no taskbar icon. The widget and live wallpaper are separate
executables, so you can keep using the widget as well. Both are self-contained
Windows x64 apps and need no separate .NET installation.
