package com.nextguidance.wifiandroidinternetspeedtest5g.ratingdialog;

import android.app.Dialog;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;


public class MaterialFeedback extends DialogFragment {
    private static final String RATING_KEY = "rating";
    private String deviceInfo;
    public String email;
    private EditText et_input;
    public float rating;
    private View theDialogView;

    public MaterialFeedback(String email) {
        this.email = email;
    }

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
        final View inflate = inflater.inflate(R.layout.lib_material_fragment_feedback, container);
        if (savedInstanceState != null) {
            this.rating = savedInstanceState.getFloat(RATING_KEY);
        }
        ((Button) inflate.findViewById(R.id.bt_maybeLater)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                MaterialFeedback.this.lambda$onCreateView$0$MaterialFeedback(view);
            }
        });
        this.deviceInfo = "Device Info:";
        this.deviceInfo += "\n OS Version: " + System.getProperty("os.version") + "(" + Build.VERSION.INCREMENTAL + ")";
        this.deviceInfo += "\n OS API Level: " + Build.VERSION.SDK_INT;
        this.deviceInfo += "\n Device: " + Build.DEVICE;
        this.deviceInfo += "\n Model (and Product): " + Build.MODEL + " (" + Build.PRODUCT + ")";
        final Editable text = ((EditText) inflate.findViewById(R.id.et_feedback)).getText();
        ((Button) inflate.findViewById(R.id.bt_feedbackSend)).setOnClickListener(new View.OnClickListener() { 
            @Override 
            public final void onClick(View view) {
                MaterialFeedback.this.lambda$onCreateView$1$MaterialFeedback(text, inflate, view);
            }
        });
        return inflate;
    }

    public  void lambda$onCreateView$0$MaterialFeedback(View view) {
        dismiss();
    }

    public  void lambda$onCreateView$1$MaterialFeedback(Editable editable, View view, View view2) {
        if (view2.getId() == R.id.bt_feedbackSend) {
            if ((editable != null ? editable.length() : 0) > 0) {
                Intent intent = new Intent("android.intent.action.SEND");
                intent.setType("plain/text");
                intent.putExtra("android.intent.extra.EMAIL", new String[]{this.email});
                intent.putExtra("android.intent.extra.SUBJECT", getString(R.string.app_name) + " App Rating...!");
                intent.putExtra("android.intent.extra.TEXT", "Stars: " + this.rating + "\n\nFeedback: " + ((Object) editable) + "\n\n" + this.deviceInfo);
                ResolveInfo resolveInfo = null;
                for (ResolveInfo resolveInfo2 : requireActivity().getPackageManager().queryIntentActivities(intent, 0)) {
                    if (resolveInfo2.activityInfo.packageName.endsWith(".gm") || resolveInfo2.activityInfo.name.toLowerCase().contains("gmail")) {
                        resolveInfo = resolveInfo2;
                    }
                }
                if (resolveInfo != null) {
                    intent.setClassName(resolveInfo.activityInfo.packageName, resolveInfo.activityInfo.name);
                }
                startActivity(intent);
                dismiss();
            }
        }
        if (view2.getId() == R.id.bt_feedbackSend) {
            EditText editText = (EditText) view.findViewById(R.id.et_feedback);
            this.et_input = editText;
            editText.setError("Please enter at least 10 characters.");
            return;
        }
        dismiss();
    }

    public void setRating(float rating) {
        this.rating = rating;
    }
}
