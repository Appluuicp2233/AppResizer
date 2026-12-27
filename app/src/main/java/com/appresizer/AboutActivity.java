package com.appresizer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * 关于页面：与设置页一致的整页式界面（不再是弹窗）。
 */
public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.title_about);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        ((ImageView) findViewById(R.id.about_icon)).setImageResource(R.mipmap.ic_launcher);
        ((TextView) findViewById(R.id.about_name)).setText(R.string.app_name);
        ((TextView) findViewById(R.id.about_version_line)).setText("v" + DialogUtils.version(this));

        ((TextView) findViewById(R.id.about_version)).setText(DialogUtils.version(this));
        ((TextView) findViewById(R.id.about_author)).setText(R.string.app_author);
        ((TextView) findViewById(R.id.about_owner)).setText(R.string.app_owner);
        ((TextView) findViewById(R.id.about_license)).setText("MIT License");
        ((TextView) findViewById(R.id.about_github)).setText(ConfigManager.GITHUB_REPO_URL);
        ((TextView) findViewById(R.id.about_update)).setText(R.string.app_update_date);

        String framework = MainActivity.getFrameworkName();
        if (framework == null || framework.trim().isEmpty()) {
            framework = getString(R.string.about_active_no);
        }
        ((TextView) findViewById(R.id.about_framework)).setText(framework);
        ((TextView) findViewById(R.id.about_android)).setText("Android " + DialogUtils.androidVersion(android.os.Build.VERSION.SDK_INT));
        ((TextView) findViewById(R.id.about_active)).setText(MainActivity.isModuleActive()
                ? R.string.about_active_yes : R.string.about_active_no);
        ((TextView) findViewById(R.id.about_contact)).setText(R.string.contact_body);

        findViewById(R.id.about_github_row).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(ConfigManager.GITHUB_REPO_URL)));
                } catch (Throwable ignored) {
                    ToastUtils.show(AboutActivity.this, ConfigManager.GITHUB_REPO_URL, android.widget.Toast.LENGTH_LONG);
                }
            }
        });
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
