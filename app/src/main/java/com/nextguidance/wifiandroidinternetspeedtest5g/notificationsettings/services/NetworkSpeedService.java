package com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.services;

import android.app.KeyguardManager;
import android.app.Service;
import android.app.usage.NetworkStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import androidx.core.app.ActivityCompat;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.StoredPreferencesValue;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.classes.InternetSpeed;
import java.text.DecimalFormat;
import java.util.Calendar;

public final class NetworkSpeedService extends Service {
    private static final long G = 1073741824;
    private static final long K = 1024;
    private static final long M = 1048576;
    private static final long T = 1099511627776L;
    public static String mobileTotalUsage = "-----";
    public static String wifiTotalUsage = "-----";
    private NetworkSpeedNotification mIndicatorNotification;
    private KeyguardManager mKeyguardManager;
    private boolean mNotificationOnLockScreen;
    private InternetSpeed mSpeed;
    private long mLastRxBytes = 0;
    private long mLastTxBytes = 0;
    private long mLastTime = 0;
    private boolean mNotificationCreated = false;
    private final Handler mHandler = new Handler();
    private final Runnable mHandlerRunnable = new Runnable() { 
        @Override 
        public void run() {
            long totalRxBytes = TrafficStats.getTotalRxBytes();
            long totalTxBytes = TrafficStats.getTotalTxBytes();
            long j = totalRxBytes - NetworkSpeedService.this.mLastRxBytes;
            long j2 = totalTxBytes - NetworkSpeedService.this.mLastTxBytes;
            long currentTimeMillis = System.currentTimeMillis();
            long j3 = currentTimeMillis - NetworkSpeedService.this.mLastTime;
            if (Build.VERSION.SDK_INT >= 23) {
                if (NetworkSpeedService.this.hasPermissionToReadPhoneStats()) {
                    NetworkStatsManager networkStatsManager = (NetworkStatsManager) NetworkSpeedService.this.getApplicationContext().getSystemService(Context.NETWORK_STATS_SERVICE);
                    NetworkSpeedService.wifiTotalUsage = NetworkSpeedService.GetUsageInString(NetworkSpeedService.this.GetAllRxBytesWiFi(networkStatsManager));
                    NetworkSpeedService.mobileTotalUsage = NetworkSpeedService.GetUsageInString(NetworkSpeedService.this.GetAllRxBytesMobile(networkStatsManager));
                } else {
                    NetworkSpeedService.wifiTotalUsage = "-----";
                    NetworkSpeedService.mobileTotalUsage = "-----";
                }
            }
            NetworkSpeedService.this.mLastRxBytes = totalRxBytes;
            NetworkSpeedService.this.mLastTxBytes = totalTxBytes;
            NetworkSpeedService.this.mLastTime = currentTimeMillis;
            NetworkSpeedService.this.mSpeed.calcSpeed(j3, j, j2);
            NetworkSpeedService.this.mIndicatorNotification.UpdateIndicatorNotification(NetworkSpeedService.this.mSpeed);
            NetworkSpeedService.this.mHandler.postDelayed(this, 5000L);
        }
    };
    private final BroadcastReceiver mScreenBroadcastReceiver = new BroadcastReceiver() { // from class: com.gsbussiness.wifimeter.notificationsettings.services.NetworkSpeedService.2
        @Override 
        public void onReceive(Context context, Intent intent) {
            if (intent == null || intent.getAction() == null) {
                return;
            }
            if (intent.getAction().equals("android.intent.action.SCREEN_OFF")) {
                NetworkSpeedService.this.PauseNotifying();
                if (!NetworkSpeedService.this.mNotificationOnLockScreen) {
                    NetworkSpeedService.this.mIndicatorNotification.hideNotification();
                }
                NetworkSpeedService.this.mIndicatorNotification.UpdateIndicatorNotification(NetworkSpeedService.this.mSpeed);
            } else if (intent.getAction().equals("android.intent.action.SCREEN_ON")) {
                if (NetworkSpeedService.this.mNotificationOnLockScreen || !NetworkSpeedService.this.mKeyguardManager.isKeyguardLocked()) {
                    NetworkSpeedService.this.mIndicatorNotification.showNotification();
                    NetworkSpeedService.this.RestartNotifying();
                }
            } else if (intent.getAction().equals("android.intent.action.USER_PRESENT")) {
                NetworkSpeedService.this.mIndicatorNotification.showNotification();
                NetworkSpeedService.this.RestartNotifying();
            }
        }
    };
    private boolean mIsSpeedUnitBits = false;

