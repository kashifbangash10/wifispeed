package com.nextguidance.wifiandroidinternetspeedtest5g.Activity;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.TrafficStats;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.nextguidance.wifiandroidinternetspeedtest5g.FloatingWindow;
import com.nextguidance.wifiandroidinternetspeedtest5g.Permission.PermissionClass;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;
import com.nextguidance.wifiandroidinternetspeedtest5g.WiFiListActivity;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.AppSettingsActivity;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.StoredPreferencesValue;

import java.text.DecimalFormat;
import java.util.Arrays;

public class StartActivity extends AppCompatActivity {
    public static final int Overlay_REQUEST_CODE = 251;
    public static Activity start_activity;
    TextView privacypolicy;
    boolean doubleBackToExitPressedOnce = false;
    TextView connectiontype;
    TextView download;
    TextView enable_txt;

    RelativeLayout indicator_switch;

    PermissionClass permissionClass;
    Animation push_animation;
    RelativeLayout rel_native_ad;
    LinearLayout settings_btn;
    TextView spdtstdownlod;
    TextView spdtstupload;
    LinearLayout speed_test_btn;
    TextView upload;
    LinearLayout wifi_details_btn;
    LinearLayout wifi_list_btn;
    boolean mStopHandler = false;
    String conntype = "";
    String ssid = "";
    private Handler mHandler = new Handler();
    private double mStartRX = 0.0d;
    private double mStartTX = 0.0d;
    private final Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            double totalRxBytes = TrafficStats.getTotalRxBytes();
            double totalRxBytes2 = TrafficStats.getTotalRxBytes();
            double d = StartActivity.this.mStartRX;
            Double.isNaN(totalRxBytes2);
            double d2 = totalRxBytes2 - d;
            StartActivity.this.download.setText(new DecimalFormat("##.##").format(d2));
            StartActivity.this.spdtstdownlod.setText(" bytes");
            if (d2 >= 1024.0d) {
                double d3 = d2 / 1024.0d;
                StartActivity.this.download.setText(new DecimalFormat("##.##").format(d3));
                StartActivity.this.spdtstdownlod.setText(" KBs");
                if (d3 >= 1024.0d) {
                    double d4 = d3 / 1024.0d;
                    StartActivity.this.download.setText(new DecimalFormat("##.##").format(d4));
                    StartActivity.this.spdtstdownlod.setText(" MBs");
                    if (d4 >= 1024.0d) {
                        StartActivity.this.download.setText(new DecimalFormat("##.##").format(d4 / 1024.0d));
                        StartActivity.this.spdtstdownlod.setText(" GBs");
                    }
                }
            }
            StartActivity.this.mStartRX = totalRxBytes;
            double totalTxBytes = TrafficStats.getTotalTxBytes();
            double totalTxBytes2 = TrafficStats.getTotalTxBytes();
            double d5 = StartActivity.this.mStartTX;
            Double.isNaN(totalTxBytes2);
            double d6 = totalTxBytes2 - d5;
            StartActivity.this.upload.setText(new DecimalFormat("##.##").format(d6));
            StartActivity.this.spdtstupload.setText(" bytes");
            if (d6 >= 1024.0d) {
                double d7 = d6 / 1024.0d;
                StartActivity.this.upload.setText(new DecimalFormat("##.##").format(d7));
                StartActivity.this.spdtstupload.setText(" KBs");
                if (d7 >= 1024.0d) {
                    double d8 = d7 / 1024.0d;
                    StartActivity.this.upload.setText(new DecimalFormat("##.##").format(d8));
                    StartActivity.this.spdtstupload.setText(" MBs");
                    if (d8 >= 1024.0d) {
                        StartActivity.this.upload.setText(new DecimalFormat("##.##").format(d8 / 1024.0d));
                        StartActivity.this.spdtstupload.setText(" GBs");
                    }
                }
            }
            StartActivity.this.mStartTX = totalTxBytes;
            StartActivity.this.mHandler.postDelayed(StartActivity.this.mRunnable, 1000L);
        }
    };
    boolean if_first = false;
    final int PERMISSION_REQUEST_CODE = 112;
    String action_name = "GPS_CAMERA";
    String wifiDetailScreen = "wifiDetailScreen";
    String WifiListScreen = "WifiListScreen";
    String SpeedTestScreen = "SpeedTestScreen";
    String settingsScreen = "settingsScreen";

    private NativeAd mobNativeView;

    private void NativeBinding(NativeAd nativeAd, NativeAdView adView) {
        MediaView mediaView = adView.findViewById(R.id.ad_media);
        adView.setMediaView(mediaView);
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.INVISIBLE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }
        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }
        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(
                    nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }
        adView.setNativeAd(nativeAd);
    }

    public void NativeShow(final FrameLayout frameLayout) {
        AdLoader.Builder builder = new AdLoader.Builder(getApplication(), getString(R.string.AdMob_Native));

        builder.forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
            @Override
            public void onNativeAdLoaded(NativeAd nativeAd) {

                boolean isDestroyed = false;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    isDestroyed = isDestroyed();
                }
                if (isDestroyed || isFinishing() || isChangingConfigurations()) {
                    nativeAd.destroy();
                    return;
                }
                if (StartActivity.this.mobNativeView != null) {
                    StartActivity.this.mobNativeView.destroy();
                }
                StartActivity.this.mobNativeView = nativeAd;
                NativeAdView adView = (NativeAdView) getLayoutInflater().inflate(R.layout.mobnative, null);
                NativeBinding(nativeAd, adView);
                frameLayout.removeAllViews();
                frameLayout.addView(adView);
            }
        });
        VideoOptions videoOptions = new VideoOptions.Builder().build();
        com.google.android.gms.ads.nativead.NativeAdOptions adOptions = new com.google.android.gms.ads.nativead.NativeAdOptions.Builder().setVideoOptions(videoOptions).build();
        builder.withNativeAdOptions(adOptions);
        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {


            }
        }).build();
        adLoader.loadAd(new AdRequest.Builder().build());


    }

    public void NativeLoad() {
        NativeShow((FrameLayout) findViewById(R.id.mobadslayout));
    }

    InterstitialAd mMobInterstitialAds;

    public void InterstitialLoad() {
        AdRequest adRequest = new AdRequest.Builder().build();
        RequestConfiguration configuration = new RequestConfiguration.Builder().setTestDeviceIds(Arrays.asList("1ADAD30F02CD84CDE72190C2ABE5EB5E")).build();
        MobileAds.setRequestConfiguration(configuration);
        InterstitialAd.load(getApplicationContext(), getString(R.string.AdMob_Interstitial), adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                StartActivity.this.mMobInterstitialAds = interstitialAd;
                interstitialAd.setFullScreenContentCallback(
                        new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {

                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {

                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                            }
                        });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
            }
        });
    }

    private void ShowFunUAds() {
        if (this.mMobInterstitialAds != null) {
            this.mMobInterstitialAds.show(StartActivity.this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        InterstitialLoad();
    }

    @Override
    protected void onStart() {
        super.onStart();
        InterstitialLoad();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setFlags(1024,1024);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_start);


        View rootLayout = findViewById(R.id.mainLayout);

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);

            return WindowInsetsCompat.CONSUMED;
        });


        NativeLoad();





        start_activity = this;
        new PermissionClass(this);
        this.push_animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        privacypolicy = findViewById(R.id.privacypolicy);
        privacypolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StartActivity.this,PrivacyPolicyActivity.class));
            }
        });
        this.wifi_details_btn = (LinearLayout) findViewById(R.id.wifi_details_btn);
        this.wifi_list_btn = (LinearLayout) findViewById(R.id.wifi_list_btn);
        this.speed_test_btn = (LinearLayout) findViewById(R.id.speed_test_btn);
        this.settings_btn = (LinearLayout) findViewById(R.id.settings_btn);
        this.indicator_switch = (RelativeLayout) findViewById(R.id.indicator_switch);
        this.enable_txt = (TextView) findViewById(R.id.enable_txt);
        if (StoredPreferencesValue.isSingle()) {
            this.enable_txt.setText("Enable");
            this.enable_txt.setTextColor(getResources().getColor(R.color.dark_green));
            this.indicator_switch.setBackgroundResource(R.drawable.green_circle);
        } else {
            this.enable_txt.setText("Disable");
            this.enable_txt.setTextColor(getResources().getColor(R.color.disable_color));
            this.indicator_switch.setBackgroundResource(R.drawable.disable_circle);
        }
        this.indicator_switch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(StartActivity.this.push_animation);
                StartActivity.this.checkDrawOverlayPermission();
            }
        });
        this.connectiontype = (TextView) findViewById(R.id.connectiontype);
        this.download = (TextView) findViewById(R.id.download_data);
        this.upload = (TextView) findViewById(R.id.upload_data);
        this.spdtstdownlod = (TextView) findViewById(R.id.spdtstdownlod);
        this.spdtstupload = (TextView) findViewById(R.id.spdtstupload);
        this.wifi_details_btn.setOnClickListener(new View.OnClickListener() {
            @Override 
            public void onClick(View v) {
                v.startAnimation(StartActivity.this.push_animation);
                StartActivity startActivity = StartActivity.this;
                startActivity.action_name = startActivity.wifiDetailScreen;
                if (PermissionClass.HasPermission()) {
                    if (Build.VERSION.SDK_INT <= 32) {
                        StartActivity.this.WifiDetailScreen();
                        return;
                    } else if (!StartActivity.this.shouldShowRequestPermissionRationale("112")) {
                        StartActivity.this.getNotificationPermission();
                        return;
                    } else {
                        StartActivity.this.EnablePermissionProcess();
                        return;
                    }
                }
                PermissionClass permissionClass = StartActivity.this.permissionClass;
                PermissionClass.RequestPermissions();
            }
        });
        this.wifi_list_btn.setOnClickListener(new View.OnClickListener() {
            @Override 
            public void onClick(View v) {
                v.startAnimation(StartActivity.this.push_animation);
                StartActivity startActivity = StartActivity.this;
                startActivity.action_name = startActivity.WifiListScreen;
                if (PermissionClass.HasPermission()) {
                    if (Build.VERSION.SDK_INT <= 32) {
                        StartActivity.this.WifiListScreen();
                        return;
                    } else if (!StartActivity.this.shouldShowRequestPermissionRationale("112")) {
                        StartActivity.this.getNotificationPermission();
                        return;
                    } else {
                        StartActivity.this.EnablePermissionProcess();
                        return;
                    }
                }
                PermissionClass permissionClass = StartActivity.this.permissionClass;
                PermissionClass.RequestPermissions();
            }
        });
        this.speed_test_btn.setOnClickListener(new View.OnClickListener() {
            @Override 
            public void onClick(View v) {
                v.startAnimation(StartActivity.this.push_animation);
                StartActivity startActivity = StartActivity.this;
                startActivity.action_name = startActivity.SpeedTestScreen;
                if (PermissionClass.HasPermission()) {
                    if (Build.VERSION.SDK_INT <= 32) {
                        StartActivity.this.SpeedTestScreen();
                        return;
                    } else if (!StartActivity.this.shouldShowRequestPermissionRationale("112")) {
                        StartActivity.this.getNotificationPermission();
                        return;
                    } else {
                        StartActivity.this.EnablePermissionProcess();
                        return;
                    }
                }
                PermissionClass permissionClass = StartActivity.this.permissionClass;
                PermissionClass.RequestPermissions();
            }
        });
        this.settings_btn.setOnClickListener(new View.OnClickListener() {
            @Override 
            public void onClick(View view) {
                view.startAnimation(StartActivity.this.push_animation);
                StartActivity startActivity = StartActivity.this;
                startActivity.action_name = startActivity.settingsScreen;
                if (PermissionClass.HasPermission()) {
                    if (Build.VERSION.SDK_INT <= 32) {
                        StartActivity.this.SettingsScreen();
                        return;
                    } else if (!StartActivity.this.shouldShowRequestPermissionRationale("112")) {
                        StartActivity.this.getNotificationPermission();
                        return;
                    } else {
                        StartActivity.this.EnablePermissionProcess();
                        return;
                    }
                }
                PermissionClass permissionClass = StartActivity.this.permissionClass;
                PermissionClass.RequestPermissions();
            }
        });
        this.mHandler = new Handler();
        this.mHandler.post(new Runnable() {
            @Override 
            public void run() {
                if (StartActivity.this.mStopHandler) {
                    return;
                }
                try {
                    StartActivity startActivity = StartActivity.this;
                    startActivity.conntype = StartActivity.getNetworkType(startActivity);
                    StartActivity startActivity2 = StartActivity.this;
                    startActivity2.ssid = StartActivity.getCurrentSsid(startActivity2);
                } catch (Exception e) {
                    Log.e("net", e.toString());
                }
                if (StartActivity.this.conntype != null) {
                    if (StartActivity.this.conntype.equals("WIFI")) {
                        TextView textView = StartActivity.this.connectiontype;
                        textView.setText("" + StartActivity.this.ssid);
                    } else if (StartActivity.this.conntype.equals("MOBILE")) {
                        String CarrierName = StartActivity.this.CarrierName();
                        TextView textView2 = StartActivity.this.connectiontype;
                        textView2.setText("" + CarrierName);
                    } else {
                        StartActivity.this.connectiontype.setText("No Internet Connectivity");
                    }
                }
                StartActivity.this.mHandler.postDelayed(this, 1000L);
            }
        });
        this.mStartRX = TrafficStats.getTotalRxBytes();
        double totalTxBytes = TrafficStats.getTotalTxBytes();
        this.mStartTX = totalTxBytes;
        if (this.mStartRX == -1.0d || totalTxBytes == -1.0d) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Uh Oh!");
            builder.setMessage("Your device does not support traffic stat monitoring.");
            builder.show();
        } else {
            this.mHandler.postDelayed(this.mRunnable, 1000L);
        }


    }

    public void getNotificationPermission() {
        try {
            if (Build.VERSION.SDK_INT > 32) {
                if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{"android.permission.POST_NOTIFICATIONS"}, 112);
                } else {
                    EnablePermissionProcess();
                }
            }
        } catch (Exception unused) {
        }
    }

    public void EnablePermissionProcess() {
        if (this.action_name.equals(this.wifiDetailScreen)) {
            WifiDetailScreen();
        } else if (this.action_name.equals(this.WifiListScreen)) {
            WifiListScreen();
        } else if (this.action_name.equals(this.SpeedTestScreen)) {
            SpeedTestScreen();
        } else if (this.action_name.equals(this.settingsScreen)) {
            SettingsScreen();
        }
    }

    
    public void WifiDetailScreen() {
        startActivity(new Intent(this, WiFiStrengthActivity.class));
        ShowFunUAds();
    }

    
    public void WifiListScreen() {
        startActivity(new Intent(this, WiFiListActivity.class));
//       ShowFunUAds();
    }

    
    public void SpeedTestScreen() {
        startActivity(new Intent(this, SpeedNetActivity.class));
        ShowFunUAds();
    }

    
    public void SettingsScreen() {
        startActivity(new Intent(this, AppSettingsActivity.class));
        ShowFunUAds();
    }

    @Override 
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 112) {
            if (requestCode != 112) {
                return;
            }
            if (grantResults.length > 0 && grantResults[0] == 0) {
                EnablePermissionProcess();
            } else {
                Toast.makeText(start_activity, "Notification Permission not allowed in Android 13!", Toast.LENGTH_SHORT).show();
            }
        } else if (PermissionClass.HasPermission()) {
            if (Build.VERSION.SDK_INT > 32) {
                if (!shouldShowRequestPermissionRationale("112")) {
                    getNotificationPermission();
                } else {
                    EnablePermissionProcess();
                }
            } else if (this.action_name.equalsIgnoreCase(this.wifiDetailScreen)) {
                WifiDetailScreen();
            } else if (this.action_name.equalsIgnoreCase(this.WifiListScreen)) {
                WifiListScreen();
            } else if (this.action_name.equalsIgnoreCase(this.SpeedTestScreen)) {
                SpeedTestScreen();
            } else if (this.action_name.equalsIgnoreCase(this.settingsScreen)) {
                SettingsScreen();
            }
        } else if (PermissionClass.checkRequestPermissionRationale()) {
        } else {
            PermissionClass.openSettingDialog();
        }
    }

    public void checkDrawOverlayPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (!Settings.canDrawOverlays(this)) {
                startActivityForResult(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())), Overlay_REQUEST_CODE);
                return;
            }
            openFloatingWindow();
            return;
        }
        openFloatingWindow();
    }

    private void openFloatingWindow() {
        if (StoredPreferencesValue.isSingle()) {
            StoredPreferencesValue.setSingle(false);
            this.enable_txt.setText("Disable");
            this.enable_txt.setTextColor(getResources().getColor(R.color.disable_color));
            this.indicator_switch.setBackgroundResource(R.drawable.disable_circle);
            if (isMyServiceRunning(FloatingWindow.class)) {
                stopService(new Intent(this, FloatingWindow.class));
                return;
            }
            return;
        }
        StoredPreferencesValue.setSingle(true);
        this.enable_txt.setText("Enable");
        this.enable_txt.setTextColor(getResources().getColor(R.color.dark_green));
        this.indicator_switch.setBackgroundResource(R.drawable.green_circle);
        if (isMyServiceRunning(FloatingWindow.class)) {
            Intent intent = new Intent(this, FloatingWindow.class);
            stopService(intent);
            startService(intent);
            return;
        }
        startService(new Intent(this, FloatingWindow.class));
    }

    private boolean isMyServiceRunning(Class<?> serviceClass) {
        for (ActivityManager.RunningServiceInfo runningServiceInfo : ((ActivityManager) getSystemService(Context.ACTIVITY_SERVICE)).getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(runningServiceInfo.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    @Override 
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 251) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            if (Settings.canDrawOverlays(this)) {
                openFloatingWindow();
                return;
            }
            return;
        }
        openFloatingWindow();
    }

    public static String getCurrentSsid(Context context) {
        WifiInfo connectionInfo;
        if (!((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE)).getNetworkInfo(1).isConnected() || (connectionInfo = ((WifiManager) context.getSystemService(Context.WIFI_SERVICE)).getConnectionInfo()) == null || TextUtils.isEmpty(connectionInfo.getSSID())) {
            return null;
        }
        return connectionInfo.getSSID();
    }

    public static String getNetworkType(Context context) {
        return ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo().getTypeName();
    }

    public String CarrierName() {
        return ((TelephonyManager) getBaseContext().getSystemService(Context.TELEPHONY_SERVICE)).getNetworkOperatorName();
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            moveTaskToBack(true);
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
            super.onBackPressed();
            return;
        }
        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, "double tap to exit!", Toast.LENGTH_SHORT).show();
        new Handler(Looper.getMainLooper()).postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);

    }
}
