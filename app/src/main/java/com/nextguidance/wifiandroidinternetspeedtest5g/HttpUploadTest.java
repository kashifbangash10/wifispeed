package com.nextguidance.wifiandroidinternetspeedtest5g;

import android.util.Log;

import java.io.DataOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class HttpUploadTest extends Thread {

    public String fileURL = "";
    private final AtomicLong uploadedBytes = new AtomicLong(0);
    private double finalUploadRate = 0.0;
    private double instantUploadRate = 0;
    private boolean finished = false;
    private long startTime;
    private final int timeout = 10; // seconds
    private final int numThreads = 4;

    public HttpUploadTest(String fileURL) {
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

    public boolean isFinished() {
        return finished;
    }

    public double getInstantUploadRate() {
        return instantUploadRate;
    }

    public double getFinalUploadRate() {
        return round(finalUploadRate, 2);
    }

    @Override
    public void run() {
        try {
            URL url = new URL(fileURL.replace("http://", "https://"));
            uploadedBytes.set(0);
            startTime = System.currentTimeMillis();

            ExecutorService executor = Executors.newFixedThreadPool(numThreads);
            for (int i = 0; i < numThreads; i++) {
                executor.execute(new HandlerUpload(url));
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
                    long currentBytes = uploadedBytes.get();
                    long currentTime = System.currentTimeMillis();

                    double intervalTime = (currentTime - lastTime) / 1000.0;
                    if (intervalTime > 0) {
                        double currentRate = (((currentBytes - lastBytes) * 8.0) / (1000 * 1000.0)) / intervalTime;
                        instantUploadRate = round(currentRate, 2);
                    }

                    lastBytes = currentBytes;
                    lastTime = currentTime;

                    if ((currentTime - startTime) / 1000.0 >= timeout) {
                        executor.shutdownNow();
                        break;
                    }
                }
            });
            monitor.start();

            executor.shutdown();
            while (!executor.isTerminated()) {
                try {
                    Thread.sleep(100);
                    if ((System.currentTimeMillis() - startTime) / 1000.0 >= timeout + 2) {
                        executor.shutdownNow();
                        break;
                    }
                } catch (InterruptedException ex) {
                    executor.shutdownNow();
                }
            }

            long now = System.currentTimeMillis();
            double uploadElapsedTime = (now - startTime) / 1000.0;
            if (uploadElapsedTime > 0) {
                finalUploadRate = ((uploadedBytes.get() * 8.0) / (1000 * 1000.0)) / uploadElapsedTime;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        finished = true;
    }

    class HandlerUpload implements Runnable {
        URL url;
        byte[] buffer = new byte[512 * 1024]; // 512KB chunk

        public HandlerUpload(URL url) {
            this.url = url;
        }

        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
                    
                    // Trust all certs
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

                    conn.setDoOutput(true);
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Connection", "Keep-Alive");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    
                    conn.connect();
                    DataOutputStream dos = new DataOutputStream(conn.getOutputStream());
                    dos.write(buffer, 0, buffer.length);
                    dos.flush();
                    
                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        uploadedBytes.addAndGet(buffer.length);
                    }
                    
                    dos.close();
                    conn.disconnect();
                } catch (Exception ex) {
                    break;
                }
            }
        }
    }
}

