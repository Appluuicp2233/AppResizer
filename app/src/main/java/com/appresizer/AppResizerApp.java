package com.appresizer;

import android.app.Application;
import android.content.Context;

public class AppResizerApp extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        // 启动第一步：只做「读语言 + 生成上下文」，任何异常都必须兜底，
        // 否则进程会直接在启动阶段闪退（不经过 CrashHandler）。
        Context fixed = base;
        try {
            int appDpi = ConfigManager.safeReadAppDpi(base);
            if (appDpi <= 0) {
                appDpi = base.getResources().getDisplayMetrics().densityDpi;
            }
            if (appDpi > 0) {
                BaseActivity.APP_DENSITY = appDpi;
            }
        } catch (Throwable ignored) {
        }
        try {
            String lang = ConfigManager.safeReadLang(base);
            Context wrapped = LocaleUtils.wrap(base, lang);
            if (wrapped != null) {
                fixed = wrapped;
            }
        } catch (Throwable ignored) {
            fixed = base;
        }
        super.attachBaseContext(fixed);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // 全局防崩溃：任何未捕获异常都会进入崩溃界面，而非直接闪退。
        try {
            Thread.setDefaultUncaughtExceptionHandler(new CrashHandler(getApplicationContext()));
        } catch (Throwable ignored) {
        }
    }
}