    @Override 
    public IBinder onBind(Intent intent) {
        return null;
    }

    public long GetAllRxBytesWiFi(NetworkStatsManager networkStatsManager) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.set(11, 0);
            calendar.set(12, 0);
            calendar.set(13, 0);
            calendar.set(14, 0);
            return networkStatsManager.querySummaryForDevice(1, "", calendar.getTimeInMillis(), System.currentTimeMillis()).getRxBytes();
        } catch (Exception unused) {
            return -1L;
        }
    }

    public long GetAllRxBytesMobile(NetworkStatsManager networkStatsManager) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.set(11, 0);
            calendar.set(12, 0);
            calendar.set(13, 0);
            calendar.set(14, 0);
            return networkStatsManager.querySummaryForDevice(0, null, calendar.getTimeInMillis(), System.currentTimeMillis()).getRxBytes();
        } catch (Exception unused) {
            return -1L;
        }
    }

    
    public boolean hasPermissionToReadPhoneStats() {
        return ActivityCompat.checkSelfPermission(this, "android.permission.READ_PHONE_STATE") != -1;
    }

    @Override 
    public void onCreate() {
        super.onCreate();
        Log.e("Indicator Service :: ", "Indicator Service Start...");
        this.mLastRxBytes = TrafficStats.getTotalRxBytes();
        this.mLastTxBytes = TrafficStats.getTotalTxBytes();
        this.mLastTime = System.currentTimeMillis();
        this.mSpeed = new InternetSpeed(this);
        this.mKeyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        this.mIndicatorNotification = new NetworkSpeedNotification(this);
    }

    @Override 
    public void onDestroy() {
        super.onDestroy();
        try {
            PauseNotifying();
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            BroadcastReceiver broadcastReceiver = this.mScreenBroadcastReceiver;
            if (broadcastReceiver != null) {
                unregisterReceiver(broadcastReceiver);
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        try {
            RemoveNotification();
        } catch (Exception e3) {
            e3.printStackTrace();
        }
    }

    @Override 
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.e("Indicator Service:", "Indicator service running!");
        HandleConfigChange(intent.getExtras());
        CreateNotification();
        RestartNotifying();
        return 3;
    }

    private void CreateNotification() {
        if (this.mNotificationCreated) {
            return;
        }
        this.mIndicatorNotification.start(this);
        this.mNotificationCreated = true;
    }

    public void RemoveNotification() {
        if (this.mNotificationCreated) {
            this.mIndicatorNotification.stop(this);
            this.mNotificationCreated = false;
        }
    }

    
    public void PauseNotifying() {
        this.mHandler.removeCallbacks(this.mHandlerRunnable);
    }

    
    public void RestartNotifying() {
        this.mHandler.removeCallbacks(this.mHandlerRunnable);
        this.mHandler.post(this.mHandlerRunnable);
    }

    private void HandleConfigChange(Bundle config) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        boolean showNotificationOnLockScreen = StoredPreferencesValue.getShowNotificationOnLockScreen(this);
        this.mNotificationOnLockScreen = showNotificationOnLockScreen;
        if (!showNotificationOnLockScreen) {
            intentFilter.addAction("android.intent.action.USER_PRESENT");
            intentFilter.setPriority(999);
        }
        if (this.mNotificationCreated) {
            unregisterReceiver(this.mScreenBroadcastReceiver);
        }
        registerReceiver(this.mScreenBroadcastReceiver, intentFilter);
        boolean equalsIgnoreCase = StoredPreferencesValue.getSpeedUnit(this).equalsIgnoreCase(getResources().getString(R.string.lbl_bps));
        this.mSpeed.setIsSpeedUnitBits(equalsIgnoreCase);
        this.mIsSpeedUnitBits = equalsIgnoreCase;
        this.mIndicatorNotification.handleConfigChange(config);
    }

    public static String GetUsageInString(final long value) {
        long[] jArr = {T, G, M, K, 1};
        String[] strArr = {"TB", "GB", "MB", "KB", "B"};
        if (value < 1) {
            return "-----";
        }
        for (int i = 0; i < 5; i++) {
            long j = jArr[i];
            if (value >= j) {
                return format(value, j, strArr[i]);
            }
        }
        return "";
    }

    private static String format(final long value, final long divider, final String unit) {
        double d = value;
        if (divider > 1) {
            double d2 = divider;
            Double.isNaN(d);
            Double.isNaN(d2);
            d /= d2;
        }
        return new DecimalFormat("#,##0.#").format(d) + " " + unit;
    }
}
