# Doomsday-Countdown

Android home screen countdown widget.

The widget displays months, days, hours, minutes, and seconds. Tap **CHANGE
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

The portable Windows desktop widget uses the same HD wallpaper and countdown.
Drag it to move it, click the countdown to turn per-second updates on or off,
and right-click for wallpaper options or to exit. It is built as a self-contained
Windows x64 app, so a separate .NET installation is not needed. Download
`New-DoomsdayWidget-PC.zip` from the latest successful
`Build Windows desktop widget` run in the repository's Actions tab, extract it,
and run `New-DoomsdayWidget-PC.exe`.
