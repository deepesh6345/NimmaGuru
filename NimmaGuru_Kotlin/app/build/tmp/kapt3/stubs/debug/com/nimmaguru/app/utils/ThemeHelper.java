package com.nimmaguru.app.utils;

/**
 * Utility to manage application theme (Light/Dark).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\b\u001a\u00020\tJ\u0016\u0010\f\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/nimmaguru/app/utils/ThemeHelper;", "", "()V", "IS_DARK_MODE", "", "THEME_PREF", "applyTheme", "", "context", "Landroid/content/Context;", "isDarkMode", "", "setDarkMode", "isDark", "app_debug"})
public final class ThemeHelper {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String THEME_PREF = "NimmaGuruThemePrefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String IS_DARK_MODE = "is_dark_mode";
    @org.jetbrains.annotations.NotNull()
    public static final com.nimmaguru.app.utils.ThemeHelper INSTANCE = null;
    
    private ThemeHelper() {
        super();
    }
    
    public final void applyTheme(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    public final void setDarkMode(@org.jetbrains.annotations.NotNull()
    android.content.Context context, boolean isDark) {
    }
    
    public final boolean isDarkMode(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
}