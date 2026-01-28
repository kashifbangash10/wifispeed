package com.nextguidance.wifiandroidinternetspeedtest5g.ratingdialog;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;


public class DialogManager {
    public static void showMaterialFeedback(Context context, float rating, String email) {
        FragmentManager fragManager = getFragManager(context);
        MaterialFeedback materialFeedback = new MaterialFeedback(email);
        materialFeedback.setRating(rating);
        materialFeedback.show(fragManager, MaterialRating.KEY);
    }

    private static FragmentManager getFragManager(Context context) {
        return ((AppCompatActivity) context).getSupportFragmentManager();
    }
}
