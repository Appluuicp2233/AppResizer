package com.appresizer;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.DisplayMetrics;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class ConfigManager {

    public static final String PREFS_NAME = "appresizer_config";
    public static final String SELF_PACKAGE = "com.appresizer";
    public static final String GITHUB_REPO_URL = "https://github.com/Appluuicp2233/AppResizer";

    public static final String KEY_DEFAULT_DPI = "default_dpi";
    public static final String KEY_DEFAULT_WIDTH = "default_width";
    public static final String KEY_DEFAULT_HEIGHT = "default_height";
    public static final String KEY_KILL_METHOD = "kill_method";
    public static final String KEY_SHOW_SYSTEM = "show_system";
    public static final String KEY_SHOW_STATUS = "show_status";
    public static final String KEY_AGREED = "agreed";
    public static final String KEY_MODE_CHOSEN = "mode_chosen";
    public static final String KEY_DPI_METHOD = "dpi_method";
    public static final String KEY_FIRST_RUN = "first_run";
    public static final String KEY_FULLSCREEN_DIALOG = "fullscreen_dialog";
    public static final String KEY_LIST_MODE = "list_mode";
    public static final String KEY_LANG = "lang";
    public static final String KEY_APP_DPI = "app_dpi";

    public static final int LIST_MODE_SYSTEM = 0;
    public static final int LIST_MODE_ROOT = 1;

    // 语言选项：跟随系统 / 简体中文 / English / 日本語
    public static final String LANG_SYSTEM = "system";
    public static final String LANG_ZH = "zh";
    public static final String LANG_EN = "en";
    public static final String LANG_JA = "ja";

    public static final int PLACEHOLDER = 0;

    public static final int KILL_METHOD_FORCE = 0;
    public static final int KILL_METHOD_AM = 1;
    public static final int KILL_METHOD_NONE = 2;

    public static final int METHOD_CONFIGURATION = 0;
    public static final int METHOD_METRICS = 1;
    public static final int METHOD_RESOURCES_MANAGER = 2;
    public static final int METHOD_ACTIVITY = 3;
    public static final int METHOD_COMBINED = 4;

    public static final int METHOD_COUNT = 5;

    public static final int[] METHOD_VALUES = {
            METHOD_CONFIGURATION,
            METHOD_METRICS,
            METHOD_RESOURCES_MANAGER,
            METHOD_ACTIVITY,
            METHOD_COMBINED
    };

    public static final int DPI_MIN = 72;
    public static final int DPI_MAX = 960;
    public static final int DPI_STEP = 10;
    public static final int SIZE_MIN = 320;
    public static final int SIZE_MAX = 4320;

    private static ConfigManager instance;

    private final Context appContext;
    private final SharedPreferences prefs;

    private ConfigManager(Context context) {
        // 注意：在 Application.attachBaseContext 阶段 getApplicationContext() 仍为 null，
        // 直接使用会在启动第一帧抛出空指针导致闪退，这里必须做空值兜底。
        Context app = null;
        if (context != null) {
            try {
                app = context.getApplicationContext();
            } catch (Throwable ignored) {
                app = null;
            }
        }
        if (app == null) {
            app = context;
        }
        if (app == null) {
            throw new IllegalStateException("ConfigManager requires a non-null Context");
        }
        appContext = app;
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized ConfigManager get(Context context) {
        if (instance == null) {
            instance = new ConfigManager(context);
        }
        return instance;
    }

    /**
     * 启动阶段安全读取语言设置：不依赖 ConfigManager 单例，避免 attachBaseContext 早期初始化失败。
     */
    public static String safeReadLang(Context context) {
        if (context == null) {
            return LANG_SYSTEM;
        }
        try {
            String lang = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getString(KEY_LANG, LANG_SYSTEM);
            if (lang == null) {
                return LANG_SYSTEM;
            }
            if (LANG_ZH.equals(lang) || LANG_EN.equals(lang) || LANG_JA.equals(lang)) {
                return lang;
            }
            return LANG_SYSTEM;
        } catch (Throwable ignored) {
            return LANG_SYSTEM;
        }
    }

    /**
     * 本应用自身的界面密度（只影响本应用界面）。0 表示跟随系统当前 DPI。
     */
    public int getAppDpi() {
        return prefs.getInt(KEY_APP_DPI, 0);
    }

    public void setAppDpi(int dpi) {
        prefs.edit().putInt(KEY_APP_DPI, dpi).commit();
        makeReadable();
    }

    /**
     * 启动阶段安全读取本应用自身密度，不依赖 ConfigManager 单例。
     */
    public static int safeReadAppDpi(Context context) {
        if (context == null) {
            return 0;
        }
        try {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_APP_DPI, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public int getDefaultDpi() {
        return prefs.getInt(KEY_DEFAULT_DPI, PLACEHOLDER);
    }

    public void setDefaultDpi(int dpi) {
        prefs.edit().putInt(KEY_DEFAULT_DPI, dpi).commit();
        makeReadable();
    }

    public int getDefaultWidth() {
        return prefs.getInt(KEY_DEFAULT_WIDTH, PLACEHOLDER);
    }

    public void setDefaultWidth(int width) {
        prefs.edit().putInt(KEY_DEFAULT_WIDTH, width).commit();
        makeReadable();
    }

    public int getDefaultHeight() {
        return prefs.getInt(KEY_DEFAULT_HEIGHT, PLACEHOLDER);
    }

    public void setDefaultHeight(int height) {
        prefs.edit().putInt(KEY_DEFAULT_HEIGHT, height).commit();
        makeReadable();
    }

    public int getKillMethod() {
        return prefs.getInt(KEY_KILL_METHOD, KILL_METHOD_FORCE);
    }

    public void setKillMethod(int method) {
        prefs.edit().putInt(KEY_KILL_METHOD, method).commit();
        makeReadable();
    }

    public int getDpiMethod() {
        return prefs.getInt(KEY_DPI_METHOD, METHOD_CONFIGURATION);
    }

    public void setDpiMethod(int method) {
        prefs.edit().putInt(KEY_DPI_METHOD, method).commit();
        makeReadable();
    }

    public boolean isShowSystem() {
        return prefs.getBoolean(KEY_SHOW_SYSTEM, false);
    }

    public void setShowSystem(boolean show) {
        prefs.edit().putBoolean(KEY_SHOW_SYSTEM, show).commit();
        makeReadable();
    }

    public boolean isShowStatus() {
        return prefs.getBoolean(KEY_SHOW_STATUS, true);
    }

    public void setShowStatus(boolean show) {
        prefs.edit().putBoolean(KEY_SHOW_STATUS, show).commit();
        makeReadable();
    }

    public boolean isFullscreenDialog() {
        return prefs.getBoolean(KEY_FULLSCREEN_DIALOG, false);
    }

    public void setFullscreenDialog(boolean fullscreen) {
        prefs.edit().putBoolean(KEY_FULLSCREEN_DIALOG, fullscreen).commit();
        makeReadable();
    }

    public int getListMode() {
        return prefs.getInt(KEY_LIST_MODE, LIST_MODE_SYSTEM);
    }

    public void setListMode(int mode) {
        prefs.edit().putInt(KEY_LIST_MODE, mode).commit();
        makeReadable();
    }

    public String getLang() {
        return prefs.getString(KEY_LANG, LANG_SYSTEM);
    }

    public void setLang(String lang) {
        prefs.edit().putString(KEY_LANG, lang).commit();
        makeReadable();
    }

    public boolean isAgreed() {
        return prefs.getBoolean(KEY_AGREED, false);
    }

    public void setAgreed(boolean agreed) {
        prefs.edit().putBoolean(KEY_AGREED, agreed).commit();
        makeReadable();
    }

    public boolean isModeChosen() {
        return prefs.getBoolean(KEY_MODE_CHOSEN, false);
    }

    public void setModeChosen(boolean chosen) {
        prefs.edit().putBoolean(KEY_MODE_CHOSEN, chosen).commit();
        makeReadable();
    }

    public boolean isFirstRun() {
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }

    public void setFirstRun(boolean firstRun) {
        prefs.edit().putBoolean(KEY_FIRST_RUN, firstRun).commit();
        makeReadable();
    }

    public int getDpi(String packageName) {
        return prefs.getInt("dpi_" + packageName, PLACEHOLDER);
    }

    public int getWidth(String packageName) {
        return prefs.getInt("width_" + packageName, PLACEHOLDER);
    }

    public int getHeight(String packageName) {
        return prefs.getInt("height_" + packageName, PLACEHOLDER);
    }

    public int getMethod(String packageName) {
        return prefs.getInt("method_" + packageName, -1);
    }

    public boolean isConfigured(String packageName) {
        return getDpi(packageName) > 0 || getWidth(packageName) > 0 || getHeight(packageName) > 0;
    }

    public void saveConfig(String packageName, int dpi, int width, int height, int method) {
        prefs.edit()
                .putInt("dpi_" + packageName, dpi)
                .putInt("width_" + packageName, width)
                .putInt("height_" + packageName, height)
                .putInt("method_" + packageName, method)
                .commit();
        makeReadable();
    }

    public void reset(String packageName) {
        prefs.edit()
                .remove("dpi_" + packageName)
                .remove("width_" + packageName)
                .remove("height_" + packageName)
                .remove("method_" + packageName)
                .commit();
        makeReadable();
    }

    // ===================== 配置导出 / 导入 =====================

    public static final String BACKUP_APP_TAG = "AppResizer";
    public static final int BACKUP_SCHEMA = 1;

    /**
     * 将全部「全局设置 + 各应用配置」打包为 JSON 文本。
     */
    public String exportJson() {
        try {
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("app", BACKUP_APP_TAG);
            root.put("schema", BACKUP_SCHEMA);
            root.put("version", appVersionName());
            root.put("exported_at", new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
                    .format(new java.util.Date()));

            org.json.JSONObject settings = new org.json.JSONObject();
            settings.put(KEY_DEFAULT_DPI, getDefaultDpi());
            settings.put(KEY_DEFAULT_WIDTH, getDefaultWidth());
            settings.put(KEY_DEFAULT_HEIGHT, getDefaultHeight());
            settings.put(KEY_DPI_METHOD, getDpiMethod());
            settings.put(KEY_KILL_METHOD, getKillMethod());
            settings.put(KEY_LIST_MODE, getListMode());
            settings.put(KEY_SHOW_SYSTEM, isShowSystem());
            settings.put(KEY_SHOW_STATUS, isShowStatus());
            settings.put(KEY_LANG, getLang());
            root.put("settings", settings);

            java.util.TreeSet<String> packages = collectPackages();
            org.json.JSONArray apps = new org.json.JSONArray();
            for (String pkg : packages) {
                if (pkg == null || pkg.isEmpty()) {
                    continue;
                }
                org.json.JSONObject item = new org.json.JSONObject();
                item.put("package", pkg);
                item.put("dpi", getDpi(pkg));
                item.put("width", getWidth(pkg));
                item.put("height", getHeight(pkg));
                item.put("method", getMethod(pkg));
                apps.put(item);
            }
            root.put("apps", apps);
            return root.toString(2);
        } catch (Throwable throwable) {
            return null;
        }
    }

    private java.util.TreeSet<String> collectPackages() {
        java.util.TreeSet<String> result = new java.util.TreeSet<String>();
        try {
            for (String key : prefs.getAll().keySet()) {
                if (key == null) {
                    continue;
                }
                if (key.startsWith("dpi_")) {
                    result.add(key.substring("dpi_".length()));
                } else if (key.startsWith("width_")) {
                    result.add(key.substring("width_".length()));
                } else if (key.startsWith("height_")) {
                    result.add(key.substring("height_".length()));
                } else if (key.startsWith("method_")) {
                    result.add(key.substring("method_".length()));
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private String appVersionName() {
        try {
            return appContext.getPackageManager().getPackageInfo(appContext.getPackageName(), 0).versionName;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * 导入 JSON 备份。
     * 同名应用的配置与全局设置会被覆盖，其余应用保持不变；协议同意状态、首次运行标记等不受影响。
     *
     * @return int[]{应用数量, 全局设置数量}
     * @throws IllegalArgumentException 备份内容无效
     */
    public int[] importJson(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("empty");
        }
        try {
            org.json.JSONObject root = new org.json.JSONObject(text);
            if (!root.has("apps") && !root.has("settings")) {
                throw new IllegalArgumentException("not a backup");
            }
            SharedPreferences.Editor editor = prefs.edit();
            int settingCount = 0;
            org.json.JSONObject settings = root.optJSONObject("settings");
            if (settings != null) {
                int dpi = clamp(settings.optInt(KEY_DEFAULT_DPI, 0), 0, DPI_MAX);
                if (dpi != 0 && (dpi < DPI_MIN || dpi > DPI_MAX)) {
                    dpi = 0;
                }
                editor.putInt(KEY_DEFAULT_DPI, dpi);
                editor.putInt(KEY_DEFAULT_WIDTH, validSize(settings.optInt(KEY_DEFAULT_WIDTH, 0)));
                editor.putInt(KEY_DEFAULT_HEIGHT, validSize(settings.optInt(KEY_DEFAULT_HEIGHT, 0)));
                int method = settings.optInt(KEY_DPI_METHOD, METHOD_CONFIGURATION);
                editor.putInt(KEY_DPI_METHOD, (method >= 0 && method < METHOD_COUNT) ? method : METHOD_CONFIGURATION);
                int kill = settings.optInt(KEY_KILL_METHOD, KILL_METHOD_FORCE);
                editor.putInt(KEY_KILL_METHOD, (kill >= 0 && kill <= KILL_METHOD_NONE) ? kill : KILL_METHOD_FORCE);
                int listMode = settings.optInt(KEY_LIST_MODE, LIST_MODE_SYSTEM);
                editor.putInt(KEY_LIST_MODE, listMode == LIST_MODE_ROOT ? LIST_MODE_ROOT : LIST_MODE_SYSTEM);
                editor.putBoolean(KEY_SHOW_SYSTEM, settings.optBoolean(KEY_SHOW_SYSTEM, isShowSystem()));
                editor.putBoolean(KEY_SHOW_STATUS, settings.optBoolean(KEY_SHOW_STATUS, isShowStatus()));
                String lang = settings.optString(KEY_LANG, getLang());
                if (!LANG_ZH.equals(lang) && !LANG_EN.equals(lang) && !LANG_JA.equals(lang)) {
                    lang = LANG_SYSTEM;
                }
                editor.putString(KEY_LANG, lang);
                settingCount = 9;
            }

            int appCount = 0;
            org.json.JSONArray apps = root.optJSONArray("apps");
            if (apps != null) {
                for (int i = 0; i < apps.length(); i++) {
                    org.json.JSONObject item = apps.optJSONObject(i);
                    if (item == null) {
                        continue;
                    }
                    String pkg = item.optString("package", "");
                    if (pkg.isEmpty() || pkg.indexOf('/') >= 0 || pkg.indexOf(' ') >= 0) {
                        continue;
                    }
                    int dpi = item.optInt("dpi", 0);
                    if (dpi != 0 && (dpi < DPI_MIN || dpi > DPI_MAX)) {
                        dpi = 0;
                    }
                    int width = validSize(item.optInt("width", 0));
                    int height = validSize(item.optInt("height", 0));
                    int method = item.optInt("method", -1);
                    if (method < -1 || method >= METHOD_COUNT) {
                        method = -1;
                    }
                    editor.putInt("dpi_" + pkg, dpi);
                    editor.putInt("width_" + pkg, width);
                    editor.putInt("height_" + pkg, height);
                    editor.putInt("method_" + pkg, method);
                    appCount++;
                }
            }
            if (appCount == 0 && settingCount == 0) {
                throw new IllegalArgumentException("empty backup");
            }
            editor.commit();
            makeReadable();
            return new int[]{appCount, settingCount};
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Throwable throwable) {
            throw new IllegalArgumentException("invalid backup");
        }
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private static int validSize(int value) {
        if (value == 0) {
            return 0;
        }
        if (value < SIZE_MIN || value > SIZE_MAX) {
            return 0;
        }
        return value;
    }

    public File getPrefsFile() {
        return new File(appContext.getApplicationInfo().dataDir, "shared_prefs/" + PREFS_NAME + ".xml");
    }

    public File getMirrorFile() {
        return new File(appContext.getFilesDir(), "appresizer.conf");
    }

    public void writeMirror() {
        try {
            File file = getMirrorFile();
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            StringBuilder builder = new StringBuilder();
            for (java.util.Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
                Object value = entry.getValue();
                if (value == null) {
                    continue;
                }
                builder.append(entry.getKey()).append('=').append(String.valueOf(value)).append('\n');
            }
            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            out.write(builder.toString().getBytes("UTF-8"));
            out.flush();
            out.close();
            String path = file.getAbsolutePath();
            String dir = parent != null ? parent.getAbsolutePath() : path;
            ShellUtils.execRoot("chmod 755 " + dir + " ; chmod 644 " + path);
        } catch (Throwable ignored) {
        }
    }

    public void makeReadable() {
        // 全部放到后台线程执行，避免 su -c chmod 与文件写入阻塞主线程导致界面卡顿。
        final File file = getPrefsFile();
        final String dataDir = appContext.getApplicationInfo().dataDir;
        final String sharedPrefs = file.getParentFile() != null ? file.getParentFile().getAbsolutePath() : null;
        final String filePath = file.getAbsolutePath();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    writeMirror();
                } catch (Throwable ignored) {
                }
                if (!file.exists()) {
                    return;
                }
                try {
                    ShellUtils.execRoot("chmod 755 " + dataDir
                            + " ; chmod 755 " + sharedPrefs
                            + " ; chmod 644 " + filePath);
                } catch (Throwable ignored) {
                }
            }
        }).start();
    }

    public static int readOriginalDpi() {
        String[] files = {"/system/build.prop", "/vendor/build.prop", "/default.prop"};
        for (String path : files) {
            int dpi = readDensityFrom(path);
            if (dpi > 0) {
                return dpi;
            }
        }
        ShellUtils.Result result = ShellUtils.execRoot("getprop ro.sf.lcd_density");
        if (result.ok()) {
            String value = result.output.trim();
            try {
                int dpi = Integer.parseInt(value);
                if (dpi > 0) {
                    return dpi;
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static int readDensityFrom(String path) {
        BufferedReader reader = null;
        try {
            File file = new File(path);
            if (!file.exists()) {
                return 0;
            }
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#")) {
                    continue;
                }
                int index = line.indexOf("ro.sf.lcd_density=");
                if (index < 0) {
                    continue;
                }
                String value = line.substring(index + "ro.sf.lcd_density=".length()).trim();
                int dpi = Integer.parseInt(value);
                if (dpi > 0) {
                    return dpi;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }

    public int getSystemDpi() {
        int original = readOriginalDpi();
        if (original > 0) {
            return original;
        }
        DisplayMetrics metrics = android.content.res.Resources.getSystem().getDisplayMetrics();
        return metrics.densityDpi;
    }

    public DisplayMetrics getSystemMetrics() {
        return android.content.res.Resources.getSystem().getDisplayMetrics();
    }
}
