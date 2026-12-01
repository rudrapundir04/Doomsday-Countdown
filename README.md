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

The portable Windows desktop widget uses the same HD wallpaper and countdown.
The countdown stays outside its background panel, updates every second, and the
window keeps a 3:1 ratio. The wallpaper and timer have no customization
controls. Drag the widget to move it; it does not appear in the taskbar.
Download and run the standalone [New-DoomsdayWidget-PC.exe](https://github.com/rudrapundir04/Doomsday-Countdown/releases/latest/download/New-DoomsdayWidget-PC.exe).
It is a self-contained Windows x64 app and does not need a separate .NET
installation.
