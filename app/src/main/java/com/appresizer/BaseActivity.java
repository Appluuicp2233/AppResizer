package com.appresizer;

import android.content.Context;
import android.support.v7.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    public static final int APP_DENSITY = 200;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context fixed = newBase;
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
