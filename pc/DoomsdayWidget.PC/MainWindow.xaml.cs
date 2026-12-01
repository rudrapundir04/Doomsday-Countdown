using System.Windows;
using System.Windows.Input;
using System.Windows.Threading;
using System.IO;
using System.Windows.Interop;

namespace DoomsdayWidget.PC;

public partial class MainWindow : Window
{
    private static readonly DateTimeOffset TargetTime =
        new(2026, 12, 18, 5, 0, 0, TimeSpan.Zero);

    private readonly DispatcherTimer _timer;
    private bool _maintainingAspectRatio;
    private readonly bool _liveWallpaperMode;

    public MainWindow()
    {
        InitializeComponent();
        var executablePath = Environment.ProcessPath ?? AppContext.BaseDirectory;
        _liveWallpaperMode = Path.GetFileNameWithoutExtension(executablePath)
            .Contains("LiveWallpaper", StringComparison.OrdinalIgnoreCase);
        WallpaperImage.Source = LoadBitmap(
            new Uri("pack://application:,,,/doomsday_wallpaper.png", UriKind.Absolute));
        UpdateCountdown();

        _timer = new DispatcherTimer { Interval = TimeSpan.FromSeconds(1) };
        _timer.Tick += (_, _) => UpdateCountdown();
        _timer.Start();

        if (_liveWallpaperMode)
        {
            Loaded += AttachAsDesktopWallpaper;
            ResizeMode = ResizeMode.NoResize;
            WindowStartupLocation = WindowStartupLocation.Manual;
            ContextMenu = null;
            WindowBorder.CornerRadius = new CornerRadius(0);
            WindowBorder.BorderThickness = new Thickness(0);
        }
    }

    private void UpdateCountdown()
    {
        var remaining = TargetTime - DateTimeOffset.UtcNow;
        if (remaining <= TimeSpan.Zero)
        {
            TitleText.Text = "DOOMSDAY IS HERE";
            SetValues(0, 0, 0, 0, 0);
            return;
        }

        var totalSeconds = (long)remaining.TotalSeconds;
        var totalMinutes = totalSeconds / 60;
        var totalHours = totalMinutes / 60;
        var totalDays = totalHours / 24;
        var months = totalDays / 30;
        var days = totalDays % 30;
        var hours = totalHours % 24;
        var minutes = totalMinutes % 60;
        var seconds = totalSeconds % 60;

        TitleText.Text = "DOOMSDAY IS COMING";
        SetValues(months, days, hours, minutes, seconds);
    }

    private void SetValues(long months, long days, long hours, long minutes, long seconds)
    {
        MonthsText.Text = months.ToString("D2");
        DaysText.Text = days.ToString("D2");
        HoursText.Text = hours.ToString("D2");
        MinutesText.Text = minutes.ToString("D2");
        SecondsText.Text = seconds.ToString("D2");
    }

    private void Window_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
    {
        if (!_liveWallpaperMode &&
            e.ChangedButton == MouseButton.Left &&
            e.ButtonState == MouseButtonState.Pressed)
        {
            DragMove();
        }
    }

    private void Window_SizeChanged(object sender, SizeChangedEventArgs e)
    {
        if (_maintainingAspectRatio ||
            e.PreviousSize.Width <= 0 ||
            e.PreviousSize.Height <= 0)
        {
            return;
        }

        _maintainingAspectRatio = true;
        try
        {
            var aspectRatio = _liveWallpaperMode
                ? LIVE_WALLPAPER_ASPECT_RATIO
                : ASPECT_RATIO;
            var widthChange = Math.Abs(e.NewSize.Width - e.PreviousSize.Width);
            var heightChange = Math.Abs(e.NewSize.Height - e.PreviousSize.Height);
            if (e.WidthChanged && (!e.HeightChanged || widthChange >= heightChange))
            {
                Height = ActualWidth / aspectRatio;
            }
            else if (e.HeightChanged)
            {
                Width = ActualHeight * aspectRatio;
            }
        }
        finally
        {
            _maintainingAspectRatio = false;
        }
    }

    private void AttachAsDesktopWallpaper(object? sender, RoutedEventArgs e)
    {
        var screenWidth = SystemParameters.PrimaryScreenWidth;
        var screenHeight = SystemParameters.PrimaryScreenHeight;
        Height = Math.Min(screenHeight, screenWidth / LIVE_WALLPAPER_ASPECT_RATIO);
        Width = Height * LIVE_WALLPAPER_ASPECT_RATIO;
        Left = (screenWidth - Width) / 2;
        Top = (screenHeight - Height) / 2;

        var windowHandle = new WindowInteropHelper(this).Handle;
        var source = HwndSource.FromHwnd(windowHandle)
            ?? throw new InvalidOperationException("The live wallpaper window is not available.");
        var scale = source.CompositionTarget?.TransformToDevice.M11 ?? 1.0;
        DesktopWallpaperHost.AttachBehindIcons(
            windowHandle,
            (int)Math.Round(Left * scale),
            (int)Math.Round(Top * scale),
            (int)Math.Round(Width * scale),
            (int)Math.Round(Height * scale));
    }

    private void Exit_Click(object sender, RoutedEventArgs e)
    {
        Close();
    }

    private static System.Windows.Media.Imaging.BitmapImage LoadBitmap(Uri uri)
    {
        var image = new System.Windows.Media.Imaging.BitmapImage();
        image.BeginInit();
        image.CacheOption = System.Windows.Media.Imaging.BitmapCacheOption.OnLoad;
        image.UriSource = uri;
        image.EndInit();
        image.Freeze();
        return image;
    }

    private const double ASPECT_RATIO = 3.0;
    private const double LIVE_WALLPAPER_ASPECT_RATIO = 16.0 / 9.0;
}
