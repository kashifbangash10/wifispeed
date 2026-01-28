package com.nextguidance.wifiandroidinternetspeedtest5g.Thread;

import android.util.Log;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class DevilDownloadTest extends Thread {

    public String fileURL = "";
    private final AtomicLong totalDownloadedBytes = new AtomicLong(0);
    private final AtomicLong startTime = new AtomicLong(0);
    private final AtomicLong endTime = new AtomicLong(0);
    private boolean finished = false;
    private double instantDownloadRate = 0;
    private double finalDownloadRate = 0;
    private final int timeout = 10; // seconds
    private final int numThreads = 4;

    public DevilDownloadTest(String fileURL) {
        this.fileURL = fileURL;
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd;
        try {
            bd = new BigDecimal(value);
        } catch (Exception ex) {
            return 0.0;
        }
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public double getInstantDownloadRate() {
        return instantDownloadRate;
    }

    public double getFinalDownloadRate() {
        return round(finalDownloadRate, 2);
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public void run() {
        List<String> fileUrls = new ArrayList<>();
        // Most Speedtest servers have these files
        fileUrls.add(fileURL + "random4000x4000.jpg");
        fileUrls.add(fileURL + "random3000x3000.jpg");
        fileUrls.add(fileURL + "random2000x2000.jpg");

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        startTime.set(System.currentTimeMillis());

        for (int i = 0; i < numThreads; i++) {
            executor.execute(new DownloadHandler(fileUrls));
        }

        // Monitoring thread for instant rate
        Thread monitor = new Thread(() -> {
            long lastBytes = 0;
            long lastTime = System.currentTimeMillis();
            
            while (!finished) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
                long currentBytes = totalDownloadedBytes.get();
                long currentTime = System.currentTimeMillis();
                
                double intervalTime = (currentTime - lastTime) / 1000.0;
                if (intervalTime > 0) {
                    double currentRate = (((currentBytes - lastBytes) * 8.0) / (1000 * 1000.0)) / intervalTime;
                    instantDownloadRate = round(currentRate, 2);
                }
                
                lastBytes = currentBytes;
                lastTime = currentTime;

                if ((currentTime - startTime.get()) / 1000.0 >= timeout) {
                    executor.shutdownNow();
                    break;
                }
            }
        });
        monitor.start();

        executor.shutdown();
        try {
            while (!executor.isTerminated()) {
                Thread.sleep(100);
                if ((System.currentTimeMillis() - startTime.get()) / 1000.0 >= timeout + 2) {
                    executor.shutdownNow();
                    break;
                }
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        finished = true;
        endTime.set(System.currentTimeMillis());
        double totalTime = (endTime.get() - startTime.get()) / 1000.0;
        if (totalTime > 0) {
            finalDownloadRate = ((totalDownloadedBytes.get() * 8.0) / (1000 * 1000.0)) / totalTime;
        }
    }

    class DownloadHandler implements Runnable {
        private final List<String> urls;

        public DownloadHandler(List<String> urls) {
            this.urls = urls;
        }

        @Override
        public void run() {
            byte[] buffer = new byte[64 * 1024]; // 64KB buffer
            for (String link : urls) {
                if (Thread.currentThread().isInterrupted()) break;
                try {
                    URL url = new URL(link);
                    HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                    
                    // Trust all certs to avoid handshake issues on some servers
                    TrustManager[] trustAllCerts = new TrustManager[]{
                            new X509TrustManager() {
                                public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                                public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
                                public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
                            }
                    };
                    SSLContext sc = SSLContext.getInstance("SSL");
                    sc.init(null, trustAllCerts, new java.security.SecureRandom());
                    conn.setSSLSocketFactory(sc.getSocketFactory());
                    conn.setHostnameVerifier((hostname, session) -> true);

                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.connect();

                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        InputStream is = conn.getInputStream();
                        int len;
                        while ((len = is.read(buffer)) != -1) {
                            totalDownloadedBytes.addAndGet(len);
                            if (Thread.currentThread().isInterrupted()) break;
                        }
                        is.close();
                    }
                    conn.disconnect();
                } catch (Exception e) {
                    Log.e("DownloadHandler", "Error: " + e.getMessage());
                }
            }
        }
    }
}

