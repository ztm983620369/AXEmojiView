package com.aghajari.sample.emojiview.panel;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.aghajari.emojiview.utils.Utils;
import com.aghajari.emojiview.view.AXEmojiEditText;
import com.aghajari.emojiview.view.AXEmojiPopupLayout;
import com.aghajari.sample.emojiview.R;

public class ChatVoiceInputController {

    public interface ModeCallback {
        void onVoiceModeChanged(boolean voiceMode);
    }

    private final Context context;
    private final AXEmojiPopupLayout emojiLayout;
    private final AXEmojiEditText editText;
    private final View inputBox;
    private final TextView voiceHoldView;
    private final AppCompatImageView voiceButton;
    private final AppCompatImageView inputMicView;
    private final WechatVoiceRecordOverlay overlay;
    private final ModeCallback callback;
    private final int iconColor;
    private boolean voiceMode = false;
    private boolean recording = false;
    private WechatVoiceRecordOverlay.Target target = WechatVoiceRecordOverlay.Target.SEND;

    public ChatVoiceInputController(Context context,
                                    AXEmojiPopupLayout emojiLayout,
                                    AXEmojiEditText editText,
                                    View inputBox,
                                    TextView voiceHoldView,
                                    AppCompatImageView voiceButton,
                                    AppCompatImageView inputMicView,
                                    int iconColor,
                                    ModeCallback callback) {
        this.context = context;
        this.emojiLayout = emojiLayout;
        this.editText = editText;
        this.inputBox = inputBox;
        this.voiceHoldView = voiceHoldView;
        this.voiceButton = voiceButton;
        this.inputMicView = inputMicView;
        this.iconColor = iconColor;
        this.callback = callback;
        this.overlay = new WechatVoiceRecordOverlay(context);
        installHoldGesture();
        updateModeViews();
    }

    public void toggleVoiceMode() {
        setVoiceMode(!voiceMode);
    }

    public void exitVoiceMode() {
        if (voiceMode) {
            setVoiceMode(false);
        }
    }

    public boolean isVoiceMode() {
        return voiceMode;
    }

    private void setVoiceMode(boolean enabled) {
        if (voiceMode == enabled) {
            return;
        }
        voiceMode = enabled;
        if (voiceMode) {
            resetKeyboardAndPanels();
        }
        updateModeViews();
        if (callback != null) {
            callback.onVoiceModeChanged(voiceMode);
        }
    }

    private void updateModeViews() {
        editText.setVisibility(voiceMode ? View.GONE : View.VISIBLE);
        if (inputMicView != null) {
            inputMicView.setVisibility(voiceMode ? View.GONE : View.VISIBLE);
        }
        voiceHoldView.setVisibility(voiceMode ? View.VISIBLE : View.GONE);
        voiceHoldView.setPressed(recording);
        inputBox.setSelected(voiceMode);
        setIcon(voiceButton, voiceMode ? R.drawable.ic_wechat_keyboard : R.drawable.ic_wechat_voice);
    }

    private void installHoldGesture() {
        voiceHoldView.setOnTouchListener((view, event) -> {
            if (!voiceMode) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    beginRecord(view);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    updateRecordTarget(event);
                    return true;
                case MotionEvent.ACTION_UP:
                    finishRecord();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    cancelRecord();
                    return true;
                default:
                    return true;
            }
        });
    }

    private void beginRecord(View anchor) {
        recording = true;
        target = WechatVoiceRecordOverlay.Target.SEND;
        anchor.setPressed(true);
        float rawX = rawX(anchor, 0f, anchor.getWidth() / 2f);
        float rawY = rawY(anchor, 0f, anchor.getHeight() / 2f);
        overlay.show(rawX, rawY);
        overlay.update(target, rawX, rawY);
        anchor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    private void updateRecordTarget(MotionEvent event) {
        if (!recording) {
            return;
        }
        WechatVoiceRecordOverlay.Target next = resolveTarget(event);
        if (target != next) {
            target = next;
            voiceHoldView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        overlay.update(target, rawX(event), rawY(event));
    }

    private WechatVoiceRecordOverlay.Target resolveTarget(MotionEvent event) {
        Rect rect = new Rect();
        voiceHoldView.getGlobalVisibleRect(rect);
        float rawX = rawX(event);
        float rawY = rawY(event);
        float verticalThreshold = rect.top - Utils.dpToPx(context, 58);
        if (rawY > verticalThreshold) {
            return WechatVoiceRecordOverlay.Target.SEND;
        }
        float center = rect.centerX();
        float horizontalDeadZone = Utils.dpToPx(context, 38);
        if (rawX < center - horizontalDeadZone) {
            return WechatVoiceRecordOverlay.Target.CANCEL;
        }
        if (rawX > center + horizontalDeadZone) {
            return WechatVoiceRecordOverlay.Target.TEXT;
        }
        return WechatVoiceRecordOverlay.Target.SEND;
    }

    private void finishRecord() {
        if (!recording) {
            return;
        }
        recording = false;
        voiceHoldView.setPressed(false);
        overlay.finish(target);
        target = WechatVoiceRecordOverlay.Target.SEND;
    }

    private void cancelRecord() {
        recording = false;
        voiceHoldView.setPressed(false);
        overlay.finish(WechatVoiceRecordOverlay.Target.CANCEL);
        target = WechatVoiceRecordOverlay.Target.SEND;
    }

    private float rawX(MotionEvent event) {
        return rawX(voiceHoldView, event.getX(), 0f);
    }

    private float rawY(MotionEvent event) {
        return rawY(voiceHoldView, event.getY(), 0f);
    }

    private float rawX(View view, float localX, float fallbackOffset) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return location[0] + localX + fallbackOffset;
    }

    private float rawY(View view, float localY, float fallbackOffset) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return location[1] + localY + fallbackOffset;
    }

    private void resetKeyboardAndPanels() {
        if (emojiLayout.isShowing()) {
            emojiLayout.dismiss();
        } else {
            emojiLayout.hidePopupView();
        }
        editText.clearFocus();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            editText.setShowSoftInputOnFocus(false);
        }
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
    }

    private void setIcon(AppCompatImageView view, @DrawableRes int resId) {
        if (view == null) {
            return;
        }
        android.graphics.drawable.Drawable drawable = ContextCompat.getDrawable(context, resId);
        if (drawable == null) {
            view.setImageDrawable(null);
            return;
        }
        drawable = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTint(drawable, iconColor);
        view.setImageDrawable(drawable);
    }
}
