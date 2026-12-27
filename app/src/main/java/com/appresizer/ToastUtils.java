package com.appresizer;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 自定义 Toast：右下角带关闭按钮，点击即立即消失。
 */
public final class ToastUtils {

    private static Toast current;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private ToastUtils() {
    }

    public static void show(Context context, int resId) {
        if (context == null) {
            return;
        }
        try {
            show(context, context.getString(resId));
        } catch (Throwable ignored) {
        }
    }

    public static void show(Context context, int resId, int duration) {
        if (context == null) {
            return;
        }
        try {
            show(context, context.getString(resId), duration);
        } catch (Throwable ignored) {
        }
    }

    public static void show(Context context, CharSequence text) {
        show(context, text, Toast.LENGTH_SHORT);
    }

    public static void show(final Context context, final CharSequence text, final int duration) {
        if (context == null || text == null) {
            return;
        }
        try {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                HANDLER.post(new Runnable() {
                    @Override
                    public void run() {
                        show(context, text, duration);
                    }
                });
                return;
            }
            final Toast toast = new Toast(context.getApplicationContext());
            View view = LayoutInflater.from(context).inflate(R.layout.toast_custom, null);
            TextView message = (TextView) view.findViewById(R.id.toast_text);
            ImageView close = (ImageView) view.findViewById(R.id.toast_close);
            message.setText(text);
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        toast.cancel();
                    } catch (Throwable ignored) {
                    }
                    if (current == toast) {
                        current = null;
                    }
                }
            });
            toast.setView(view);
            toast.setDuration(duration);
            toast.setGravity(Gravity.BOTTOM, 0, dp(context, 72));
            if (current != null) {
                try {
                    current.cancel();
                } catch (Throwable ignored) {
                }
            }
            current = toast;
            toast.show();
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context context, int value) {
        try {
            float density = context.getResources().getDisplayMetrics().density;
            return (int) (value * density + 0.5f);
        } catch (Throwable ignored) {
            return value;
        }
    }
}
