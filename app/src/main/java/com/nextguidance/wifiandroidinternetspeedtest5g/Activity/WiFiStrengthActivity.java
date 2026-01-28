package com.nextguidance.wifiandroidinternetspeedtest5g.Activity;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.preference.PreferenceManager;
import android.text.format.Formatter;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.nextguidance.wifiandroidinternetspeedtest5g.Constant.AppConstants;
import com.nextguidance.wifiandroidinternetspeedtest5g.ArcSeekBar;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;

import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

public class WiFiStrengthActivity extends AppCompatActivity {

    ImageView back_btn;
    private ArcSeekBar circleProgress;
    public CountDownTimer countDownTimer;
    public CountDownTimer countDownTimerUbicacion;
    private DhcpInfo dhcpInfo;
    private int intensidadSignal;
    private LinearLayout layoutCanal;
    private LinearLayout layoutFrecuencia;
    private int nivelRssi;
    Animation objAnimation;
    public SharedPreferences preferenciasCompartidas;
    RelativeLayout rel_ad_layout;
    TextView strength_val;
    public int tiempoMilisegundos = 700;
    private TextView txtBSSID;
    private TextView txtCanal;
    private TextView txtDNS;
    private TextView txtDireccionIP;
    private TextView txtDireccionMAC;
    private TextView txtFrecuencia;
    private TextView txtIntensidadSignal;
    private TextView txtMascaraSubred;
    private TextView txtNombreRed;
    private TextView txtPuertoEnlace;
    private TextView txtRedOculta;
    private TextView txtRssi;
    private TextView txtVelocidad;
    private WifiInfo wifiInfo;
    private WifiManager wifiManager;

    public int calculateSignalLevel(int i, int i2) {
        if (i <= -100) {
            return 0;
        }
        if (i >= -50) {
            return i2 - 1;
        }
        return (int) (((i - (-100)) * (i2 - 1)) / 50.0f);
    }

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
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
//        getWindow().setFlags(1024,1024);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        AppConstants.overridePendingTransitionEnter(this);
        setContentView(R.layout.activity_wifi_strength);


