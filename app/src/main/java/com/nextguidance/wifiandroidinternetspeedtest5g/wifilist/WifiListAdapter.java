package com.nextguidance.wifiandroidinternetspeedtest5g.wifilist;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.List;

public abstract class WifiListAdapter extends RecyclerView.Adapter<WifiListAdapter.ViewHolder> {
    Context context;
    List<ScanResult> listOfProducts;
    RequestQueue queue;
    List<WifiBean> resultList;

    public interface onItemClickListener {
        void onItemClick(View view, int postion, Object o);
    }

    public abstract void onFavouriteAdapterClickItem(int position, View view, Object o);

    public WifiListAdapter(Context context, List<ScanResult> mScanResults, List<WifiBean> resultList) {
        this.queue = Volley.newRequestQueue(context);
        this.context = context;
        this.listOfProducts = mScanResults;
        this.resultList = resultList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(this.context).inflate(R.layout.wifi_list_item, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, final int position) {
        try {
            holder.SSID.setText(this.listOfProducts.get(position).SSID);
            holder.BSID.setText(this.listOfProducts.get(position).BSSID);
            TextView textView = holder.frequency;
            textView.setText("" + this.listOfProducts.get(position).frequency + "MHz");
            holder.routerName.setSelected(true);
            makeJsonArrayRequest("http://www.macvendorlookup.com/api/v2/" + this.listOfProducts.get(position).BSSID, holder.routerName);
            TextView textView2 = holder.strength;
            textView2.setText("" + this.listOfProducts.get(position).level + "dBm");
            int calculateSignalLevel = WifiManager.calculateSignalLevel(this.listOfProducts.get(position).level, 5);
            String str = this.listOfProducts.get(position).capabilities;
            final WifiBean wifiBean = this.resultList.get(position);
            holder.top_view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    WifiListAdapter.this.onFavouriteAdapterClickItem(position, view, wifiBean);
                }
            });
            if (calculateSignalLevel >= 4) {
                if (!str.toUpperCase().contains("WEP")) {
                    if (!str.toUpperCase().contains("WPA") && !str.toUpperCase().contains("WPA2")) {
                        holder.imagView.setImageResource(R.drawable.wifi_excelent);
                    }
                    holder.imagView.setImageResource(R.drawable.wifi_excelent_locked);
                }
            } else if (calculateSignalLevel >= 4 || calculateSignalLevel < 3) {
                if (calculateSignalLevel >= 3 || calculateSignalLevel < 2) {
                    if (calculateSignalLevel >= 2 || calculateSignalLevel < 1) {
                        if (calculateSignalLevel < 1 && calculateSignalLevel >= 0) {
                            if (!str.toUpperCase().contains("WEP")) {
                                if (!str.toUpperCase().contains("WPA") && !str.toUpperCase().contains("WPA2")) {
                                    holder.imagView.setImageResource(R.drawable.wifi_disabled);
                                }
                                holder.imagView.setImageResource(R.drawable.wifi_disabled_locker);
                            }
                        } else {
                            holder.imagView.setImageResource(R.drawable.wifi_low);
                        }
                    } else if (!str.toUpperCase().contains("WEP")) {
                        if (!str.toUpperCase().contains("WPA") && !str.toUpperCase().contains("WPA2")) {
                            holder.imagView.setImageResource(R.drawable.wifi_low);
                        }
                        holder.imagView.setImageResource(R.drawable.wifi_low_locked);
                    }
                } else if (!str.toUpperCase().contains("WEP")) {
                    if (!str.toUpperCase().contains("WPA") && !str.toUpperCase().contains("WPA2")) {
                        holder.imagView.setImageResource(R.drawable.wifi_med);
                    }
                    holder.imagView.setImageResource(R.drawable.wifi_med_locked);
                }
            } else if (!str.toUpperCase().contains("WEP")) {
                if (!str.toUpperCase().contains("WPA") && !str.toUpperCase().contains("WPA2")) {
                    holder.imagView.setImageResource(R.drawable.wifi_high);
                }
                holder.imagView.setImageResource(R.drawable.wifi_high_locked);
            }
            int i = this.listOfProducts.get(position).level;
            if (i <= -100 || i > -85) {
            }
            holder.dbmStrength.setProgress(Math.abs(((i + 40) * 100) / 60));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return this.listOfProducts.size();
    }


    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView BSID;
        TextView SSID;
        ProgressBar dbmStrength;
        TextView frequency;
        ImageView imagView;
        View itemview;
        TextView routerName;
        TextView strength;
        LinearLayout top_view;

        public ViewHolder(View itemView) {
            super(itemView);
            this.itemview = itemView;
            this.SSID = (TextView) itemView.findViewById(R.id.ssid);
            this.BSID = (TextView) itemView.findViewById(R.id.mac_address);
            this.frequency = (TextView) itemView.findViewById(R.id.channel);
            this.routerName = (TextView) itemView.findViewById(R.id.router);
            this.strength = (TextView) itemView.findViewById(R.id.strength);
            this.top_view = (LinearLayout) itemView.findViewById(R.id.top_view);
            this.imagView = (ImageView) itemView.findViewById(R.id.product_thumb);
            this.dbmStrength = (ProgressBar) itemView.findViewById(R.id.dbm_strength);
        }
    }

    private void makeJsonArrayRequest(String urlJsonArry, final TextView txtResponse) {
        new JsonArrayRequest(urlJsonArry, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                if (response != null) {
                    try {
                        TextView textView = txtResponse;
                        textView.setText(response.getJSONObject(0).getString("company") + "\n" + response.getJSONObject(0).getString("country"));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
            }
        }).setRetryPolicy(new DefaultRetryPolicy(5000, 1, 1.0f));
    }
}
