package com.nextguidance.wifiandroidinternetspeedtest5g.wifilist;

import android.app.Dialog;
import android.content.Context;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.nextguidance.wifiandroidinternetspeedtest5g.R;

public class WifiLinkDialog extends Dialog implements View.OnClickListener {
    private Button cancel_button;
    private String capabilities;
    private Button cofirm_button;
    private Context mContext;
    private EditText password_edit;
    private TextView text_name;
    private String text_nameString;
    WifiManager wifiManager;

    public WifiLinkDialog(Context context, int themeResId, String text_nameString, String capabilities) {
        super(context, themeResId);
        this.text_nameString = null;
        this.text_nameString = text_nameString;
        this.capabilities = capabilities;
        this.mContext = context;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View inflate = LayoutInflater.from(this.mContext).inflate(R.layout.setting_wifi_link_dialog, (ViewGroup) null);
        setContentView(inflate);
        initView(inflate);
        this.wifiManager = (WifiManager) getContext().getApplicationContext().getSystemService("wifi");
        this.text_name.setText(this.text_nameString);
        initListener();
    }

    private void initListener() {
        this.cancel_button.setOnClickListener(this);
        this.cofirm_button.setOnClickListener(this);
        this.password_edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (WifiLinkDialog.this.capabilities.contains("WPA") || WifiLinkDialog.this.capabilities.contains("WPA2") || WifiLinkDialog.this.capabilities.contains("WPS")) {
                    if (WifiLinkDialog.this.password_edit.getText() != null || WifiLinkDialog.this.password_edit.getText().toString().length() >= 8) {
                        WifiLinkDialog.this.cofirm_button.setClickable(true);
                    } else {
                        WifiLinkDialog.this.cofirm_button.setClickable(false);
                    }
                } else if (WifiLinkDialog.this.capabilities.contains("WEP")) {
                    if (WifiLinkDialog.this.password_edit.getText() != null || WifiLinkDialog.this.password_edit.getText().toString().length() >= 8) {
                        WifiLinkDialog.this.cofirm_button.setClickable(true);
                    } else {
                        WifiLinkDialog.this.cofirm_button.setClickable(false);
                    }
                }
            }
        });
    }

    private void initView(View view) {
        this.text_name = (TextView) view.findViewById(R.id.wifi_title);
        this.password_edit = (EditText) view.findViewById(R.id.password_edit);
        this.cancel_button = (Button) view.findViewById(R.id.cancel_button);
        this.cofirm_button = (Button) view.findViewById(R.id.cofirm_button);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.cancel_button) {
            dismiss();
        } else if (id != R.id.cofirm_button) {
        } else {
            try {
                connectToWifi(this.text_nameString, this.password_edit.getText().toString());
                dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void connectToWifi(final String networkSSID, final String networkPassword) {
        if (!this.wifiManager.isWifiEnabled()) {
            this.wifiManager.setWifiEnabled(true);
        }
        WifiConfiguration wifiConfiguration = new WifiConfiguration();
        wifiConfiguration.SSID = String.format("\"%s\"", networkSSID);
        wifiConfiguration.preSharedKey = String.format("\"%s\"", networkPassword);
        int addNetwork = this.wifiManager.addNetwork(wifiConfiguration);
        this.wifiManager.disconnect();
        this.wifiManager.enableNetwork(addNetwork, true);
        this.wifiManager.reconnect();
    }
}
