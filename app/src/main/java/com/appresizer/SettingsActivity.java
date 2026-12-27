package com.appresizer;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.widget.SwitchCompat;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SettingsActivity extends BaseActivity {

    private static final int REQ_EXPORT = 2001;
    private static final int REQ_IMPORT = 2002;
    private static final int MAX_IMPORT_BYTES = 2 * 1024 * 1024;
    private static final String MIME_JSON = "application/json";

    private ConfigManager configManager;
    private TextView defaultDpiValue;
    private TextView defaultWidthValue;
    private TextView defaultHeightValue;
    private TextView dpiMethodValue;
    private TextView killMethodValue;
    private TextView listModeValue;
    private TextView languageValue;
    private TextView appDpiValue;
    private SwitchCompat showSystemSwitch;

    private static final String[] LANG_VALUES = {
            ConfigManager.LANG_SYSTEM,
            ConfigManager.LANG_ZH,
            ConfigManager.LANG_EN,
            ConfigManager.LANG_JA
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configManager = ConfigManager.get(this);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.title_settings);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        defaultDpiValue = (TextView) findViewById(R.id.settings_default_dpi_value);
        defaultWidthValue = (TextView) findViewById(R.id.settings_default_width_value);
        defaultHeightValue = (TextView) findViewById(R.id.settings_default_height_value);
        dpiMethodValue = (TextView) findViewById(R.id.settings_dpi_method_value);
        killMethodValue = (TextView) findViewById(R.id.settings_kill_method_value);
        listModeValue = (TextView) findViewById(R.id.settings_list_mode_value);
        languageValue = (TextView) findViewById(R.id.settings_language_value);
        appDpiValue = (TextView) findViewById(R.id.settings_app_dpi_value);
        showSystemSwitch = (SwitchCompat) findViewById(R.id.settings_show_system_switch);

        findViewById(R.id.settings_default_dpi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogUtils.showNumberDialog(SettingsActivity.this, R.string.default_dpi_reference,
                        configManager.getDefaultDpi(), ConfigManager.DPI_MIN, ConfigManager.DPI_MAX,
                        new DialogUtils.OnNumberResult() {
                            @Override
                            public void onResult(int value) {
                                configManager.setDefaultDpi(value);
                                refresh();
                            }
                        });
            }
        });

        findViewById(R.id.settings_default_width).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogUtils.showNumberDialog(SettingsActivity.this, R.string.default_width_reference,
                        configManager.getDefaultWidth(), ConfigManager.SIZE_MIN, ConfigManager.SIZE_MAX,
                        new DialogUtils.OnNumberResult() {
                            @Override
                            public void onResult(int value) {
                                configManager.setDefaultWidth(value);
                                refresh();
                            }
                        });
            }
        });

        findViewById(R.id.settings_default_height).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogUtils.showNumberDialog(SettingsActivity.this, R.string.default_height_reference,
                        configManager.getDefaultHeight(), ConfigManager.SIZE_MIN, ConfigManager.SIZE_MAX,
                        new DialogUtils.OnNumberResult() {
                            @Override
                            public void onResult(int value) {
                                configManager.setDefaultHeight(value);
                                refresh();
                            }
                        });
            }
        });

        findViewById(R.id.settings_dpi_method).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMethodDialog();
            }
        });

        findViewById(R.id.settings_kill_method).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showKillDialog();
            }
        });

        findViewById(R.id.settings_list_mode).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showListModeDialog();
            }
        });

        findViewById(R.id.settings_language).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLanguageDialog();
            }
        });

        findViewById(R.id.settings_app_dpi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int systemDpi = 320;
                try {
                    systemDpi = android.content.res.Resources.getSystem().getDisplayMetrics().densityDpi;
                } catch (Throwable ignored) {
                }
                int current = configManager.getAppDpi();
                int initial = current > 0 ? current : systemDpi;
                DialogUtils.showAppDpiDialog(SettingsActivity.this, initial, new DialogUtils.OnNumberResult() {
                    @Override
                    public void onResult(int value) {
                        configManager.setAppDpi(value);
                        toast(getString(R.string.app_dpi_restart_tip));
                        restartSelf();
                    }
                });
            }
        });

        findViewById(R.id.settings_export).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startExport();
            }
        });

        findViewById(R.id.settings_import).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startImport();
            }
        });

        showSystemSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                configManager.setShowSystem(isChecked);
            }
        });
        findViewById(R.id.settings_show_system).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSystemSwitch.setChecked(!showSystemSwitch.isChecked());
            }
        });

        refresh();
    }

    private void refresh() {
        int dpi = configManager.getDefaultDpi();
        defaultDpiValue.setText(dpi > 0 ? String.valueOf(dpi) : getString(R.string.unconfigured));
        int width = configManager.getDefaultWidth();
        defaultWidthValue.setText(width > 0 ? String.valueOf(width) : getString(R.string.unconfigured));
        int height = configManager.getDefaultHeight();
        defaultHeightValue.setText(height > 0 ? String.valueOf(height) : getString(R.string.unconfigured));
        dpiMethodValue.setText(methodName(configManager.getDpiMethod()));
        killMethodValue.setText(killName(configManager.getKillMethod()));
        listModeValue.setText(configManager.getListMode() == ConfigManager.LIST_MODE_ROOT
                ? getString(R.string.list_mode_root) : getString(R.string.list_mode_system));
        languageValue.setText(langName(configManager.getLang()));
        int appDpi = configManager.getAppDpi();
        appDpiValue.setText(appDpi > 0 ? String.valueOf(appDpi) : getString(R.string.app_dpi_follow_system));
        showSystemSwitch.setChecked(configManager.isShowSystem());
    }

    private String[] langNames() {
        return new String[]{
                getString(R.string.language_system),
                getString(R.string.language_zh),
                getString(R.string.language_en),
                getString(R.string.language_ja)
        };
    }

    private int langIndex(String lang) {
        for (int i = 0; i < LANG_VALUES.length; i++) {
            if (LANG_VALUES[i].equals(lang)) {
                return i;
            }
        }
        return 0;
    }

    private String langName(String lang) {
        return langNames()[langIndex(lang)];
    }

    /** 重启本应用（先排一个启动 Intent，再结束当前进程）。 */
    private void restartSelf() {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            android.app.PendingIntent pending = android.app.PendingIntent.getActivity(
                    this, 0, intent, android.app.PendingIntent.FLAG_CANCEL_CURRENT);
            android.app.AlarmManager alarm = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarm != null) {
                alarm.set(android.app.AlarmManager.RTC, System.currentTimeMillis() + 500, pending);
            }
        } catch (Throwable ignored) {
        }
        try {
            finish();
        } catch (Throwable ignored) {
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private void showLanguageDialog() {
        final String[] names = langNames();
        int checked = langIndex(configManager.getLang());
        DialogUtils.showChoice(this, R.string.language, names, checked, new DialogUtils.OnNumberResult() {
            @Override
            public void onResult(int value) {
                configManager.setLang(LANG_VALUES[value]);
                // 切换语言后重启整个应用，保证所有界面立即使用新语言。
                restartSelf();
            }
        });
    }

    private String methodName(int value) {
        String[] names = getResources().getStringArray(R.array.dpi_method_names);
        for (int i = 0; i < ConfigManager.METHOD_VALUES.length; i++) {
            if (ConfigManager.METHOD_VALUES[i] == value) {
                return names[i];
            }
        }
        return names[0];
    }

    private String killName(int value) {
        String[] names = getResources().getStringArray(R.array.kill_method_names);
        if (value >= 0 && value < names.length) {
            return names[value];
        }
        return names[0];
    }

    private void showMethodDialog() {
        String[] names = getResources().getStringArray(R.array.dpi_method_names);
        int checked = 0;
        int current = configManager.getDpiMethod();
        for (int i = 0; i < ConfigManager.METHOD_VALUES.length; i++) {
            if (ConfigManager.METHOD_VALUES[i] == current) {
                checked = i;
            }
        }
        DialogUtils.showChoice(this, R.string.select_mode_title, names, checked, new DialogUtils.OnNumberResult() {
            @Override
            public void onResult(int value) {
                configManager.setDpiMethod(ConfigManager.METHOD_VALUES[value]);
                refresh();
            }
        });
    }

    private void showKillDialog() {
        String[] names = getResources().getStringArray(R.array.kill_method_names);
        int checked = configManager.getKillMethod();
        if (checked < 0 || checked >= names.length) {
            checked = 0;
        }
        DialogUtils.showChoice(this, R.string.kill_method, names, checked, new DialogUtils.OnNumberResult() {
            @Override
            public void onResult(int value) {
                configManager.setKillMethod(value);
                refresh();
            }
        });
    }

    private void showListModeDialog() {
        final String[] names = {
                getString(R.string.list_mode_system),
                getString(R.string.list_mode_root)
        };
        int checked = configManager.getListMode() == ConfigManager.LIST_MODE_ROOT ? 1 : 0;
        DialogUtils.showChoice(this, R.string.select_list_mode_title, names, checked, new DialogUtils.OnNumberResult() {
            @Override
            public void onResult(int value) {
                configManager.setListMode(value == 1 ? ConfigManager.LIST_MODE_ROOT : ConfigManager.LIST_MODE_SYSTEM);
                refresh();
            }
        });
    }

    // ===================== 配置导出 / 导入 =====================

    private void startExport() {
        try {
            String json = configManager.exportJson();
            if (json == null) {
                toast(getString(R.string.export_failed));
                return;
            }
            String name = backupFileName();
            // 先写入应用私有目录下的 exports 文件夹，再通过系统分享面板交给用户选择应用，
            // 与导入配置一样使用应用选择器：MT 管理器、文件管理器等第三方应用都能接收。
            java.io.File dir = new java.io.File(getExternalFilesDir(null) != null
                    ? getExternalFilesDir(null) : getFilesDir(), "exports");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            java.io.File file = new java.io.File(dir, name);
            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            out.write(json.getBytes("UTF-8"));
            out.flush();
            out.close();

            Uri uri = android.support.v4.content.FileProvider.getUriForFile(
                    this, "com.appresizer.fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("*/*");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_TEXT, json);
            send.putExtra(Intent.EXTRA_SUBJECT, name);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send, getString(R.string.settings_export_title));
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(chooser);
        } catch (Throwable throwable) {
            // 没有任何应用可接收时，退回到直接保存到应用目录。
            exportToAppDir();
        }
    }

    private String backupFileName() {
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        return "appresizer-backup-" + stamp + ".json";
    }

    /**
     * 兜底：保存到应用专属目录 /sdcard/Android/data/com.appresizer/files/exports/。
     */
    private void exportToAppDir() {
        try {
            String json = configManager.exportJson();
            if (json == null) {
                toast(getString(R.string.export_failed));
                return;
            }
            java.io.File dir = new java.io.File(getExternalFilesDir(null) != null
                    ? getExternalFilesDir(null) : getFilesDir(), "exports");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            java.io.File file = new java.io.File(dir, backupFileName());
            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            out.write(json.getBytes("UTF-8"));
            out.flush();
            out.close();
            ToastUtils.show(this, getString(R.string.export_saved_to, file.getAbsolutePath()), Toast.LENGTH_LONG);
        } catch (Throwable throwable) {
            toast(getString(R.string.export_failed));
        }
    }

    private void startImport() {
        try {
            // 使用 ACTION_GET_CONTENT：系统文件选择器、MT 管理器、ES 文件浏览器等第三方
            // 文件管理类应用都能响应；ACTION_OPEN_DOCUMENT 只有支持 SAF 的应用才出现。
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("*/*");
            Intent chooser = Intent.createChooser(pick, getString(R.string.settings_import_title));
            startActivityForResult(chooser, REQ_IMPORT);
        } catch (Throwable throwable) {
            try {
                Intent fallback = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                fallback.addCategory(Intent.CATEGORY_OPENABLE);
                fallback.setType("*/*");
                startActivityForResult(fallback, REQ_IMPORT);
            } catch (Throwable ignored) {
                toast(getString(R.string.import_read_failed));
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Uri uri = data.getData();
        if (requestCode == REQ_EXPORT) {
            handleExport(uri);
        } else if (requestCode == REQ_IMPORT) {
            handleImport(uri);
        }
    }

    private void handleExport(Uri uri) {
        try {
            String json = configManager.exportJson();
            if (json == null) {
                toast(getString(R.string.export_failed));
                return;
            }
            OutputStream out = getContentResolver().openOutputStream(uri, "wt");
            if (out == null) {
                toast(getString(R.string.export_failed));
                return;
            }
            byte[] bytes = json.getBytes("UTF-8");
            out.write(bytes);
            out.flush();
            out.close();
            int count = countConfiguredApps(json);
            if (count <= 0) {
                toast(getString(R.string.export_empty));
            } else {
                toast(getString(R.string.export_success, count));
            }
        } catch (Throwable throwable) {
            toast(getString(R.string.export_failed));
        }
    }

    private int countConfiguredApps(String json) {
        try {
            org.json.JSONArray apps = new org.json.JSONObject(json).optJSONArray("apps");
            return apps == null ? 0 : apps.length();
        } catch (Throwable throwable) {
            return 0;
        }
    }

    private void handleImport(Uri uri) {
        String text = readText(uri);
        if (text == null) {
            toast(getString(R.string.import_read_failed));
            return;
        }
        final int appCount = countConfiguredApps(text);
        if (appCount == 0 && !text.contains("\"settings\"")) {
            toast(getString(R.string.import_failed));
            return;
        }
        final String payload = text;
        showImportConfirm(payload, appCount);
    }

    private void showImportConfirm(final String payload, final int appCount) {
        try {
            final android.support.v7.app.AlertDialog dialog = new android.support.v7.app.AlertDialog.Builder(
                    DialogUtils.wrap(this))
                    .setCustomTitle(DialogUtils.title(this, R.string.import_confirm_title))
                    .setMessage(getString(R.string.import_confirm_body, appCount))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.confirm, new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface d, int which) {
                            applyImport(payload);
                        }
                    })
                    .create();
            dialog.show();
        } catch (Throwable throwable) {
            applyImport(payload);
        }
    }

    private void applyImport(String payload) {
        try {
            int[] result = configManager.importJson(payload);
            int appCount = result[0];
            toast(getString(R.string.import_done, appCount));
            // 语言或全局项可能被修改，重启应用以立即生效。
            restartSelf();
        } catch (IllegalArgumentException e) {
            toast(getString(R.string.import_failed));
        } catch (Throwable throwable) {
            toast(getString(R.string.import_failed));
        }
    }

    private String readText(Uri uri) {
        InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            if (in == null) {
                return null;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int total = 0;
            int len;
            while ((len = in.read(buffer)) != -1) {
                total += len;
                if (total > MAX_IMPORT_BYTES) {
                    return null;
                }
                bos.write(buffer, 0, len);
            }
            String text = bos.toString("UTF-8");
            // 去掉可能存在的 UTF-8 BOM
            if (text.length() > 0 && text.charAt(0) == '\uFEFF') {
                text = text.substring(1);
            }
            return text;
        } catch (Throwable throwable) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private void toast(String message) {
        try {
            ToastUtils.show(this, message, Toast.LENGTH_LONG);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
