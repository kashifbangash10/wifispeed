package com.nextguidance.wifiandroidinternetspeedtest5g.notificationsettings.classes;

import android.content.Context;
import com.nextguidance.wifiandroidinternetspeedtest5g.R;
import java.util.Locale;


public class InternetSpeed {
    private Context mContext;
    private long mTotalSpeed = 0;
    private long mDownSpeed = 0;
    private long mUpSpeed = 0;
    public HumanSpeed total = new HumanSpeed();
    public HumanSpeed down = new HumanSpeed();
    public HumanSpeed up = new HumanSpeed();
    private boolean mIsSpeedUnitBits = false;

    public InternetSpeed(Context context) {
        this.mContext = context;
        updateHumanSpeeds();
    }

    public void updateHumanSpeeds() {
        this.total.setSpeed(this.mTotalSpeed);
        this.down.setSpeed(this.mDownSpeed);
        this.up.setSpeed(this.mUpSpeed);
    }

    public void calcSpeed(long timeTaken, long downBytes, long upBytes) {
        long j;
        long j2;
        long j3 = downBytes + upBytes;
        long j4 = 0;
        if (timeTaken > 0) {
            long j5 = (j3 * 1000) / timeTaken;
            j2 = (downBytes * 1000) / timeTaken;
            j = (upBytes * 1000) / timeTaken;
            j4 = j5;
        } else {
            j = 0;
            j2 = 0;
        }
        this.mTotalSpeed = j4;
        this.mDownSpeed = j2;
        this.mUpSpeed = j;
        updateHumanSpeeds();
    }

    public HumanSpeed getHumanSpeed(String name) {
        name.hashCode();
        if (name.equals("up")) {
            return this.up;
        }
        if (name.equals("down")) {
            return this.down;
        }
        return this.total;
    }

    public void setIsSpeedUnitBits(boolean isSpeedUnitBits) {
        this.mIsSpeedUnitBits = isSpeedUnitBits;
    }

    
    public class HumanSpeed {
        public String speedUnit;
        public String speedValue;

        public HumanSpeed() {
        }

        
        public void setSpeed(long speed) {
            if (InternetSpeed.this.mContext == null) {
                return;
            }
            if (InternetSpeed.this.mIsSpeedUnitBits) {
                speed *= 8;
            }
            if (speed < 1000000) {
                this.speedUnit = InternetSpeed.this.mContext.getString(InternetSpeed.this.mIsSpeedUnitBits ? R.string.kbps : R.string.kBps);
                this.speedValue = String.valueOf(speed / 1000);
            } else if (speed < 1000000) {
                this.speedValue = InternetSpeed.this.mContext.getString(R.string.dash);
                this.speedUnit = InternetSpeed.this.mContext.getString(R.string.dash);
            } else {
                this.speedUnit = InternetSpeed.this.mContext.getString(InternetSpeed.this.mIsSpeedUnitBits ? R.string.Mbps : R.string.MBps);
                if (speed < 10000000) {
                    Locale locale = Locale.ENGLISH;
                    double d = speed;
                    Double.isNaN(d);
                    this.speedValue = String.format(locale, "%.1f", Double.valueOf(d / 1000000.0d));
                } else if (speed >= 100000000) {
                    this.speedValue = InternetSpeed.this.mContext.getString(R.string.plus99);
                } else {
                    this.speedValue = String.valueOf(speed / 1000000);
                }
            }
        }
    }
}
