package com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings;

import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Process;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.nextguidance.wifiandroidinternetspeedtest5g.Constant.AppConstants;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.services.NetworkSpeedHelper;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;


public final class AppSettingsActivity extends AppCompatActivity {

    String[] array_notify_priority_names;
    String[] array_speed_to_show_names;
    String[] array_speed_to_show_values;
    String[] array_speed_unit_names;
    String[] array_speed_unit_values;
    ImageView back_btn;

    RelativeLayout no_download;
    RelativeLayout no_total;
    RelativeLayout no_upload;
    Animation push_animation;
    RelativeLayout rel_ad_layout;
    SwitchCompat  settings_switch_download;
    SwitchCompat  settings_switch_download_upload;
    SwitchCompat  settings_switch_signal_strength;
    SwitchCompat  settings_switch_upload;
    SwitchCompat  switch_hide_when_disconnected;
    SwitchCompat  switch_lock_screen_notify;
    SwitchCompat  switch_service_on_off;
    SwitchCompat  switch_show_mobile_data_usage;
    SwitchCompat  switch_show_wifi_data_usage;
    TextView txt_service_on_off;
    boolean is_service_on = true;
    int Usage_state_Code = 101;
    boolean is_lock_screen_notify = false;
    boolean is_hide_when_disconnected = false;
    boolean is_show_mobile_data_usage = false;
    boolean is_show_wifi_data_usage = false;
    String package_name = "";
    String selected_notify_priority = "";
    String selected_speed_to_show = "";
    String selected_speed_unit = "";

    private void setUpActionBar() {
    }

    LinearLayout adContainerView;
    AdView adViewone;

