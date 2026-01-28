package com.nextguidance.wifiandroidinternetspeedtest5g;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

public class ArcSeekBar extends View {
    private boolean isCanDrag;
    private boolean isEnabledDrag;
    private boolean isEnabledSingle;
    private boolean isMeasureCircle;
    private boolean isShader;
    private boolean isShowLabel;
    private boolean isShowPercentText;
    private boolean isShowThumb;
    private boolean isShowTick;
    private float mAllowableOffsets;
    private float mBlockAngle;
    private float mCircleCenterX;
    private float mCircleCenterY;
    private GestureDetector mDetector;
    private int mDuration;
    private float mLabelPaddingBottom;
    private float mLabelPaddingLeft;
    private float mLabelPaddingRight;
    private float mLabelPaddingTop;
    private String mLabelText;
    private int mLabelTextColor;
    private float mLabelTextSize;
    private int mMax;
    private int mNormalColor;
    private OnChangeListener mOnChangeListener;
    private Paint mPaint;
    private int mProgress;
    private int mProgressColor;
    private int mProgressPercent;
    private float mRadius;
    private Shader mShader;
    private int[] mShaderColors;
    private int mStartAngle;
    private Paint.Cap mStrokeCap;
    private float mStrokeWidth;
    private int mSweepAngle;
    private TextPaint mTextPaint;
    private float mThumbCenterX;
    private float mThumbCenterY;
    private int mThumbColor;
    private float mThumbRadius;
    private float mThumbRadiusEnlarges;
    private float mThumbStrokeWidth;
    private float mTickOffsetAngle;
    private float mTickPadding;
    private float mTickSplitAngle;
    private float mTickStrokeWidth;
    private int mTotalTickCount;

    
    public interface OnChangeListener {
        void onProgressChanged(float progress, float max, boolean fromUser);

        void onSingleTapUp();

        void onStartTrackingTouch(boolean isCanDrag);

        void onStopTrackingTouch(boolean isCanDrag);
    }

    public ArcSeekBar(Context context) {
        this(context, null);
    }

