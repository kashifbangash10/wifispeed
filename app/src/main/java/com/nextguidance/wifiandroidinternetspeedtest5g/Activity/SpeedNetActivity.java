package com.nextguidance.wifiandroidinternetspeedtest5g.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.aries.ui.widget.menu.MenuItemEntity;
import com.aries.ui.widget.menu.UIPopupMenu;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.nextguidance.wifiandroidinternetspeedtest5g.BuildConfig;
import com.nextguidance.wifiandroidinternetspeedtest5g.Thread.DevilDownloadTest;
import com.nextguidance.wifiandroidinternetspeedtest5g.Thread.GetSpeedTestHostsHandler;
import com.nextguidance.wifiandroidinternetspeedtest5g.HttpUploadTest;
import com.nextguidance.wifiandroidinternetspeedtest5g.DataBase.MyDatabaseHelper;
import com.nextguidance.wifiandroidinternetspeedtest5g.Thread.PingTest;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;
import com.nextguidance.wifiandroidinternetspeedtest5g.Constant.ScreenshotUtil;
import com.jtv7.rippleswitchlib.RippleSwitch;

import pk.farimarwat.speedtest.TestDownloader;
import pk.farimarwat.speedtest.TestUploader;

import org.achartengine.model.XYMultipleSeriesDataset;
import org.achartengine.model.XYSeries;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class SpeedNetActivity extends AppCompatActivity implements RippleSwitch.OnCheckedChangeListener {
    static int position = 0;
    static int lastPosition = 0;
    GetSpeedTestHostsHandler getSpeedTestHostsHandler = null;
    HashSet<String> tempBlackList;
    private TextView hostname, locationname, type_of_network;
    private TextView fhost, fping, flocation, fdownload, fupload, mhead, mdatametartype;
    private Typeface type;
    private TextView pingTextView, downloadTextView, uploadTextView;
    private Button startButton, ratingme;
    private RippleSwitch rs;
    private ImageView speedface;
    private Bitmap bitmap;
    private static final int APP_PERMISSION_REQUEST = 102;

    private DecimalFormat dec;
    private DecimalFormat decmbs;
    int timer = 0;
    private UIPopupMenu uiPopupMenu;
    List<MenuItemEntity> listMenus = new ArrayList<>();
    ImageView back_btn;
    Animation push_animation;

    private TestDownloader mBuilderDownload;
    private TestUploader mBuilderUpload;
    private int mTimeOut = 15;
    private int mConnectionType = 2; // Multiple threads

    @Override
    public void onResume() {
        super.onResume();

        getSpeedTestHostsHandler = new GetSpeedTestHostsHandler();
        getSpeedTestHostsHandler.start();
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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setFlags(1024,1024);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_speed_net);

        View rootLayout = findViewById(R.id.mainLayout);
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);

            return WindowInsetsCompat.CONSUMED;
        });


        BannerIDCardAds();
        this.push_animation = AnimationUtils.loadAnimation(this, R.anim.view_push);
        back_btn = findViewById(R.id.back_btn);
        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(SpeedNetActivity.this.push_animation);
                onBackPressed();
            }
        });

        SharedPreferences prefs = SpeedNetActivity.this.getSharedPreferences("MyPrefsFile", MODE_PRIVATE);
        String Privacy = prefs.getString("Policy", "1st");
        if (Privacy.equals("1st")) {
            ShowPolicy();
        } else {

        }


        startButton = (Button) findViewById(R.id.startButton);
        ratingme = findViewById(R.id.thisapprating);

        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(ratingme, "alpha", 1f, .3f);
        fadeOut.setDuration(1600);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(ratingme, "alpha", .3f, 1f);
        fadeIn.setDuration(1600);
        final AnimatorSet mAnimationSet = new AnimatorSet();
        mAnimationSet.play(fadeIn).after(fadeOut);
        mAnimationSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                mAnimationSet.start();
                timer++;
            }
        });
        mAnimationSet.start();


        speedface = findViewById(R.id.imageView);


        dec = new DecimalFormat("#.##");
        decmbs = new DecimalFormat("#.###");

        tempBlackList = new HashSet<>();
        getSpeedTestHostsHandler = new GetSpeedTestHostsHandler();
        getSpeedTestHostsHandler.start();


        hostname = findViewById(R.id.host);
        locationname = findViewById(R.id.location);
        pingTextView = (TextView) findViewById(R.id.pingTextView);
        type_of_network = findViewById(R.id.type);
        mhead = findViewById(R.id.heder);
        mdatametartype = findViewById(R.id.datametartype);
        downloadTextView = (TextView) findViewById(R.id.downloadTextView);
        uploadTextView = (TextView) findViewById(R.id.uploadTextView);

        fhost = findViewById(R.id.fhost);
        fping = findViewById(R.id.fping);
        flocation = findViewById(R.id.flocation);
        fdownload = findViewById(R.id.textView2);
        fupload = findViewById(R.id.textView3);

        type = Typeface.createFromAsset(getAssets(), "fonts/Sans.ttf");


        fhost.setTypeface(type);
        fping.setTypeface(type);
        flocation.setTypeface(type);
        fdownload.setTypeface(type);
        fupload.setTypeface(type);

        type_of_network.setTypeface(type);
        mhead.setTypeface(type);
        mdatametartype.setTypeface(type);

        downloadTextView.setTypeface(type);
        uploadTextView.setTypeface(type);

        hostname.setTypeface(type);
        locationname.setTypeface(type);
        pingTextView.setTypeface(type);

        startButton.setTypeface(type);


        rs = findViewById(R.id.rippleSwitch);
        rs.setOnCheckedChangeListener(SpeedNetActivity.this);


        ratingme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                uiPopupMenu = new UIPopupMenu(SpeedNetActivity.this);
                listMenus.clear();
                listMenus.add(new MenuItemEntity(R.drawable.ic_like, "Rate Me!"));
                listMenus.add(new MenuItemEntity(R.drawable.ic_policeman, "Privacy Policy"));
                listMenus.add(new MenuItemEntity(R.drawable.ic_baseline_history_24, "History"));
                uiPopupMenu
                        .setAlpha(0.5f)
                        .setMargin(0, 0, 0, 0)
                        .setMenuItems(listMenus)
                        .setOnMenuItemClickListener(new UIPopupMenu.OnMenuItemClickListener() {
                            @Override
                            public void onMenuItemClick(int position) {
                                if (position == 0) {
                                    Apprating();
                                } else if (position == 1) {
                                    ShowPolicy();
                                } else if (position == 2) {
                                    Intent next = new Intent(SpeedNetActivity.this, HistoryActivity.class);
                                    SpeedNetActivity.this.startActivity(next);
                                }
                            }
                        })
                        .setAnimationEnable(true)
                        .showAsDropDown(ratingme, -200, 0);

            }
        });


        ConnectivityManager cm = (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null) {
            if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                type_of_network.setText("WIFI");
            } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                type_of_network.setText("MOBILE");
            } else {
                type_of_network.setText("OFF");
            }
        }


        startButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startButton.setText("Running");
                startButton.setTextColor(getResources().getColor(R.color.my_app_blue));

                mainrun();


            }
        });
    }

    public void mainrun() {
        startButton.setEnabled(false);

        if (getSpeedTestHostsHandler == null) {
            getSpeedTestHostsHandler = new GetSpeedTestHostsHandler();
            getSpeedTestHostsHandler.start();
        }

        new Thread(new Runnable() {
            RotateAnimation rotate;
            ImageView barImageView = (ImageView) findViewById(R.id.barImageView);


            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mhead.setText("Selecting best server");
                    }
                });

                int timeCount = 600;
                while (!getSpeedTestHostsHandler.isFinished()) {
                    timeCount--;
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                    }
                    if (timeCount <= 0) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "No Connection...", Toast.LENGTH_LONG).show();
                                startButton.setEnabled(true);
                                startButton.setText("Restart Test");
                                try {
                                    mhead.setText(R.string.app_name);
                                } catch (Exception O) {
                                }
                            }
                        });
                        getSpeedTestHostsHandler = null;
                        return;
                    }
                }

                HashMap<Integer, String> mapKey = getSpeedTestHostsHandler.getMapKey();
                HashMap<Integer, List<String>> mapValue = getSpeedTestHostsHandler.getMapValue();
                double selfLat = getSpeedTestHostsHandler.getSelfLat();
                double selfLon = getSpeedTestHostsHandler.getSelfLon();
                double tmp = 19349458;
                double dist = 0.0;
                int findServerIndex = 0;
                for (int index : mapKey.keySet()) {
                    if (tempBlackList.contains(mapValue.get(index).get(5))) {
                        continue;
                    }

                    Location source = new Location("Source");
                    source.setLatitude(selfLat);
                    source.setLongitude(selfLon);

                    List<String> ls = mapValue.get(index);
                    Location dest = new Location("Dest");
                    dest.setLatitude(Double.parseDouble(ls.get(0)));
                    dest.setLongitude(Double.parseDouble(ls.get(1)));

                    double distance = source.distanceTo(dest);
                    if (tmp > distance) {
                        tmp = distance;
                        dist = distance;
                        findServerIndex = index;
                    }
                }
                String testAddr = mapKey.get(findServerIndex).replace("http://", "https://");
                final List<String> info = mapValue.get(findServerIndex);
                final double distance = dist;

                if (info == null) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            mhead.setText("There was a problem");
                        }
                    });
                    return;
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        hostname.setText(info.get(5));
                        locationname.setText(info.get(3));
                    }
                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        pingTextView.setText("0 ms");
                        if (rs.isChecked()) {
                            downloadTextView.setText("0 MB/s");
                            uploadTextView.setText("0 MB/s");
                        } else {
                            downloadTextView.setText("0 Mbps");
                            uploadTextView.setText("0 Mbps");
                        }

                    }
                });
                final List<Double> pingRateList = new ArrayList<>();
                final List<Double> downloadRateList = new ArrayList<>();
                final List<Double> uploadRateList = new ArrayList<>();
                Boolean pingTestStarted = false;
                Boolean pingTestFinished = false;
                Boolean downloadTestStarted = false;
                Boolean downloadTestFinished = false;
                Boolean uploadTestStarted = false;
                Boolean uploadTestFinished = false;

                final PingTest pingTest = new PingTest(info.get(6).replace(":8080", ""), 3);

                // --- Download Test using Library ---
                String downloadUrl = testAddr.replace(testAddr.split("/")[testAddr.split("/").length - 1], "");
                mBuilderDownload = new TestDownloader.Builder(downloadUrl)
                        .setTimeOUt(mTimeOut)
                        .setThreadsCount(mConnectionType)
                        .addListener(new TestDownloader.TestDownloadListener() {
                            @Override
                            public void onStart() {
                                runOnUiThread(() -> mhead.setText("DOWNLOAD"));
                            }

                            @Override
                            public void onProgress(double progress, double elapsedTimeMillis) {
                                runOnUiThread(() -> {
                                    if (rs.isChecked()) {
                                        downloadTextView.setText(decmbs.format(progress / 8) + " MB/s");
                                        position = getPositionByRate(progress / 8);
                                    } else {
                                        downloadTextView.setText(dec.format(progress) + " Mbps");
                                        position = getPositionByRate(progress);
                                    }
                                    rotate = new RotateAnimation(lastPosition, position, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                                    rotate.setInterpolator(new LinearInterpolator());
                                    rotate.setDuration(100);
                                    barImageView.startAnimation(rotate);
                                    lastPosition = position;
                                });
                            }

                            @Override
                            public void onFinished(double finalprogress, int datausedinkb, double elapsedTimeMillis) {
                                runOnUiThread(() -> {
                                    if (rs.isChecked()) {
                                        downloadTextView.setText(decmbs.format(finalprogress / 8) + " MB/s");
                                    } else {
                                        downloadTextView.setText(dec.format(finalprogress) + " Mbps");
                                    }
                                    // Start Upload Test
                                    if (mBuilderUpload != null) mBuilderUpload.start();
                                });
                            }

                            @Override
                            public void onError(String msg) {
                                Log.e("SpeedTest", "Download Error: " + msg);
                            }
                        })
                        .build();

                // --- Upload Test using Library ---
                mBuilderUpload = new TestUploader.Builder(testAddr)
                        .setTimeOUt(mTimeOut)
                        .setThreadsCount(mConnectionType)
                        .addListener(new TestUploader.TestUploadListener() {
                            @Override
                            public void onStart() {
                                runOnUiThread(() -> mhead.setText("UPLOAD"));
                            }

                            @Override
                            public void onProgress(double progress, double elapsedTimeMillis) {
                                runOnUiThread(() -> {
                                    if (rs.isChecked()) {
                                        uploadTextView.setText(decmbs.format(progress / 8) + " MB/s");
                                        position = getPositionByRate(progress / 8);
                                    } else {
                                        uploadTextView.setText(dec.format(progress) + " Mbps");
                                        position = getPositionByRate(progress);
                                    }
                                    rotate = new RotateAnimation(lastPosition, position, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                                    rotate.setInterpolator(new LinearInterpolator());
                                    rotate.setDuration(100);
                                    barImageView.startAnimation(rotate);
                                    lastPosition = position;
                                });
                            }

                            @Override
                            public void onFinished(double finalprogress, int datausedinkb, double elapsedTimeMillis) {
                                runOnUiThread(() -> {
                                    if (rs.isChecked()) {
                                        uploadTextView.setText(decmbs.format(finalprogress / 8) + " MB/s");
                                    } else {
                                        uploadTextView.setText(dec.format(finalprogress) + " Mbps");
                                    }
                                    finishTest();
                                });
                            }

                            @Override
                            public void onError(String msg) {
                                Log.e("SpeedTest", "Upload Error: " + msg);
                                runOnUiThread(() -> finishTest());
                            }
                        })
                        .build();


                pingTest.start();
                while (!pingTest.isFinished()) {
                    try {
                        pingRateList.add(pingTest.getInstantRtt());
                        runOnUiThread(() -> {
                            pingTextView.setText(dec.format(pingTest.getInstantRtt()) + " ms");
                            mhead.setText("PING");
                        });
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        break;
                    }
                }

                runOnUiThread(() -> {
                    pingTextView.setText(dec.format(pingTest.getAvgRtt()) + " ms");
                    // Start Download
                    if (mBuilderDownload != null) mBuilderDownload.start();
                });
            }
        }).start();
    }

    private void finishTest() {
        runOnUiThread(() -> {
            startButton.setEnabled(true);
            startButton.setText("Restart Test");

            try {
                mhead.setText(R.string.app_name);
            } catch (Exception O) {
            }
            sharing();

            String currentTime = new SimpleDateFormat("HH:mm a", Locale.getDefault()).format(new Date());
            MyDatabaseHelper myDB = new MyDatabaseHelper(SpeedNetActivity.this);
            myDB.addBook(
                    currentTime.trim(),
                    type_of_network.getText().toString().trim(),
                    pingTextView.getText().toString().trim(),
                    downloadTextView.getText().toString().trim(),
                    uploadTextView.getText().toString().trim());

        });
    }


    public int getPositionByRate(double rate) {
        if (rate <= 1) {
            return (int) (rate * 30);

        } else if (rate <= 10) {
            return (int) (rate * 6) + 30;

        } else if (rate <= 30) {
            return (int) ((rate - 10) * 3) + 90;

        } else if (rate <= 50) {
            return (int) ((rate - 30) * 1.5) + 150;

        } else if (rate <= 100) {
            return (int) ((rate - 50) * 1.2) + 180;
        }

        return 0;
    }

    @Override
    public void onCheckChanged(boolean b) {

        if (rs.isChecked()) {
            mdatametartype.setText("MEGABYTE PER SECOND");
            downloadTextView.setText("0 MB/s");
            uploadTextView.setText("0 MB/s");
            speedface.setImageResource(R.drawable.megabyteps);
        } else {
            mdatametartype.setText("MEGABIT PER SECOND");
            downloadTextView.setText("0 Mbps");
            uploadTextView.setText("0 Mbps");
            speedface.setImageResource(R.drawable.megabitps);
        }

    }

    public void sharing() {
        final AlertDialog.Builder alert = new AlertDialog.Builder(SpeedNetActivity.this, R.style.CustomDialog);
        View mView = getLayoutInflater().inflate(R.layout.share_activity, null);

        LinearLayout resultview = (LinearLayout) mView.findViewById(R.id.result);


        TextView rping = (TextView) mView.findViewById(R.id.rping);//
        TextView rdownload = (TextView) mView.findViewById(R.id.rdownload);//
        TextView rupload = (TextView) mView.findViewById(R.id.rupload);//
        TextView tping = (TextView) mView.findViewById(R.id.tping);//
        TextView tdownload = (TextView) mView.findViewById(R.id.tdownload);//
        TextView tupload = (TextView) mView.findViewById(R.id.tupload);//

        Button share = (Button) mView.findViewById(R.id.closed);

        TextView sheader = (TextView) mView.findViewById(R.id.sharehead);
        TextView subhead = (TextView) mView.findViewById(R.id.subhead);

        TextView times = (TextView) mView.findViewById(R.id.timeview);
        TextView dates = (TextView) mView.findViewById(R.id.dateview);

        String currentTime = new SimpleDateFormat("HH:mm:ss a", Locale.getDefault()).format(new Date());
        times.setText(currentTime);

        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        dates.setText(currentDate);

        TextView sharhost = (TextView) mView.findViewById(R.id.thostingname);
        TextView sharlocation = (TextView) mView.findViewById(R.id.tlocationname);

        rping.setTypeface(type);
        rdownload.setTypeface(type);
        rupload.setTypeface(type);
        tping.setTypeface(type);
        tdownload.setTypeface(type);
        tupload.setTypeface(type);
        sheader.setTypeface(type);
        subhead.setTypeface(type);
        sharhost.setTypeface(type);
        sharlocation.setTypeface(type);
        rping.setText(pingTextView.getText().toString());
        rdownload.setText(downloadTextView.getText().toString());
        rupload.setText(uploadTextView.getText().toString());
        sharhost.setText("SERVER : " + hostname.getText().toString());
        sharlocation.setText("LOCATION : " + locationname.getText().toString());

        alert.setView(mView);
        final AlertDialog alertDialog = alert.create();
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.show();

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                share_part();

            }

            public void share_part() {
                bitmap = ScreenshotUtil.getInstance().takeScreenshotForView(resultview);
                Date currentTime = Calendar.getInstance().getTime();
                String mPath = Environment.getExternalStorageDirectory().toString() + "/" + currentTime + "new2.png";
                FileOutputStream fos;
                try {
                    fos = new FileOutputStream(mPath);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    Toast.makeText(SpeedNetActivity.this, mPath, Toast.LENGTH_SHORT).show();
                    fos.flush();
                    fos.close();

                    Log.e("ImageSave", "Saveimage");
                } catch (FileNotFoundException e) {
                    Log.e("GREC", e.getMessage(), e);
                } catch (IOException e) {
                    Log.e("GREC", e.getMessage(), e);
                }

                Uri bmpUri = FileProvider.getUriForFile(SpeedNetActivity.this, BuildConfig.APPLICATION_ID + ".provider", new File(mPath));
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.putExtra(Intent.EXTRA_STREAM, bmpUri);
                intent.setType("image/*");
                startActivity(Intent.createChooser(intent, "Share Image:"));
                alertDialog.dismiss();
            }

        });

    }


    public void Apprating() {

    }

    public void ShowPolicy() {

    }


}
