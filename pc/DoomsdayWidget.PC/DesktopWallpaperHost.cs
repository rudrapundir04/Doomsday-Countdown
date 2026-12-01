using System.Runtime.InteropServices;

namespace DoomsdayWidget.PC;

internal static class DesktopWallpaperHost
{
    private const uint ProgramManagerWorkerMessage = 0x052C;
    private const int SetWindowPositionShow = 0x0040;
    private const int SetWindowPositionNoZOrder = 0x0004;
    private const int GetWindowStyle = -16;
    private const long ChildWindowStyle = 0x40000000L;
    private const long PopupWindowStyle = unchecked((long)0x80000000);

    public static void AttachBehindIcons(nint windowHandle, int x, int y, int width, int height)
    {
        var programManager = FindWindow("Progman", null);
        if (programManager == nint.Zero)
        {
            throw new InvalidOperationException("Windows desktop host was not found.");
        }

        SendMessageTimeout(
            programManager,
            ProgramManagerWorkerMessage,
            nint.Zero,
            nint.Zero,
            0,
            1000,
            out _);

        var workerWindow = FindDesktopWorkerWindow();
        if (workerWindow == nint.Zero)
        {
            throw new InvalidOperationException("Windows desktop wallpaper host was not found.");
        }

        SetParent(windowHandle, workerWindow);
        var style = GetWindowLongPtr(windowHandle, GetWindowStyle).ToInt64();
        style = (style & ~PopupWindowStyle) | ChildWindowStyle;
        SetWindowLongPtr(windowHandle, GetWindowStyle, new nint(style));
        SetWindowPos(
            windowHandle,
            nint.Zero,
            x,
            y,
            width,
            height,
            SetWindowPositionShow | SetWindowPositionNoZOrder);
    }

    private static nint FindDesktopWorkerWindow()
    {
        nint workerWindow = nint.Zero;
        EnumWindows((topLevelWindow, _) =>
        {
            if (FindWindowEx(topLevelWindow, nint.Zero, "SHELLDLL_DefView", null) != nint.Zero)
            {
                workerWindow = FindWindowEx(nint.Zero, topLevelWindow, "WorkerW", null);
                return false;
            }

            return true;
        }, nint.Zero);

        return workerWindow;
    }

    private delegate bool EnumWindowsCallback(nint windowHandle, nint parameter);

    [DllImport("user32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern nint FindWindow(string className, string? windowName);

    [DllImport("user32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern nint FindWindowEx(
        nint parentHandle,
        nint childAfter,
        string className,
        string? windowName);

    [DllImport("user32.dll", SetLastError = true)]
    [return: MarshalAs(UnmanagedType.Bool)]
    private static extern bool EnumWindows(EnumWindowsCallback callback, nint parameter);

    [DllImport("user32.dll", SetLastError = true)]
    private static extern nint SendMessageTimeout(
        nint windowHandle,
        uint message,
        nint wParam,
        nint lParam,
        uint flags,
        uint timeout,
        out nint result);

    [DllImport("user32.dll", SetLastError = true)]
    private static extern nint SetParent(nint childHandle, nint newParentHandle);

    [DllImport("user32.dll", EntryPoint = "GetWindowLongPtrW", SetLastError = true)]
    private static extern nint GetWindowLongPtr(nint windowHandle, int index);

    [DllImport("user32.dll", EntryPoint = "SetWindowLongPtrW", SetLastError = true)]
    private static extern nint SetWindowLongPtr(nint windowHandle, int index, nint newValue);

    [DllImport("user32.dll", SetLastError = true)]
    [return: MarshalAs(UnmanagedType.Bool)]
    private static extern bool SetWindowPos(
        nint windowHandle,
        nint insertAfter,
        int x,
        int y,
        int width,
        int height,
        int flags);
}
