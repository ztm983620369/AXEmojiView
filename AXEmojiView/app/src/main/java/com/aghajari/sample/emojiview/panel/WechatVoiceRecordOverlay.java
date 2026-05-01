package com.aghajari.sample.emojiview.panel;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import com.aghajari.emojiview.utils.Utils;
import com.aghajari.sample.emojiview.R;

public class WechatVoiceRecordOverlay extends View {

    public enum Target {
        SEND,
        CANCEL,
        TEXT
    }

    private static final int GREEN = Color.rgb(166, 235, 116);
    private static final int RED = Color.rgb(236, 86, 83);
    private static final int DARK_AREA = Color.rgb(83, 83, 83);
    private static final int ACTIVE_AREA = Color.rgb(224, 224, 224);
    private static final int CENTER_AREA = Color.rgb(244, 244, 244);
    private static final int CENTER_ACTIVE = Color.rgb(210, 210, 210);

    private final Activity activity;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final String cancelText;
    private final String textText;
    private final String sendText;
    private final String recordingText;
    private final String releaseCancelText;
    private final String releaseTextText;

    private Target target = Target.SEND;
    private float progress = 0f;
    private float wavePhase = 0f;
    private float bubbleX = 0f;
    private float bubbleY = 0f;
    private float bubbleScale = 1f;
    private float bubbleRed = 0f;
    private float targetBubbleX = 0f;
    private float targetBubbleY = 0f;
    private float targetBubbleScale = 1f;
    private float targetBubbleRed = 0f;
    private float lastRawX = 0f;
    private float lastRawY = 0f;
    private boolean finishing = false;
    private ValueAnimator progressAnimator;
    private ValueAnimator releaseAnimator;

    private final Runnable frameTicker = new Runnable() {
        @Override
        public void run() {
            wavePhase += 0.22f;
            stepPhysics();
            invalidate();
            if (getParent() != null && !finishing) {
                postDelayed(this, 16L);
            }
        }
    };

    public WechatVoiceRecordOverlay(Context context) {
        super(context);
        activity = Utils.asActivity(context);
        cancelText = context.getString(R.string.chat_voice_cancel);
        textText = context.getString(R.string.chat_voice_to_text);
        sendText = context.getString(R.string.chat_voice_release_send);
        recordingText = context.getString(R.string.chat_voice_recording);
        releaseCancelText = context.getString(R.string.chat_voice_release_cancel);
        releaseTextText = context.getString(R.string.chat_voice_release_text);
        setClickable(false);
        setWillNotDraw(false);
        setAlpha(0f);
    }

    public void show(float rawX, float rawY) {
        finishing = false;
        if (getParent() == null) {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            lp.gravity = Gravity.BOTTOM;
            decor.addView(this, lp);
        }
        bringToFront();
        lastRawX = rawX;
        lastRawY = rawY;
        target = Target.SEND;
        resetBubbleTargets();
        bubbleX = targetBubbleX;
        bubbleY = targetBubbleY;
        bubbleScale = targetBubbleScale;
        bubbleRed = targetBubbleRed;
        progress = Math.max(progress, 0.01f);
        setAlpha(progress);
        animateProgress(1f);
        removeCallbacks(frameTicker);
        post(frameTicker);
    }

    public void update(Target target, float rawX, float rawY) {
        this.target = target;
        lastRawX = rawX;
        lastRawY = rawY;
        updateBubbleTargets(rawX, rawY);
        invalidate();
    }

    public void finish(Target endTarget) {
        finishing = true;
        removeCallbacks(frameTicker);
        animateRelease(endTarget);
    }

    public boolean isShowing() {
        return getParent() != null && progress > 0f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (progress <= 0f) {
            return;
        }
        int width = getWidth();
        int height = getHeight();
        drawScrim(canvas, width, height);
        drawBubble(canvas, width, height);
        drawBottomControls(canvas, width, height);
    }

