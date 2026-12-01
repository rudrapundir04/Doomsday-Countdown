using System.Windows;
using System.Windows.Input;
using System.Windows.Threading;

namespace DoomsdayWidget.PC;

public partial class MainWindow : Window
{
    private static readonly DateTimeOffset TargetTime =
        new(2026, 12, 18, 5, 0, 0, TimeSpan.Zero);

    private readonly DispatcherTimer _timer;
    private bool _maintainingAspectRatio;

    public MainWindow()
    {
        InitializeComponent();
        using var wallpaperStream = typeof(MainWindow).Assembly
            .GetManifestResourceStream("doomsday_wallpaper.png")
            ?? throw new InvalidOperationException("The bundled wallpaper resource is missing.");
        var wallpaper = new System.Windows.Media.Imaging.BitmapImage();
        wallpaper.BeginInit();
        wallpaper.CacheOption = System.Windows.Media.Imaging.BitmapCacheOption.OnLoad;
        wallpaper.StreamSource = wallpaperStream;
        wallpaper.EndInit();
        wallpaper.Freeze();
        WallpaperImage.Source = wallpaper;
        UpdateCountdown();

        _timer = new DispatcherTimer { Interval = TimeSpan.FromSeconds(1) };
        _timer.Tick += (_, _) => UpdateCountdown();
        _timer.Start();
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
        if (e.ChangedButton == MouseButton.Left && e.ButtonState == MouseButtonState.Pressed)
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
            var widthChange = Math.Abs(e.NewSize.Width - e.PreviousSize.Width);
            var heightChange = Math.Abs(e.NewSize.Height - e.PreviousSize.Height);
            if (e.WidthChanged && (!e.HeightChanged || widthChange >= heightChange))
            {
                Height = ActualWidth / ASPECT_RATIO;
            }
            else if (e.HeightChanged)
            {
                Width = ActualHeight * ASPECT_RATIO;
            }
        }
        finally
        {
            _maintainingAspectRatio = false;
        }
    }

    private void Exit_Click(object sender, RoutedEventArgs e)
    {
        Close();
    }

    private const double ASPECT_RATIO = 3.0;
}
