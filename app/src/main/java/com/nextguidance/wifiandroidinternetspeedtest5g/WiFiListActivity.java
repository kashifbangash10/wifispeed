package com.nextguidance.wifiandroidinternetspeedtest5g;

import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.nextguidance.wifiandroidinternetspeedtest5g.Constant.AppConstants;
import com.nextguidance.wifiandroidinternetspeedtest5g.wifilist.CollectionUtils;
import com.nextguidance.wifiandroidinternetspeedtest5g.wifilist.WifiBean;
import com.nextguidance.wifiandroidinternetspeedtest5g.wifilist.WifiLinkDialog;
import com.nextguidance.wifiandroidinternetspeedtest5g.wifilist.WifiListAdapter;
import com.nextguidance.wifiandroidinternetspeedtest5g.wifilist.WifiSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WiFiListActivity extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {

    WifiListAdapter adapter;
    LinearLayout animation_view;
    Dialog dialog;
    ImageView img_back;
    List<ScanResult> mScanResults;
    Animation push_animation;
    List<WifiBean> realWifiList = new ArrayList();
    private SwipeRefreshLayout swipeLayout;
    WifiReceiver wifiListReceiver;
    WifiManager wifiManager;
    RecyclerView wifi_list;

    LinearLayout adContainerView;
    AdView adViewone;

    public void BannerIDCardAds() {
        adContainerView = findViewById(R.id.adsmultyViews);
        adViewone = new AdView(getApplicationContext());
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
    public void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
//            getWindow().setFlags(1024,1024);
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
            AppConstants.overridePendingTransitionEnter(this);
            setContentView(R.layout.activity_wifi_list);

            View rootLayout = findViewById(R.id.mainLayout);

            ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

                v.setPadding(insets.left, insets.top, insets.right, insets.bottom);

                return WindowInsetsCompat.CONSUMED;
            });



            BannerIDCardAds();
            this.wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            this.push_animation = AnimationUtils.loadAnimation(this, R.anim.view_push);
            this.wifi_list = (RecyclerView) findViewById(R.id.wifi_list);
            this.img_back = (ImageView) findViewById(R.id.img_back);
            this.animation_view = (LinearLayout) findViewById(R.id.animation_view);
            SwipeRefreshLayout swipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipe_container);
            this.swipeLayout = swipeRefreshLayout;
            swipeRefreshLayout.setOnRefreshListener(this);
            this.swipeLayout.setColorSchemeResources(17170459, R.color.holo_green_light, R.color.holo_orange_light, R.color.holo_red_light);
            WifiReceiver wifiReceiver = new WifiReceiver();
            this.wifiListReceiver = wifiReceiver;
            registerReceiver(wifiReceiver, new IntentFilter("android.net.wifi.SCAN_RESULTS"));
            this.wifiManager.startScan();
            Toast.makeText(this, "Start Scanning!", Toast.LENGTH_SHORT).show();
            sortScaResult();
            List<ScanResult> scanResults = this.wifiManager.getScanResults();
            this.mScanResults = scanResults;
            this.adapter = new WifiListAdapter(this, scanResults, this.realWifiList) {
                @Override
                public void onFavouriteAdapterClickItem(int position, View view, Object o) {
                }
            };
            this.img_back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.startAnimation(WiFiListActivity.this.push_animation);
                    WiFiListActivity.this.onBackPressed();
                }
            });
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPause() {
        try {
            WifiReceiver wifiReceiver = this.wifiListReceiver;
            if (wifiReceiver != null) {
                unregisterReceiver(wifiReceiver);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onPause();
    }

    class WifiReceiver extends BroadcastReceiver {
        WifiReceiver() {
        }

        @Override
        public void onReceive(Context c, Intent intent) {
            if (intent.getAction().equals("android.net.wifi.SCAN_RESULTS")) {
                WiFiListActivity wiFiListActivity = WiFiListActivity.this;
                wiFiListActivity.mScanResults = wiFiListActivity.wifiManager.getScanResults();
                WiFiListActivity wiFiListActivity2 = WiFiListActivity.this;
                wiFiListActivity2.adapter = new WifiListAdapter(wiFiListActivity2, wiFiListActivity2.mScanResults, WiFiListActivity.this.realWifiList) {
                    @Override
                    public void onFavouriteAdapterClickItem(int position, View view, Object o) {
                        if (view.getId() == R.id.top_view) {
                            if (Build.VERSION.SDK_INT > 28) {
                                WiFiListActivity.this.dialog = new Dialog(WiFiListActivity.this, R.style.TransparentBackground);
                                WiFiListActivity.this.dialog.setContentView(R.layout.dialog_wifi);
                                ((LinearLayout) WiFiListActivity.this.dialog.findViewById(R.id.dialog_ok)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        WiFiListActivity.this.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
                                        WiFiListActivity.this.dialog.dismiss();
                                    }
                                });
                                ((LinearLayout) WiFiListActivity.this.dialog.findViewById(R.id.dialog_cancel)).setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        WiFiListActivity.this.dialog.dismiss();
                                    }
                                });
                                WiFiListActivity.this.dialog.show();
                                return;
                            }
                            WifiBean wifiBean = WiFiListActivity.this.realWifiList.get(position);
                            if (wifiBean.getState().equals(AppConstants.WIFI_STATE_UNCONNECT) || wifiBean.getState().equals(AppConstants.WIFI_STATE_CONNECT)) {
                                if (WifiSupport.getWifiCipher(WiFiListActivity.this.realWifiList.get(position).getCapabilities()) != WifiSupport.WifiCipherType.WIFICIPHER_NOPASS) {
                                    WiFiListActivity.this.noConfigurationWifi(position);
                                    return;
                                }
                                WifiConfiguration isExsits = WifiSupport.isExsits(wifiBean.getWifiName(), WiFiListActivity.this);
                                if (isExsits == null) {
                                    WifiSupport.addNetWork(WifiSupport.createWifiConfig(wifiBean.getWifiName(), null, WifiSupport.WifiCipherType.WIFICIPHER_NOPASS), WiFiListActivity.this);
                                } else {
                                    WifiSupport.addNetWork(isExsits, WiFiListActivity.this);
                                }
                            }
                        }
                    }
                };
                WiFiListActivity.this.wifi_list.setLayoutManager(new LinearLayoutManager(WiFiListActivity.this));
                WiFiListActivity.this.wifi_list.setAdapter(WiFiListActivity.this.adapter);
                WiFiListActivity.this.animation_view.setVisibility(View.GONE);
            }
        }
    }

    public void noConfigurationWifi(int position) {
        WifiLinkDialog wifiLinkDialog = new WifiLinkDialog(this, R.style.dialog_download, this.realWifiList.get(position).getWifiName(), this.realWifiList.get(position).getCapabilities());
        if (wifiLinkDialog.isShowing()) {
            return;
        }
        wifiLinkDialog.show();
    }

    public void sortScaResult() {
        List<ScanResult> noSameName = WifiSupport.noSameName(WifiSupport.getWifiScanResult(this));
        this.realWifiList.clear();
        if (CollectionUtils.isNullOrEmpty(noSameName)) {
            return;
        }
        for (int i = 0; i < noSameName.size(); i++) {
            WifiBean wifiBean = new WifiBean();
            wifiBean.setWifiName(noSameName.get(i).SSID);
            wifiBean.setState(AppConstants.WIFI_STATE_UNCONNECT);
            wifiBean.setCapabilities(noSameName.get(i).capabilities);
            wifiBean.setLevel(WifiSupport.getLevel(noSameName.get(i).level) + "");
            this.realWifiList.add(wifiBean);
            Collections.sort(this.realWifiList);
        }
    }

    @Override
    public void onRefresh() {
        this.wifiManager.startScan();
        Toast.makeText(this, "Start Scanning!", Toast.LENGTH_SHORT).show();
        this.swipeLayout.setRefreshing(false);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();

        BackScreen();
    }


    public void BackScreen() {
        finish();
        AppConstants.overridePendingTransitionExit(this);
    }
}
