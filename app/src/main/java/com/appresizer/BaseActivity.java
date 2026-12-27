package com.appresizer;

import android.content.Context;
import android.support.v7.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    /** 本应用界面密度；由 AppResizerApp 启动时从配置读取（默认系统当前 DPI，手表可设 200）。 */
    public static int APP_DENSITY = 200;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context fixed = newBase;
        try {
            int appDpi = ConfigManager.safeReadAppDpi(newBase);
            if (appDpi <= 0) {
                appDpi = newBase.getResources().getDisplayMetrics().densityDpi;
            }
            if (appDpi > 0) {
                APP_DENSITY = appDpi;
            }
        } catch (Throwable ignored) {
        }
        try {
            String lang = ConfigManager.safeReadLang(newBase);
            Context wrapped = LocaleUtils.wrap(newBase, lang);
            if (wrapped != null) {
                fixed = wrapped;
            }
        } catch (Throwable ignored) {
            fixed = newBase;
        }
        super.attachBaseContext(fixed);
    }
}
