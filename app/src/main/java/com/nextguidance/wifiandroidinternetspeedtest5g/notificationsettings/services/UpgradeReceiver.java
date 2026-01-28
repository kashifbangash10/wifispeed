package com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.StoredPreferencesValue;


public final class UpgradeReceiver extends BroadcastReceiver {
    @Override 
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null || !intent.getAction().equals("android.intent.action.MY_PACKAGE_REPLACED") || !StoredPreferencesValue.getNotifyIndicatorOnOff(context)) {
            return;
        }
        new NetworkSpeedHelper().StartIndicatorService(context);
    }
}
