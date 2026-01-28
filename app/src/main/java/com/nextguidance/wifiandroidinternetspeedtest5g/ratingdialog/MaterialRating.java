package com.nextguidance.wifiandroidinternetspeedtest5g.ratingdialog;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;


public class MaterialRating extends DialogFragment implements RatingBar.OnRatingBarChangeListener {
    public static final String KEY = "fragment_rate";
    private View theDialogView;

    @Override 
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        MaterialAlertDialogBuilder materialAlertDialogBuilder = new MaterialAlertDialogBuilder(requireActivity(), R.style.TransparentBackground);
        this.theDialogView = onCreateView(LayoutInflater.from(requireActivity()), null, savedInstanceState);
        materialAlertDialogBuilder.setCancelable(false);
        materialAlertDialogBuilder.setView(this.theDialogView);
        return materialAlertDialogBuilder.create();
    }

    @Override 
    public View getView() {
        return this.theDialogView;
    }

    @Override 
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View inflate = inflater.inflate(R.layout.lib_material_fragment_rating, container);
        ((Button) inflate.findViewById(R.id.rating_btn_later)).setOnClickListener(new View.OnClickListener() { // from class: com.gsbussiness.wifimeter.ratingdialog.-$$Lambda$MaterialRating$WnbrRn9aW_enGP4Ub_D94_eUalE
            @Override 
            public final void onClick(View view) {
                MaterialRating.this.lambda$onCreateView$0$MaterialRating(view);
            }
        });
        ((Button) inflate.findViewById(R.id.rating_btn_send)).setOnClickListener(new View.OnClickListener() { // from class: com.gsbussiness.wifimeter.ratingdialog.-$$Lambda$MaterialRating$-5UNypmiPJwgSB-Ytrqph0o-hk8
            @Override 
            public final void onClick(View view) {
                MaterialRating.this.lambda$onCreateView$1$MaterialRating(view);
            }
        });
        ((RatingBar) inflate.findViewById(R.id.rating_bar)).setOnRatingBarChangeListener(this);
        return inflate;
    }

    public  void lambda$onCreateView$0$MaterialRating(View view) {
        dismiss();
    }

    public  void lambda$onCreateView$1$MaterialRating(View view) {
        Toast.makeText(getActivity(), "Please select 5 star rating!", Toast.LENGTH_SHORT).show();
    }

    @Override 
    public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
        if (v < 5.0f) {
            if (v > 0.0f) {
                DialogManager.showMaterialFeedback(getActivity(), v, "");
                dismiss();
                return;
            }
            return;
        }
        String packageName = requireActivity().getPackageName();
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + packageName)));
        } catch (ActivityNotFoundException unused) {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
        }
        dismiss();
    }
}
