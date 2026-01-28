package com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.StoredPreferencesValue;


public final class BootCompleteReceiver extends BroadcastReceiver {
    @Override 
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null || !intent.getAction().equals("android.intent.action.BOOT_COMPLETED")) {
            return;
        }
        StoredPreferencesValue.setNotifyIndicatorOnOff(false, context);
        boolean notifyIndicatorOnOff = StoredPreferencesValue.getNotifyIndicatorOnOff(context);
        if (StoredPreferencesValue.getIndicatorStartOnBoot(context) && notifyIndicatorOnOff) {
            new NetworkSpeedHelper().StartIndicatorService(context);
        }
    }
}
