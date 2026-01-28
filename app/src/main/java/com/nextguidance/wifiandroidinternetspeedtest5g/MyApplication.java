package com.nextguidance.wifiandroidinternetspeedtest5g;

import android.content.Context;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.facebook.ads.AudienceNetworkAds;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.nextguidance.wifiandroidinternetspeedtest5g.Constant.FastSave;

public class MyApplication extends MultiDexApplication {
    private static MyApplication fire_base_app;

    private static final String TAG = MyApplication.class.getSimpleName();
    private AppOpenAds appOpenManager;
    public static synchronized MyApplication getInstance() {
        MyApplication fireBaseInitializeApp;
        synchronized (MyApplication.class) {
            fireBaseInitializeApp = fire_base_app;
        }
        return fireBaseInitializeApp;
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        fire_base_app = this;

        FastSave.init(getApplicationContext());
        AudienceNetworkAds.isInitialized(this);
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });
        appOpenManager = new AppOpenAds(this);
    }

    @Override // androidx.multidex.MultiDexApplication, android.content.ContextWrapper
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }






}
