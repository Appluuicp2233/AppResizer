package com.appresizer;

import android.support.design.widget.Snackbar;
import android.view.View;

/**
 * Snackbar 封装：右侧带关闭按钮（✕），点击立即关闭。
 */
public final class SnackUtils {

    private static final String CLOSE = "✕";

    private SnackUtils() {
    }

    public static void show(View coordinator, int resId) {
        if (coordinator == null) {
            return;
        }
        try {
            show(coordinator, coordinator.getContext().getString(resId));
        } catch (Throwable ignored) {
        }
    }

    public static void show(View coordinator, CharSequence text) {
        if (coordinator == null || text == null) {
            return;
        }
        try {
            final Snackbar snackbar = Snackbar.make(coordinator, text, Snackbar.LENGTH_LONG);
            snackbar.setAction(CLOSE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        snackbar.dismiss();
                    } catch (Throwable ignored) {
                    }
                }
            });
            snackbar.setActionTextColor(0xFFFFFFFF);
            snackbar.show();
        } catch (Throwable ignored) {
        }
    }
}