    private void drawScrim(Canvas canvas, int width, int height) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        paint.setAlpha((int) (178 * progress));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setAlpha(255);
    }

    private void drawBubble(Canvas canvas, int width, int height) {
        float baseWidth = Utils.dpToPx(getContext(), 184);
        float baseHeight = Utils.dpToPx(getContext(), 80);
        float tailHeight = Utils.dpToPx(getContext(), 20);
        float w = baseWidth * bubbleScale;
        float h = baseHeight * bubbleScale;
        float radius = Utils.dpToPx(getContext(), 15) * bubbleScale;
        float cx = width / 2f + bubbleX;
        float cy = height - Utils.dpToPx(getContext(), 318) + bubbleY;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(blend(GREEN, RED, bubbleRed));
        rect.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f);
        canvas.drawRoundRect(rect, radius, radius, paint);

        path.reset();
        float tailW = Utils.dpToPx(getContext(), 28) * bubbleScale;
        float tailTop = rect.bottom - Utils.dpToPx(getContext(), 3) * bubbleScale;
        path.moveTo(cx - tailW / 2f, tailTop);
        path.lineTo(cx, tailTop + tailHeight * bubbleScale);
        path.lineTo(cx + tailW / 2f, tailTop);
        path.close();
        canvas.drawPath(path, paint);

        drawWave(canvas, cx, cy, bubbleScale, bubbleRed);
    }

    private void drawWave(Canvas canvas, float cx, float cy, float scale, float redAmount) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(blend(Color.rgb(64, 102, 57), Color.rgb(92, 38, 38), redAmount));
        float barWidth = Utils.dpToPx(getContext(), 2) * scale;
        float gap = Utils.dpToPx(getContext(), 2.4f) * scale;
        int count = redAmount > 0.7f ? 13 : 23;
        float total = count * barWidth + (count - 1) * gap;
        float start = cx - total / 2f;
        for (int i = 0; i < count; i++) {
            float center = (count - 1) / 2f;
            float normalized = 1f - Math.abs(i - center) / center;
            float wave = (float) Math.sin(wavePhase + i * 0.73f);
            float h = (Utils.dpToPx(getContext(), 5) + normalized * Utils.dpToPx(getContext(), 16)
                    * (0.50f + 0.50f * Math.abs(wave))) * scale;
            if (redAmount > 0.7f) {
                h *= 0.42f;
            }
            float x = start + i * (barWidth + gap);
            rect.set(x, cy - h / 2f, x + barWidth, cy + h / 2f);
            canvas.drawRoundRect(rect, barWidth, barWidth, paint);
        }
    }

    private void drawBottomControls(Canvas canvas, int width, int height) {
        float top = height - Utils.dpToPx(getContext(), 230) + (1f - progress) * Utils.dpToPx(getContext(), 20);
        float centerTop = top + Utils.dpToPx(getContext(), 132);
        float centerX = width / 2f;
        float bottom = height + Utils.dpToPx(getContext(), 44);

        drawSideArea(canvas, width, height, top, centerTop, true, target == Target.CANCEL);
        drawSideArea(canvas, width, height, top, centerTop, false, target == Target.TEXT);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(target == Target.SEND ? CENTER_ACTIVE : CENTER_AREA);
        path.reset();
        path.moveTo(0, bottom);
        path.lineTo(0, centerTop + Utils.dpToPx(getContext(), 40));
        path.cubicTo(width * 0.24f, centerTop - Utils.dpToPx(getContext(), 4),
                width * 0.76f, centerTop - Utils.dpToPx(getContext(), 4),
                width, centerTop + Utils.dpToPx(getContext(), 40));
        path.lineTo(width, bottom);
        path.close();
        canvas.drawPath(path, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Utils.dpToPx(getContext(), 2));
        paint.setColor(Color.argb(135, 190, 190, 190));
        path.reset();
        path.moveTo(0, centerTop + Utils.dpToPx(getContext(), 40));
        path.cubicTo(width * 0.24f, centerTop - Utils.dpToPx(getContext(), 4),
                width * 0.76f, centerTop - Utils.dpToPx(getContext(), 4),
                width, centerTop + Utils.dpToPx(getContext(), 40));
        canvas.drawPath(path, paint);

        drawBottomText(canvas, width, height, top, centerTop);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSideArea(Canvas canvas, int width, int height, float top, float centerTop,
                              boolean left, boolean active) {
        float centerX = width / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(active ? ACTIVE_AREA : DARK_AREA);
        path.reset();
        if (left) {
            path.moveTo(0, height);
            path.lineTo(0, top + Utils.dpToPx(getContext(), 82));
            path.cubicTo(width * 0.13f, top + Utils.dpToPx(getContext(), 28),
                    width * 0.34f, top + Utils.dpToPx(getContext(), 42),
                    centerX - Utils.dpToPx(getContext(), 27), centerTop);
            path.lineTo(centerX, height);
        } else {
            path.moveTo(width, height);
            path.lineTo(width, top + Utils.dpToPx(getContext(), 82));
            path.cubicTo(width * 0.87f, top + Utils.dpToPx(getContext(), 28),
                    width * 0.66f, top + Utils.dpToPx(getContext(), 42),
                    centerX + Utils.dpToPx(getContext(), 27), centerTop);
            path.lineTo(centerX, height);
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawBottomText(Canvas canvas, int width, int height, float top, float centerTop) {
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(false);
        paint.setTextSize(Utils.dpToPx(getContext(), 20));

        paint.setColor(target == Target.CANCEL ? Color.rgb(25, 25, 25) : Color.WHITE);
        canvas.save();
        canvas.rotate(-13, width * 0.27f, top + Utils.dpToPx(getContext(), 132));
        canvas.drawText(cancelText, width * 0.27f, top + Utils.dpToPx(getContext(), 138), paint);
        canvas.restore();

        paint.setColor(target == Target.TEXT ? Color.rgb(25, 25, 25) : Color.WHITE);
        canvas.save();
        canvas.rotate(13, width * 0.73f, top + Utils.dpToPx(getContext(), 132));
        canvas.drawText(textText, width * 0.73f, top + Utils.dpToPx(getContext(), 138), paint);
        canvas.restore();

        paint.setFakeBoldText(true);
        paint.setTextSize(Utils.dpToPx(getContext(), 22));
        if (target == Target.CANCEL) {
            paint.setColor(Color.WHITE);
            canvas.drawText(releaseCancelText, width * 0.24f, top + Utils.dpToPx(getContext(), 56), paint);
            paint.setColor(Color.rgb(35, 35, 35));
            canvas.drawText(recordingText, width / 2f, centerTop + Utils.dpToPx(getContext(), 96), paint);
        } else if (target == Target.TEXT) {
            paint.setColor(Color.WHITE);
            canvas.drawText(releaseTextText, width * 0.76f, top + Utils.dpToPx(getContext(), 56), paint);
            paint.setColor(Color.rgb(35, 35, 35));
            canvas.drawText(recordingText, width / 2f, centerTop + Utils.dpToPx(getContext(), 96), paint);
        } else {
            paint.setColor(Color.rgb(35, 35, 35));
            canvas.drawText(sendText, width / 2f, centerTop + Utils.dpToPx(getContext(), 96), paint);
        }
        paint.setFakeBoldText(false);
    }

    private void updateBubbleTargets(float rawX, float rawY) {
        int width = Math.max(1, getWidth());
        int height = Math.max(1, getHeight());
        float centerX = width / 2f;
        if (target == Target.CANCEL) {
            targetBubbleX = clamp(rawX - centerX, -width * 0.34f, -width * 0.16f);
            targetBubbleY = clamp(rawY - (height - Utils.dpToPx(getContext(), 318)),
                    -Utils.dpToPx(getContext(), 145), -Utils.dpToPx(getContext(), 74));
            targetBubbleScale = 0.42f;
            targetBubbleRed = 1f;
        } else if (target == Target.TEXT) {
            targetBubbleX = clamp(rawX - centerX, width * 0.12f, width * 0.30f);
            targetBubbleY = clamp(rawY - (height - Utils.dpToPx(getContext(), 318)),
                    -Utils.dpToPx(getContext(), 112), -Utils.dpToPx(getContext(), 48));
            targetBubbleScale = 0.56f;
            targetBubbleRed = 0.15f;
        } else {
            resetBubbleTargets();
        }
    }

    private void resetBubbleTargets() {
        targetBubbleX = 0f;
        targetBubbleY = 0f;
        targetBubbleScale = 1f;
        targetBubbleRed = 0f;
    }

    private void stepPhysics() {
        updateBubbleTargets(lastRawX, lastRawY);
        bubbleX += (targetBubbleX - bubbleX) * 0.26f;
        bubbleY += (targetBubbleY - bubbleY) * 0.26f;
        bubbleScale += (targetBubbleScale - bubbleScale) * 0.24f;
        bubbleRed += (targetBubbleRed - bubbleRed) * 0.22f;
    }

    private void animateProgress(float targetProgress) {
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
        progressAnimator = ValueAnimator.ofFloat(progress, targetProgress);
        progressAnimator.setDuration(targetProgress > progress ? 110L : 120L);
        setWechatInterpolator(progressAnimator);
        progressAnimator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            setAlpha(progress);
            invalidate();
            if (progress == 0f && getParent() instanceof ViewGroup) {
                ((ViewGroup) getParent()).removeView(this);
            }
        });
        progressAnimator.start();
    }

    private void animateRelease(Target endTarget) {
        if (releaseAnimator != null) {
            releaseAnimator.cancel();
        }
        float startX = bubbleX;
        float startY = bubbleY;
        float startScale = bubbleScale;
        float startRed = bubbleRed;
        float endX = endTarget == Target.CANCEL ? startX - Utils.dpToPx(getContext(), 26) : startX;
        float endY = endTarget == Target.CANCEL ? startY - Utils.dpToPx(getContext(), 34) : startY + Utils.dpToPx(getContext(), 8);
        float endScale = endTarget == Target.CANCEL ? 0.12f : 0.82f;
        float endRed = endTarget == Target.CANCEL ? 1f : startRed;
        releaseAnimator = ValueAnimator.ofFloat(0f, 1f);
        releaseAnimator.setDuration(endTarget == Target.CANCEL ? 180L : 130L);
        setWechatInterpolator(releaseAnimator);
        releaseAnimator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();
            bubbleX = lerp(startX, endX, t);
            bubbleY = lerp(startY, endY, t);
            bubbleScale = lerp(startScale, endScale, t);
            bubbleRed = lerp(startRed, endRed, t);
            progress = 1f - t;
            setAlpha(progress);
            invalidate();
            if (t >= 1f && getParent() instanceof ViewGroup) {
                ((ViewGroup) getParent()).removeView(this);
            }
        });
        releaseAnimator.start();
    }

    private void setWechatInterpolator(ValueAnimator animator) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        } else {
            animator.setInterpolator(new DecelerateInterpolator());
        }
    }

    private int blend(int from, int to, float amount) {
        float t = clamp(amount, 0f, 1f);
        int r = (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * t);
        int g = (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * t);
        int b = (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t);
        return Color.rgb(r, g, b);
    }

    private float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