    public ArcSeekBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ArcSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mStrokeCap = Paint.Cap.ROUND;
        this.mStartAngle = 135;
        this.mSweepAngle = 270;
        this.mNormalColor = -3618616;
        this.mProgressColor = -11539796;
        this.isShader = true;
        this.mShaderColors = new int[]{Color.parseColor("#55FF7D"), Color.parseColor("#2AAAF3"), Color.parseColor("#55FF7D")};
        this.mTickSplitAngle = 5.0f;
        this.mBlockAngle = 1.0f;
        this.mTickOffsetAngle = 0.0f;
        this.mMax = 100;
        this.mProgress = 0;
        this.mDuration = 500;
        this.mLabelTextColor = -13421773;
        this.isShowLabel = true;
        this.isShowPercentText = true;
        this.isShowTick = false;
        this.mThumbColor = -1518833;
        this.isShowThumb = true;
        this.isCanDrag = false;
        this.isEnabledDrag = true;
        this.isEnabledSingle = true;
        this.isMeasureCircle = false;
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attrs, R.styleable.ArcSeekBar);
        DisplayMetrics displayMetrics = getDisplayMetrics();
        this.mStrokeWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12.0f, displayMetrics);
        this.mLabelTextSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 30.0f, displayMetrics);
        this.mTickPadding = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2.0f, displayMetrics);
        this.mTickStrokeWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10.0f, displayMetrics);
        float applyDimension = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8.0f, displayMetrics);
        this.mThumbRadius = applyDimension;
        this.mThumbStrokeWidth = applyDimension;
        this.mAllowableOffsets = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10.0f, displayMetrics);
        this.mThumbRadiusEnlarges = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2.0f, displayMetrics);
        int indexCount = obtainStyledAttributes.getIndexCount();
        for (int i = 0; i < indexCount; i++) {
            int index = obtainStyledAttributes.getIndex(i);
            if (index == 21) {
                this.mStrokeWidth = obtainStyledAttributes.getDimension(index, this.mStrokeWidth);
            } else if (index == 20) {
                this.mStrokeCap = getStrokeCap(obtainStyledAttributes.getInt(index, 3));
            } else if (index == 13) {
                this.mNormalColor = obtainStyledAttributes.getColor(index, this.mNormalColor);
            } else if (index == 15) {
                this.mProgressColor = obtainStyledAttributes.getColor(index, this.mProgressColor);
                this.isShader = false;
            } else if (index == 19) {
                this.mStartAngle = obtainStyledAttributes.getInt(index, this.mStartAngle);
            } else if (index == 22) {
                this.mSweepAngle = obtainStyledAttributes.getInt(index, this.mSweepAngle);
            } else if (index == 12) {
                int i2 = obtainStyledAttributes.getInt(index, this.mMax);
                if (i2 > 0) {
                    this.mMax = i2;
                }
            } else if (index == 14) {
                this.mProgress = obtainStyledAttributes.getInt(index, this.mProgress);
            } else if (index == 2) {
                this.mDuration = obtainStyledAttributes.getInt(index, this.mDuration);
            } else if (index == 9) {
                this.mLabelText = obtainStyledAttributes.getString(index);
            } else if (index == 11) {
                this.mLabelTextSize = obtainStyledAttributes.getDimension(index, this.mLabelTextSize);
            } else if (index == 10) {
                this.mLabelTextColor = obtainStyledAttributes.getColor(index, this.mLabelTextColor);
            } else if (index == 8) {
                this.mLabelPaddingTop = obtainStyledAttributes.getDimension(index, 0.0f);
            } else if (index == 5) {
                this.mLabelPaddingBottom = obtainStyledAttributes.getDimension(index, 0.0f);
            } else if (index == 6) {
                this.mLabelPaddingLeft = obtainStyledAttributes.getDimension(index, 0.0f);
            } else if (index == 7) {
                this.mLabelPaddingRight = obtainStyledAttributes.getDimension(index, 0.0f);
            } else if (index == 16) {
                this.isShowLabel = obtainStyledAttributes.getBoolean(index, true);
            } else if (index == 18) {
                this.isShowTick = obtainStyledAttributes.getBoolean(index, true);
            } else if (index == 30) {
                this.mTickStrokeWidth = obtainStyledAttributes.getDimension(index, this.mTickStrokeWidth);
            } else if (index == 28) {
                this.mTickPadding = obtainStyledAttributes.getDimension(index, this.mTickPadding);
            } else if (index == 29) {
                this.mTickSplitAngle = obtainStyledAttributes.getInt(index, 5);
            } else if (index == 1) {
                this.mBlockAngle = obtainStyledAttributes.getInt(index, 1);
            } else if (index == 27) {
                this.mTickOffsetAngle = obtainStyledAttributes.getInt(index, 0);
            } else if (index == 26) {
                this.mThumbStrokeWidth = obtainStyledAttributes.getDimension(index, this.mThumbStrokeWidth);
            } else if (index == 23) {
                this.mThumbColor = obtainStyledAttributes.getColor(index, this.mThumbColor);
            } else if (index == 24) {
                this.mThumbRadius = obtainStyledAttributes.getDimension(index, this.mThumbRadius);
            } else if (index == 25) {
                this.mThumbRadiusEnlarges = obtainStyledAttributes.getDimension(index, this.mThumbRadiusEnlarges);
            } else if (index == 17) {
                this.isShowThumb = obtainStyledAttributes.getBoolean(index, this.isShowThumb);
            } else if (index == 0) {
                this.mAllowableOffsets = obtainStyledAttributes.getDimension(index, this.mAllowableOffsets);
            } else if (index == 3) {
                this.isEnabledDrag = obtainStyledAttributes.getBoolean(index, true);
            } else if (index == 4) {
                this.isEnabledSingle = obtainStyledAttributes.getBoolean(index, true);
            }
        }
        this.isShowPercentText = TextUtils.isEmpty(this.mLabelText);
        obtainStyledAttributes.recycle();
        this.mProgressPercent = (int) ((this.mProgress * 100.0f) / this.mMax);
        this.mPaint = new Paint();
        this.mTextPaint = new TextPaint();
        this.mTotalTickCount = (int) (this.mSweepAngle / (this.mTickSplitAngle + this.mBlockAngle));
        this.mDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() { // from class: com.gsbussiness.wifimeter.ArcSeekBar.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent event) {
                if (ArcSeekBar.this.isInArc(event.getX(), event.getY())) {
                    ArcSeekBar.this.updateDragThumb(event.getX(), event.getY(), true);
                    if (ArcSeekBar.this.mOnChangeListener != null) {
                        ArcSeekBar.this.mOnChangeListener.onSingleTapUp();
                    }
                    return true;
                }
                return super.onSingleTapUp(event);
            }
        });
    }

    private Paint.Cap getStrokeCap(int value) {
        if (value != 1) {
            if (value == 2) {
                return Paint.Cap.SQUARE;
            }
            return Paint.Cap.ROUND;
        }
        return Paint.Cap.BUTT;
    }

    private DisplayMetrics getDisplayMetrics() {
        return getResources().getDisplayMetrics();
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int applyDimension = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 200.0f, getDisplayMetrics());
        int measureHandler = measureHandler(widthMeasureSpec, applyDimension);
        int measureHandler2 = measureHandler(heightMeasureSpec, applyDimension);
        this.mCircleCenterX = ((getPaddingLeft() + measureHandler) - getPaddingRight()) / 2.0f;
        this.mCircleCenterY = ((getPaddingTop() + measureHandler2) - getPaddingBottom()) / 2.0f;
        this.mRadius = (((measureHandler - Math.max(getPaddingLeft() + getPaddingRight(), getPaddingTop() + getPaddingBottom())) - Math.max(this.mStrokeWidth, this.mThumbStrokeWidth)) / 2.0f) - this.mThumbRadius;
        float f = this.mCircleCenterX;
        this.mShader = new SweepGradient(f, f, this.mShaderColors, (float[]) null);
        this.isMeasureCircle = true;
        setMeasuredDimension(measureHandler, measureHandler2);
    }

    private int measureHandler(int measureSpec, int defaultSize) {
        int mode = MeasureSpec.getMode(measureSpec);
        int size = MeasureSpec.getSize(measureSpec);
        return mode == 1073741824 ? size : mode == Integer.MIN_VALUE ? Math.min(defaultSize, size) : defaultSize;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawArc(canvas);
        drawThumb(canvas);
        drawText(canvas);
    }

    private void drawArc(Canvas canvas) {
        Shader shader;
        Shader shader2;
        this.mPaint.reset();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStyle(Paint.Style.STROKE);
        if (this.isShowTick) {
            this.mPaint.setStrokeWidth(this.mTickStrokeWidth);
            float f = (this.mRadius - this.mTickPadding) - this.mStrokeWidth;
            float f2 = f * 2.0f;
            float f3 = this.mCircleCenterX - f;
            float f4 = this.mCircleCenterY - f;
            RectF rectF = new RectF(f3, f4, f3 + f2, f2 + f4);
            int i = (int) ((this.mProgressPercent / 100.0f) * this.mTotalTickCount);
            for (int i2 = 0; i2 < this.mTotalTickCount; i2++) {
                if (i2 < i) {
                    if (this.isShader && (shader2 = this.mShader) != null) {
                        this.mPaint.setShader(shader2);
                    } else {
                        this.mPaint.setColor(this.mProgressColor);
                    }
                    float f5 = this.mBlockAngle;
                    canvas.drawArc(rectF, (i2 * (this.mTickSplitAngle + f5)) + this.mStartAngle + this.mTickOffsetAngle, f5, false, this.mPaint);
                } else if (this.mNormalColor != 0) {
                    this.mPaint.setShader(null);
                    this.mPaint.setColor(this.mNormalColor);
                    float f6 = this.mBlockAngle;
                    canvas.drawArc(rectF, (i2 * (this.mTickSplitAngle + f6)) + this.mStartAngle + this.mTickOffsetAngle, f6, false, this.mPaint);
                }
            }
        }
        this.mPaint.setStrokeWidth(this.mStrokeWidth);
        this.mPaint.setShader(null);
        this.mPaint.setStrokeCap(this.mStrokeCap);
        float f7 = this.mRadius;
        float f8 = 2.0f * f7;
        float f9 = this.mCircleCenterX - f7;
        float f10 = this.mCircleCenterY - f7;
        RectF rectF2 = new RectF(f9, f10, f9 + f8, f8 + f10);
        int i3 = this.mNormalColor;
        if (i3 != 0) {
            this.mPaint.setColor(i3);
            canvas.drawArc(rectF2, this.mStartAngle, this.mSweepAngle, false, this.mPaint);
        }
        if (this.isShader && (shader = this.mShader) != null) {
            this.mPaint.setShader(shader);
        } else {
            this.mPaint.setColor(this.mProgressColor);
        }
        float ratio = getRatio();
        if (ratio != 0.0f) {
            canvas.drawArc(rectF2, this.mStartAngle, this.mSweepAngle * ratio, false, this.mPaint);
        }
    }

    private void drawThumb(Canvas canvas) {
        if (this.isShowThumb) {
            this.mPaint.reset();
            this.mPaint.setAntiAlias(true);
            this.mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            this.mPaint.setStrokeWidth(this.mThumbStrokeWidth);
            this.mPaint.setColor(this.mThumbColor);
            float ratio = this.mStartAngle + (this.mSweepAngle * getRatio());
            double d = this.mCircleCenterX;
            double d2 = this.mRadius;
            double d3 = ratio;
            double cos = Math.cos(Math.toRadians(d3));
            Double.isNaN(d2);
            Double.isNaN(d);
            this.mThumbCenterX = (float) (d + (d2 * cos));
            double d4 = this.mCircleCenterY;
            double d5 = this.mRadius;
            double sin = Math.sin(Math.toRadians(d3));
            Double.isNaN(d5);
            Double.isNaN(d4);
            float f = (float) (d4 + (d5 * sin));
            this.mThumbCenterY = f;
            if (this.isCanDrag) {
                canvas.drawCircle(this.mThumbCenterX, f, this.mThumbRadius + this.mThumbRadiusEnlarges, this.mPaint);
            } else {
                canvas.drawCircle(this.mThumbCenterX, f, this.mThumbRadius, this.mPaint);
            }
        }
    }

    private void drawText(Canvas canvas) {
        if (this.isShowLabel) {
            this.mTextPaint.reset();
            this.mTextPaint.setAntiAlias(true);
            this.mTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
            this.mTextPaint.setTextSize(this.mLabelTextSize);
            this.mTextPaint.setColor(this.mLabelTextColor);
            this.mTextPaint.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fontMetrics = this.mTextPaint.getFontMetrics();
            float f = fontMetrics.bottom - fontMetrics.top;
            float width = ((getWidth() / 2) + this.mLabelPaddingLeft) - this.mLabelPaddingRight;
            float height = (((getHeight() - ((getHeight() - f) / 2.0f)) - fontMetrics.bottom) + this.mLabelPaddingTop) - this.mLabelPaddingBottom;
            if (this.isShowPercentText) {
                canvas.drawText(this.mProgressPercent + "%", width, height, this.mTextPaint);
            } else if (TextUtils.isEmpty(this.mLabelText)) {
            } else {
                canvas.drawText(this.mLabelText, width, height, this.mTextPaint);
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0012, code lost:
        if (r0 != 3) goto L18;
     */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean onTouchEvent(MotionEvent event) {
        if (this.isEnabledDrag) {
            int action = event.getAction();
            if (action == 0) {
                checkCanDrag(event.getX(), event.getY());
            } else {
                if (action != 1) {
                    if (action == 2) {
                        if (this.isCanDrag) {
                            updateDragThumb(event.getX(), event.getY(), false);
                        }
                    }
                }
                getParent().requestDisallowInterceptTouchEvent(false);
                OnChangeListener onChangeListener = this.mOnChangeListener;
                if (onChangeListener != null) {
                    onChangeListener.onStopTrackingTouch(this.isCanDrag);
                }
                this.isCanDrag = false;
                invalidate();
            }
        }
        if (this.isEnabledSingle) {
            this.mDetector.onTouchEvent(event);
        }
        return this.isEnabledSingle || this.isEnabledDrag || super.onTouchEvent(event);
    }

    
    public boolean isInArc(float x, float y) {
        if (Math.abs(getDistance(this.mCircleCenterX, this.mCircleCenterY, x, y) - this.mRadius) <= (this.mStrokeWidth / 2.0f) + this.mAllowableOffsets) {
            if (this.mSweepAngle < 360) {
                float touchDegrees = getTouchDegrees(x, y);
                int i = this.mStartAngle;
                float f = (touchDegrees + i) % 360.0f;
                int i2 = this.mSweepAngle;
                return i + i2 <= 360 ? f >= ((float) i) && f <= ((float) (i + i2)) : f >= ((float) i) || f <= ((float) ((i + i2) % 360));
            }
            return true;
        }
        return false;
    }

    private float getDistance(float x1, float y1, float x2, float y2) {
        return (float) Math.sqrt(Math.pow(x1 - x2, 2.0d) + Math.pow(y1 - y2, 2.0d));
    }

    
    public void updateDragThumb(float x, float y, boolean isSingle) {
        int progressForAngle = getProgressForAngle(getTouchDegrees(x, y));
        if (!isSingle) {
            int i = this.mMax;
            int i2 = (int) ((progressForAngle * 100.0f) / i);
            int i3 = this.mProgressPercent;
            if (i3 < 10 && i2 > 90) {
                progressForAngle = 0;
            } else if (i3 > 90 && i2 < 10) {
                progressForAngle = i;
            }
            if (Math.abs(((int) ((progressForAngle * 100.0f) / i)) - i3) > 30) {
                return;
            }
        }
        setProgress(progressForAngle, true);
    }

    private int getProgressForAngle(float angle) {
        return Math.round(((this.mMax * 1.0f) / this.mSweepAngle) * angle);
    }

    private float getTouchDegrees(float x, float y) {
        float atan2 = ((float) ((Math.atan2(y - this.mCircleCenterY, x - this.mCircleCenterX) * 180.0d) / 3.141592653589793d)) - this.mStartAngle;
        while (atan2 < 0.0f) {
            atan2 += 360.0f;
        }
        return atan2;
    }

    private void checkCanDrag(float x, float y) {
        boolean z = getDistance(this.mThumbCenterX, this.mThumbCenterY, x, y) <= this.mThumbRadius + this.mAllowableOffsets;
        this.isCanDrag = z;
        OnChangeListener onChangeListener = this.mOnChangeListener;
        if (onChangeListener != null) {
            onChangeListener.onStartTrackingTouch(z);
        }
        invalidate();
    }

    public void showAppendAnimation(int progress) {
        showAnimation(this.mProgress, progress, this.mDuration);
    }

    public void showAnimation(int progress) {
        showAnimation(progress, this.mDuration);
    }

    public void showAnimation(int progress, int duration) {
        showAnimation(0, progress, duration);
    }

    public void showAnimation(int from, int to, int duration) {
        showAnimation(from, to, duration, null);
    }

    public void showAnimation(int from, int to, int duration, Animator.AnimatorListener listener) {
        this.mDuration = duration;
        this.mProgress = from;
        ValueAnimator ofInt = ValueAnimator.ofInt(from, to);
        ofInt.setDuration(duration);
        ofInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.gsbussiness.wifimeter.ArcSeekBar.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                ArcSeekBar.this.setProgress(((Integer) animation.getAnimatedValue()).intValue());
            }
        });
        if (listener != null) {
            ofInt.removeAllUpdateListeners();
            ofInt.addListener(listener);
        }
        ofInt.start();
    }

    private float getRatio() {
        return (this.mProgress * 1.0f) / this.mMax;
    }

    public void setMax(int max) {
        if (max > 0) {
            this.mMax = max;
            invalidate();
        }
    }

    public void setProgress(int progress) {
        setProgress(progress, false);
    }

    private void setProgress(int progress, boolean fromUser) {
        if (progress < 0) {
            progress = 0;
        } else {
            int i = this.mMax;
            if (progress > i) {
                progress = i;
            }
        }
        this.mProgress = progress;
        this.mProgressPercent = (int) ((progress * 100.0f) / this.mMax);
        invalidate();
        OnChangeListener onChangeListener = this.mOnChangeListener;
        if (onChangeListener != null) {
            onChangeListener.onProgressChanged(this.mProgress, this.mMax, fromUser);
        }
    }

    public void setNormalColor(int color) {
        this.mNormalColor = color;
        invalidate();
    }

    public void setShader(Shader shader) {
        this.isShader = true;
        this.mShader = shader;
        invalidate();
    }

    public void setProgressColor(int... colors) {
        if (this.isMeasureCircle) {
            float f = this.mCircleCenterX;
            setShader(new SweepGradient(f, f, colors, (float[]) null));
            return;
        }
        this.mShaderColors = colors;
        this.isShader = true;
    }

    public void setProgressColor(int color) {
        this.isShader = false;
        this.mProgressColor = color;
        invalidate();
    }

    public void setProgressColorResource(int resId) {
        setProgressColor(getResources().getColor(resId));
    }

    public void setShowTick(boolean isShowTick) {
        this.isShowTick = isShowTick;
        invalidate();
    }

    public int getStartAngle() {
        return this.mStartAngle;
    }

    public int getSweepAngle() {
        return this.mSweepAngle;
    }

    public float getCircleCenterX() {
        return this.mCircleCenterX;
    }

    public float getCircleCenterY() {
        return this.mCircleCenterY;
    }

    public float getRadius() {
        return this.mRadius;
    }

    public int getMax() {
        return this.mMax;
    }

    public int getProgress() {
        return this.mProgress;
    }

    public String getLabelText() {
        return this.mLabelText;
    }

    public float getThumbRadius() {
        return this.mThumbRadius;
    }

    public float getThumbCenterX() {
        return this.mThumbCenterX;
    }

    public float getThumbCenterY() {
        return this.mThumbCenterY;
    }

    public float getAllowableOffsets() {
        return this.mAllowableOffsets;
    }

    public boolean isEnabledDrag() {
        return this.isEnabledDrag;
    }

    public boolean isEnabledSingle() {
        return this.isEnabledSingle;
    }

    public boolean isShowPercentText() {
        return this.isShowPercentText;
    }

    public boolean isShowTick() {
        return this.isShowTick;
    }

    public boolean isShowThumb() {
        return this.isShowThumb;
    }

    public float getThumbRadiusEnlarges() {
        return this.mThumbRadiusEnlarges;
    }

    public void setThumbRadiusEnlarges(float thumbRadiusEnlarges) {
        this.mThumbRadiusEnlarges = thumbRadiusEnlarges;
    }

    public void setShowPercentText(boolean showPercentText) {
        this.isShowPercentText = showPercentText;
        invalidate();
    }

    public void setShowThumb(boolean showThumb) {
        this.isShowThumb = showThumb;
        invalidate();
    }

    public void setAllowableOffsets(float allowableOffsets) {
        this.mAllowableOffsets = allowableOffsets;
    }

    public void setEnabledDrag(boolean enabledDrag) {
        this.isEnabledDrag = enabledDrag;
    }

    public void setEnabledSingle(boolean enabledSingle) {
        this.isEnabledSingle = enabledSingle;
    }

    public void setLabelPadding(float left, float top, float right, float bottom) {
        this.mLabelPaddingLeft = left;
        this.mLabelPaddingTop = top;
        this.mLabelPaddingRight = right;
        this.mLabelPaddingBottom = bottom;
        invalidate();
    }

    public void setLabelText(String labelText) {
        this.mLabelText = labelText;
        this.isShowPercentText = TextUtils.isEmpty(labelText);
        invalidate();
    }

    public int getProgressPercent() {
        return this.mProgressPercent;
    }

    public String getText() {
        if (this.isShowPercentText) {
            return this.mProgressPercent + "%";
        }
        return this.mLabelText;
    }

    public int getLabelTextColor() {
        return this.mLabelTextColor;
    }

    public void setLabelTextColor(int color) {
        this.mLabelTextColor = color;
        invalidate();
    }

    public void setLabelTextColorResource(int resId) {
        setLabelTextColor(getResources().getColor(resId));
    }

    public void setLabelTextSize(float textSize) {
        setLabelTextSize(2, textSize);
    }

    public void setLabelTextSize(int unit, float textSize) {
        float applyDimension = TypedValue.applyDimension(unit, textSize, getDisplayMetrics());
        if (this.mLabelTextSize != applyDimension) {
            this.mLabelTextSize = applyDimension;
            invalidate();
        }
    }

    public void setOnChangeListener(OnChangeListener onChangeListener) {
        this.mOnChangeListener = onChangeListener;
    }

    
    public abstract class OnSimpleChangeListener implements OnChangeListener {
        @Override // com.gsbussiness.wifimeter.ArcSeekBar.OnChangeListener
        public void onSingleTapUp() {
        }

        @Override // com.gsbussiness.wifimeter.ArcSeekBar.OnChangeListener
        public void onStartTrackingTouch(boolean isCanDrag) {
        }

        @Override // com.gsbussiness.wifimeter.ArcSeekBar.OnChangeListener
        public void onStopTrackingTouch(boolean isCanDrag) {
        }

        public OnSimpleChangeListener() {
        }
    }
}
