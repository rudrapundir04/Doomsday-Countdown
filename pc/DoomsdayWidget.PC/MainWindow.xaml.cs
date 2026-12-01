using Microsoft.Win32;
using System.IO;
using System.Windows;
using System.Windows.Input;
using System.Windows.Media.Imaging;
using System.Windows.Threading;

namespace DoomsdayWidget.PC;

public partial class MainWindow : Window
{
    private static readonly DateTimeOffset TargetTime =
        new(2026, 12, 18, 5, 0, 0, TimeSpan.Zero);
    private static readonly string WallpaperDirectory = Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
        "DoomsdayWidget");
    private static readonly string CustomWallpaperPath = Path.Combine(
        WallpaperDirectory,
        "wallpaper");

    private readonly DispatcherTimer _timer;
    private bool _liveTimerEnabled;

    public MainWindow()
    {
        InitializeComponent();
        LoadWallpaper();
        UpdateCountdown();

        _timer = new DispatcherTimer { Interval = TimeSpan.FromSeconds(1) };
        _timer.Tick += (_, _) =>
        {
            if (_liveTimerEnabled || DateTime.Now.Second == 0)
            {
                UpdateCountdown();
            }
        };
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

    private void CountdownPanel_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
    {
        e.Handled = true;
    }

    private void CountdownPanel_MouseLeftButtonUp(object sender, MouseButtonEventArgs e)
    {
        e.Handled = true;
        var prompt = _liveTimerEnabled
            ? "The live timer is running. Turn it off?"
            : "Turn the live timer on? The countdown will update every second.";
        var result = MessageBox.Show(
            this,
            prompt,
            "Live timer",
            MessageBoxButton.YesNo,
            MessageBoxImage.Question);

        if (result == MessageBoxResult.Yes)
        {
            _liveTimerEnabled = !_liveTimerEnabled;
            UpdateCountdown();
        }
    }

    private void Window_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
    {
        if (e.ChangedButton == MouseButton.Left && e.ButtonState == MouseButtonState.Pressed)
        {
            DragMove();
        }
    }

    private void ChangeWallpaper_Click(object sender, RoutedEventArgs e)
    {
        var dialog = new OpenFileDialog
        {
            Title = "Choose a widget wallpaper",
            Filter = "Image files|*.png;*.jpg;*.jpeg;*.bmp;*.webp",
            CheckFileExists = true
        };
        if (dialog.ShowDialog(this) != true)
        {
            return;
        }

        try
        {
            var image = LoadBitmap(new Uri(dialog.FileName, UriKind.Absolute));
            Directory.CreateDirectory(WallpaperDirectory);
            var extension = Path.GetExtension(dialog.FileName);
            File.Copy(dialog.FileName, CustomWallpaperPath + extension, overwrite: true);
            foreach (var oldWallpaper in Directory.EnumerateFiles(WallpaperDirectory, "wallpaper.*"))
            {
                if (!string.Equals(
                        oldWallpaper,
                        CustomWallpaperPath + extension,
                        StringComparison.OrdinalIgnoreCase))
                {
                    File.Delete(oldWallpaper);
                }
            }
            WallpaperImage.Source = image;
        }
        catch (Exception exception) when (
            exception is IOException or UnauthorizedAccessException or NotSupportedException or FormatException)
        {
            MessageBox.Show(
                this,
                $"Couldn't load that wallpaper: {exception.Message}",
                "Wallpaper error",
                MessageBoxButton.OK,
                MessageBoxImage.Error);
        }
    }

    private void ResetWallpaper_Click(object sender, RoutedEventArgs e)
    {
        var wallpapers = Directory.Exists(WallpaperDirectory)
            ? Directory.EnumerateFiles(WallpaperDirectory, "wallpaper.*")
            : Array.Empty<string>();
        foreach (var wallpaper in wallpapers)
        {
            File.Delete(wallpaper);
        }

        LoadWallpaper();
    }

    private void Exit_Click(object sender, RoutedEventArgs e)
    {
        Close();
    }

    private void LoadWallpaper()
    {
        var customWallpaper = Directory.Exists(WallpaperDirectory)
            ? Directory.EnumerateFiles(WallpaperDirectory, "wallpaper.*").FirstOrDefault()
            : null;

        WallpaperImage.Source = customWallpaper is null
            ? LoadBitmap(new Uri("pack://application:,,,/doomsday_wallpaper.png", UriKind.Absolute))
            : LoadBitmap(new Uri(customWallpaper, UriKind.Absolute));
    }

    private static BitmapImage LoadBitmap(Uri uri)
    {
        var image = new BitmapImage();
        image.BeginInit();
        image.CacheOption = BitmapCacheOption.OnLoad;
        image.UriSource = uri;
        image.EndInit();
        image.Freeze();
        return image;
    }
}