    public void BannerIDCardAds() {
        adContainerView = findViewById(R.id.adsmultyViews);
        adViewone = new AdView(this);
        adViewone.setAdUnitId(getString(R.string.AdMob_Banner));
        adContainerView.addView(adViewone);
        BannerLoad();
        adViewone.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

            }
        });
    }

    private void BannerLoad() {
        AdRequest adRequest = new AdRequest.Builder().build();
        AdSize adSize = BannerGetSize();
        adViewone.setAdSize(adSize);
        adViewone.loadAd(adRequest);
    }

    private AdSize BannerGetSize() {
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);
        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;
        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setFlags(1024, 1024);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        AppConstants.overridePendingTransitionEnter(this);



        SetView();
        BannerIDCardAds();
    }

    private void SetView() {
        setContentView(R.layout.activity_app_settings);
        this.push_animation = AnimationUtils.loadAnimation(this, R.anim.view_push);
        ImageView imageView = (ImageView) findViewById(R.id.back_btn);
        this.back_btn = imageView;
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override

            public void onClick(View view) {
                view.startAnimation(AppSettingsActivity.this.push_animation);
                AppSettingsActivity.this.onBackPressed();
            }
        });
        this.package_name = getApplicationContext().getPackageName();
        setUpActionBar();
        this.array_notify_priority_names = getResources().getStringArray(R.array.notification_priority_titles);
        this.array_speed_to_show_names = getResources().getStringArray(R.array.indicator_speeds_titles);
        this.array_speed_to_show_values = getResources().getStringArray(R.array.indicator_speeds_values);
        this.array_speed_unit_names = getResources().getStringArray(R.array.speed_units_titles);
        this.array_speed_unit_values = getResources().getStringArray(R.array.speed_units_values);
        this.switch_service_on_off = (SwitchCompat ) findViewById(R.id.settings_switch_service_on_off);
        this.txt_service_on_off = (TextView) findViewById(R.id.settings_txt_service_on_off);
        this.switch_lock_screen_notify = (SwitchCompat ) findViewById(R.id.settings_switch_lock_screen_notify_on_off);
        this.switch_hide_when_disconnected = (SwitchCompat ) findViewById(R.id.settings_switch_hide_when_disconnected);
        this.switch_show_mobile_data_usage = (SwitchCompat ) findViewById(R.id.settings_switch_data_usage);
        this.switch_show_wifi_data_usage = (SwitchCompat ) findViewById(R.id.settings_switch_wifi_usage);
        this.settings_switch_download_upload = (SwitchCompat ) findViewById(R.id.settings_switch_download_upload);
        this.settings_switch_download = (SwitchCompat ) findViewById(R.id.settings_switch_download);
        this.settings_switch_upload = (SwitchCompat ) findViewById(R.id.settings_switch_upload);
        this.settings_switch_signal_strength = (SwitchCompat ) findViewById(R.id.settings_switch_signal_strength);
        this.no_total = (RelativeLayout) findViewById(R.id.no_total);
        this.no_download = (RelativeLayout) findViewById(R.id.no_download);
        this.no_upload = (RelativeLayout) findViewById(R.id.no_upload);
        StoredPreferencesValue.gettotal_vis();
        StoredPreferencesValue.getdown_vis();
        StoredPreferencesValue.getup_vis();
        this.settings_switch_download_upload.setChecked(StoredPreferencesValue.gettotal_vis());
        this.settings_switch_download.setChecked(StoredPreferencesValue.getdown_vis());
        this.settings_switch_upload.setChecked(StoredPreferencesValue.getup_vis());
        this.settings_switch_signal_strength.setChecked(StoredPreferencesValue.getup_signal());
        this.no_total.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
            }
        });
        this.no_download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
            }
        });
        this.no_upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
            }
        });

        this.settings_switch_download_upload.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked && !settings_switch_download.isChecked() && !settings_switch_upload.isChecked()) {
                buttonView.setChecked(true);
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
                return;
            }
            StoredPreferencesValue.settotal_vis(isChecked);
        });


        this.settings_switch_download.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                StoredPreferencesValue.setdown_vis(isChecked);
                if (StoredPreferencesValue.gettotal_vis() || StoredPreferencesValue.getup_vis()) {
                    return;
                }
                AppSettingsActivity.this.settings_switch_download.setChecked(true);
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
                StoredPreferencesValue.setdown_vis(true);
            }
        });

        this.settings_switch_signal_strength.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                StoredPreferencesValue.setup_signal(isChecked);
            }
        });

        this.settings_switch_upload.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                StoredPreferencesValue.setup_vis(isChecked);
                if (StoredPreferencesValue.gettotal_vis() || StoredPreferencesValue.getdown_vis()) {
                    return;
                }
                AppSettingsActivity.this.settings_switch_upload.setChecked(true);
                Toast.makeText(AppSettingsActivity.this, "Can't Disable All View", Toast.LENGTH_SHORT).show();
                StoredPreferencesValue.setup_vis(true);
            }
        });

        SetDefaultValue();

        this.switch_service_on_off.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (buttonView.isPressed()) {
                    ChangeServiceStatus(isChecked);
                }
            }
        });

        this.switch_lock_screen_notify.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.e("App Settings :", "Lock Screen Notify: " + isChecked);
                StoredPreferencesValue.setShowNotificationOnLockScreen(isChecked, AppSettingsActivity.this);
                AppSettingsActivity.this.StartNotifyIndicatorService();
            }
        });

        this.switch_hide_when_disconnected.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.e("App Settings :", "Hide When Disconnected: " + isChecked);
                StoredPreferencesValue.setHideNotificationWhenDisconnected(isChecked, AppSettingsActivity.this);
                AppSettingsActivity.this.StartNotifyIndicatorService();
            }
        });

        this.switch_show_mobile_data_usage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.e("App Settings :", "Show Mobile Data: " + isChecked);
                StoredPreferencesValue.setShowMobileDataUsageOnOff(isChecked, AppSettingsActivity.this);
                AppSettingsActivity.this.StartNotifyIndicatorService();
            }
        });


    }


    private void showPermissionRequestDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.drawable.ic_launcher).setTitle("App with usage access").setCancelable(false).setMessage("Usage access allows an app to track usage of Mobile Data & WiFi Data.\nWiFi data & Mobile Data will calculate & display in notification.").setPositiveButton("Proceed", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent("android.settings.USAGE_ACCESS_SETTINGS");
                AppSettingsActivity appSettingsActivity = AppSettingsActivity.this;
                appSettingsActivity.startActivityForResult(intent, appSettingsActivity.Usage_state_Code);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        builder.create().show();
    }

    private boolean checkIfGetPermission() {
        return ((AppOpsManager) getSystemService(Context.APP_OPS_SERVICE)).checkOpNoThrow("android:get_usage_stats", Process.myUid(), getPackageName()) == 0;
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == this.Usage_state_Code) {
            if (checkIfGetPermission()) {
                this.switch_service_on_off.setChecked(true);

                // ChangeServiceStatus(true);

                this.txt_service_on_off.setText(getResources().getString(R.string.lbl_service_on));
                StartNotifyIndicatorService();
                StoredPreferencesValue.setNotifyIndicatorOnOff(true, this);


            } else {
                showPermissionRequestDialog();
                this.switch_service_on_off.setChecked(false);
            }
        }
    }






    public void ChangeServiceStatus(boolean isChecked) {
        if (isChecked) {
            if (!checkIfGetPermission()) {
                showPermissionRequestDialog();
                this.switch_service_on_off.setChecked(false);
                return;
            }
            this.txt_service_on_off.setText(getResources().getString(R.string.lbl_service_on));
            StartNotifyIndicatorService();
            StoredPreferencesValue.setNotifyIndicatorOnOff(true, this);
        } else {
            this.txt_service_on_off.setText(getResources().getString(R.string.lbl_service_off));
            StopNotifyIndicatorService();
            StoredPreferencesValue.setNotifyIndicatorOnOff(false, this);
        }
    }


    private void SetDefaultValue() {
        boolean notifyIndicatorOnOff = StoredPreferencesValue.getNotifyIndicatorOnOff(this);
        this.is_service_on = notifyIndicatorOnOff;
        if (notifyIndicatorOnOff) {
            this.txt_service_on_off.setText(getResources().getString(R.string.lbl_service_on));
            this.switch_service_on_off.setChecked(true);
            StartNotifyIndicatorService();
        } else {
            this.txt_service_on_off.setText(getResources().getString(R.string.lbl_service_off));
            this.switch_service_on_off.setChecked(false);
            StopNotifyIndicatorService();
        }
        boolean showNotificationOnLockScreen = StoredPreferencesValue.getShowNotificationOnLockScreen(getApplicationContext());
        this.is_lock_screen_notify = showNotificationOnLockScreen;
        if (showNotificationOnLockScreen) {
            this.switch_lock_screen_notify.setChecked(true);
        } else {
            this.switch_lock_screen_notify.setChecked(false);
        }
        boolean hideNotificationWhenDisconnected = StoredPreferencesValue.getHideNotificationWhenDisconnected(getApplicationContext());
        this.is_hide_when_disconnected = hideNotificationWhenDisconnected;
        if (hideNotificationWhenDisconnected) {
            this.switch_hide_when_disconnected.setChecked(true);
        } else {
            this.switch_hide_when_disconnected.setChecked(false);
        }
        boolean showMobileDataUsageOnOff = StoredPreferencesValue.getShowMobileDataUsageOnOff(getApplicationContext());
        this.is_show_mobile_data_usage = showMobileDataUsageOnOff;
        if (showMobileDataUsageOnOff) {
            this.switch_show_mobile_data_usage.setChecked(true);
        } else {
            this.switch_show_mobile_data_usage.setChecked(false);
        }
        boolean showWiFiDataUsageOnOff = StoredPreferencesValue.getShowWiFiDataUsageOnOff(getApplicationContext());
        this.is_show_wifi_data_usage = showWiFiDataUsageOnOff;
        if (showWiFiDataUsageOnOff) {
            this.switch_show_wifi_data_usage.setChecked(true);
        } else {
            this.switch_show_wifi_data_usage.setChecked(false);
        }
        this.selected_notify_priority = StoredPreferencesValue.getNotificationPriority(getApplicationContext());
        this.selected_speed_to_show = StoredPreferencesValue.getSpeedToShowValue(getApplicationContext());
        this.selected_speed_unit = StoredPreferencesValue.getSpeedUnit(getApplicationContext());
        if (this.selected_speed_to_show.equalsIgnoreCase(getResources().getString(R.string.lbl_total))) {
            getResources().getString(R.string.lbl_speed_total);
        } else if (this.selected_speed_to_show.equalsIgnoreCase(getResources().getString(R.string.lbl_down))) {
            getResources().getString(R.string.lbl_speed_down);
        } else if (this.selected_speed_to_show.equalsIgnoreCase(getResources().getString(R.string.lbl_up))) {
            getResources().getString(R.string.lbl_speed_up);
        }
        if (this.selected_speed_unit.equalsIgnoreCase(getResources().getString(R.string.lbl_bps))) {
            getResources().getString(R.string.lbl_speed_unit_bps);
        } else if (this.selected_speed_unit.equalsIgnoreCase(getResources().getString(R.string.lbl_Bps))) {
            getResources().getString(R.string.lbl_speed_unit_Bps);
        }
    }


    public void StartNotifyIndicatorService() {
        new NetworkSpeedHelper().StartIndicatorService(this);
    }

    private void StopNotifyIndicatorService() {
        new NetworkSpeedHelper().StopIndicatorService(this);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        AppConstants.overridePendingTransitionExit(this);
    }

}