        View rootLayout = findViewById(R.id.mainLayout);

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);

            return WindowInsetsCompat.CONSUMED;
        });

        BannerIDCardAds();
        this.preferenciasCompartidas = PreferenceManager.getDefaultSharedPreferences(this);
        this.objAnimation = AnimationUtils.loadAnimation(this, R.anim.viewpush);
        ImageView imageView = (ImageView) findViewById(R.id.back_btn);
        this.back_btn = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View v) {
                v.startAnimation(WiFiStrengthActivity.this.objAnimation);
                WiFiStrengthActivity.this.onBackPressed();
            }
        });
        this.strength_val = (TextView) findViewById(R.id.strength_val);
        this.circleProgress = (ArcSeekBar) findViewById(R.id.circleProgress);
        this.txtNombreRed = (TextView) findViewById(R.id.txtNombreRed);
        this.txtRssi = (TextView) findViewById(R.id.txtRssi);
        this.txtIntensidadSignal = (TextView) findViewById(R.id.txtIntensidadSignal);
        this.txtVelocidad = (TextView) findViewById(R.id.txtVelocidad);
        this.txtDireccionIP = (TextView) findViewById(R.id.txtDireccionIP);
        this.txtDireccionMAC = (TextView) findViewById(R.id.txtDireccionMAC);
        this.txtPuertoEnlace = (TextView) findViewById(R.id.txtPuertoEnlace);
        this.txtMascaraSubred = (TextView) findViewById(R.id.txtMascaraSubred);
        this.txtBSSID = (TextView) findViewById(R.id.txtBSSID);
        this.txtRedOculta = (TextView) findViewById(R.id.txtRedOculta);
        this.txtFrecuencia = (TextView) findViewById(R.id.txtFrecuencia);
        this.txtCanal = (TextView) findViewById(R.id.txtCanal);
        this.txtDNS = (TextView) findViewById(R.id.txtDNS);
        this.layoutFrecuencia = (LinearLayout) findViewById(R.id.layoutFrecuencia);
        this.layoutCanal = (LinearLayout) findViewById(R.id.layoutCanal);
        if (Build.VERSION.SDK_INT < 21) {
            this.layoutFrecuencia.setVisibility(View.GONE);
            this.layoutCanal.setVisibility(View.GONE);
        }
        solicitarPermisos();
    }

    public void actualizarIntensidadWifi(int i) {
        this.countDownTimer = new CountDownTimer(60000L, i) { 
            @Override 
            public void onTick(long j) {
                WiFiStrengthActivity.this.procesoActualizarIntensidadWifi();
            }

            @Override 
            public void onFinish() {
                WiFiStrengthActivity.this.procesoActualizarIntensidadWifi();
                WiFiStrengthActivity.this.countDownTimer.start();
            }
        }.start();
    }

    public void procesoActualizarIntensidadWifi() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        this.wifiManager = wifiManager;
        WifiInfo connectionInfo = wifiManager.getConnectionInfo();
        this.wifiInfo = connectionInfo;
        this.nivelRssi = calculateSignalLevel(connectionInfo.getRssi(), 101);
        this.intensidadSignal = calculateSignalLevel(this.wifiInfo.getRssi(), 5);
        this.dhcpInfo = this.wifiManager.getDhcpInfo();
        try {
            this.txtNombreRed.setText(this.wifiInfo.getSSID().replace("\"", ""));
            TextView textView = this.txtRssi;
            textView.setText(this.wifiInfo.getRssi() + " dBm");
            this.txtIntensidadSignal.setText(obtenerIntensidadSignal(this.intensidadSignal));
            TextView textView2 = this.txtVelocidad;
            textView2.setText(this.wifiInfo.getLinkSpeed() + " Mbps");
            this.txtDireccionIP.setText(Formatter.formatIpAddress(this.wifiInfo.getIpAddress()));
            this.txtDireccionMAC.setText(obtenerDireccionMAC());
            this.txtPuertoEnlace.setText(Formatter.formatIpAddress(this.dhcpInfo.gateway));
            this.txtMascaraSubred.setText(getMascaraSubred());
            this.txtBSSID.setText(this.wifiInfo.getBSSID().toUpperCase());
            if (this.wifiInfo.getHiddenSSID()) {
                this.txtRedOculta.setText(getResources().getString(R.string.si));
            } else {
                this.txtRedOculta.setText(getResources().getString(R.string.no));
            }
            if (Build.VERSION.SDK_INT >= 21) {
                TextView textView3 = this.txtFrecuencia;
                textView3.setText(this.wifiInfo.getFrequency() + " MHz");
                this.txtCanal.setText(String.valueOf(getCanal(this.wifiInfo.getFrequency())));
            }
            TextView textView4 = this.txtDNS;
            textView4.setText(Formatter.formatIpAddress(this.dhcpInfo.dns1) + "\n" + Formatter.formatIpAddress(this.dhcpInfo.dns2));
        } catch (NullPointerException unused) {
            limpiarCampos();
        }
        this.circleProgress.setProgress(this.nivelRssi);
        TextView textView5 = this.strength_val;
        textView5.setText("" + this.nivelRssi + "");
    }

    @Override 
    public void onDestroy() {
        super.onDestroy();
        CountDownTimer countDownTimer = this.countDownTimer;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        CountDownTimer countDownTimer2 = this.countDownTimerUbicacion;
        if (countDownTimer2 != null) {
            countDownTimer2.cancel();
        }
    }

    public void limpiarCampos() {
        this.txtNombreRed.setText("");
        this.txtRssi.setText("");
        this.txtIntensidadSignal.setText("");
        this.txtVelocidad.setText("");
        this.txtDireccionIP.setText("");
        this.txtDireccionMAC.setText("");
        this.txtPuertoEnlace.setText("");
        this.txtMascaraSubred.setText("");
        this.txtBSSID.setText("");
        this.txtRedOculta.setText("");
        this.txtFrecuencia.setText("");
        this.txtCanal.setText("");
        this.txtDNS.setText("");
    }

    private void solicitarPermisos() {
        ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 1);
    }

    @Override 
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1) {
            if (iArr.length <= 0 || iArr[0] != 0) {
                actualizarIntensidadWifi(this.tiempoMilisegundos);
            } else if (!wifiActivado()) {
                alertaActivarWifi();
            } else if (!conectadoWifi()) {
                Toast.makeText(this, "" + getResources().getString(R.string.no_conectado), Toast.LENGTH_SHORT).show();
            } else if (GPSActivado()) {
                actualizarIntensidadWifi(this.tiempoMilisegundos);
            } else {
                alertaAbrirConfiguracionGPS();
                actualizarIntensidadWifi(this.tiempoMilisegundos);
            }
        }
    }


    public String obtenerDireccionMAC() {
        try {
            return ((WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE)).getConnectionInfo().getMacAddress();
        } catch (Exception unused) {
            return "";
        }
    }

    private boolean wifiActivado() {
        return ((WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
    }

    public void activarWifi() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager.isWifiEnabled()) {
            return;
        }
        wifiManager.setWifiEnabled(true);
    }

    public boolean GPSActivado() {
        return ((LocationManager) getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled("gps");
    }

    public boolean conectadoWifi() {
        return ((ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE)).getNetworkInfo(1).isConnected();
    }

    public void abrirConfiguracionGPS() {
        try {
            startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this, "" + getResources().getString(R.string.no_configuracion_gps), Toast.LENGTH_SHORT).show();
        }
    }

    public int getCanal(int i) {
        if (i == 2484) {
            return 14;
        }
        if (i < 2484) {
            return (i - 2407) / 5;
        }
        return (i / 5) + NotificationManagerCompat.IMPORTANCE_UNSPECIFIED;
    }

    public String getMascaraSubred() {
        String string = getResources().getString(R.string.desconocido);
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface nextElement = networkInterfaces.nextElement();
                if (nextElement.isUp()) {
                    for (InterfaceAddress interfaceAddress : nextElement.getInterfaceAddresses()) {
                        InetAddress address = interfaceAddress.getAddress();
                        if (!address.isLoopbackAddress() && address.getHostAddress().indexOf(":") <= 0) {
                            string = calcularMaskByPrefixLength(interfaceAddress.getNetworkPrefixLength());
                        }
                    }
                }
            }
        } catch (Exception unused) {
        }
        return string;
    }

    public static String calcularMaskByPrefixLength(int i) {
        int i2 = (-1) << (32 - i);
        int[] iArr = new int[4];
        for (int i3 = 0; i3 < 4; i3++) {
            iArr[3 - i3] = (i2 >> (i3 * 8)) & 255;
        }
        String str = "" + iArr[0];
        for (int i4 = 1; i4 < 4; i4++) {
            str = str + "." + iArr[i4];
        }
        return str;
    }

    public String obtenerIntensidadSignal(int i) {
        if (i == 0) {
            return getResources().getString(R.string.sin_cobertura);
        }
        if (i == 1) {
            return getResources().getString(R.string.baja_cobertura);
        }
        if (i == 2) {
            return getResources().getString(R.string.buena);
        }
        if (i == 3) {
            return getResources().getString(R.string.muy_buena);
        }
        if (i != 4) {
            return getResources().getString(R.string.desconocido);
        }
        return getResources().getString(R.string.excelente);
    }

    public void alertaActivarWifi() {
        final Dialog dialog = new Dialog(this, R.style.TransparentBackground);
        dialog.setContentView(R.layout.alerta);
        ((TextView) dialog.findViewById(R.id.txtTituloAlerta)).setText(getResources().getString(R.string.app_name));
        ((TextView) dialog.findViewById(R.id.txtResumenAlerta)).setText(getResources().getString(R.string.conexion_wifi));
        ((TextView) dialog.findViewById(R.id.ok_btn)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                view.startAnimation(WiFiStrengthActivity.this.objAnimation);
                if (Build.VERSION.SDK_INT < 29) {
                    WiFiStrengthActivity.this.activarWifi();
                } else {
                    WiFiStrengthActivity.this.startActivityForResult(new Intent("android.settings.panel.action.WIFI"), 1);
                }
                WiFiStrengthActivity wiFiStrengthActivity = WiFiStrengthActivity.this;
                wiFiStrengthActivity.actualizarIntensidadWifi(wiFiStrengthActivity.tiempoMilisegundos);
                dialog.dismiss();
            }
        });
        ((TextView) dialog.findViewById(R.id.cancel_btn)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                view.startAnimation(WiFiStrengthActivity.this.objAnimation);
                WiFiStrengthActivity wiFiStrengthActivity = WiFiStrengthActivity.this;
                wiFiStrengthActivity.actualizarIntensidadWifi(wiFiStrengthActivity.tiempoMilisegundos);
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void alertaAbrirConfiguracionGPS() {
        final Dialog dialog = new Dialog(this, R.style.TransparentBackground);
        dialog.setContentView(R.layout.alerta);
        ((LottieAnimationView) dialog.findViewById(R.id.animacionLottie)).setAnimation("gps.json");
        ((TextView) dialog.findViewById(R.id.txtTituloAlerta)).setText(getResources().getString(R.string.app_name));
        ((TextView) dialog.findViewById(R.id.txtResumenAlerta)).setText(getResources().getString(R.string.activar_gps));
        ((TextView) dialog.findViewById(R.id.ok_btn)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                view.startAnimation(WiFiStrengthActivity.this.objAnimation);
                WiFiStrengthActivity.this.abrirConfiguracionGPS();
                dialog.dismiss();
            }
        });
        ((TextView) dialog.findViewById(R.id.cancel_btn)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                view.startAnimation(WiFiStrengthActivity.this.objAnimation);
                dialog.dismiss();
            }
        });
        dialog.show();
    }





    @Override 
    public void onBackPressed() {
        super.onBackPressed();
        CountDownTimer countDownTimer = this.countDownTimer;
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        CountDownTimer countDownTimer2 = this.countDownTimerUbicacion;
        if (countDownTimer2 != null) {
            countDownTimer2.cancel();
        }

        BackScreen();
    }



    
    public void BackScreen() {
       
        finish();
        AppConstants.overridePendingTransitionExit(this);
    }
}
