package com.aghajari.sample.emojiview.panel;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.DrawableRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.aghajari.emojiview.listener.SimplePopupAdapter;
import com.aghajari.emojiview.utils.Utils;
import com.aghajari.emojiview.view.AXEmojiEditText;
import com.aghajari.emojiview.view.AXEmojiPopupLayout;
import com.aghajari.sample.emojiview.R;

public class ChatInputPanelController {

    private final Context context;
    private final AXEmojiPopupLayout emojiLayout;
    private final ChatInputPanelHost panelHost;
    private final AXEmojiEditText editText;
    private final AppCompatImageView plusButton;
    private final AppCompatImageView emojiButton;
    private final int iconColor;

    private ChatInputMode currentMode = ChatInputMode.NONE;
    private int panelHeight = 0;
    private final int emojiPanelExtraHeight;
    private boolean switchingToKeyboard = false;

    public ChatInputPanelController(Context context,
                                    AXEmojiPopupLayout emojiLayout,
                                    ChatInputPanelHost panelHost,
                                    AXEmojiEditText editText,
                                    AppCompatImageView plusButton,
                                    AppCompatImageView emojiButton,
                                    int iconColor) {
        this.context = context;
        this.emojiLayout = emojiLayout;
        this.panelHost = panelHost;
        this.editText = editText;
        this.plusButton = plusButton;
        this.emojiButton = emojiButton;
        this.iconColor = iconColor;
        emojiPanelExtraHeight = Utils.dp(context, 10);
        panelHeight = Math.max(Utils.getKeyboardHeight(context, 0), Utils.dp(context, 264));
        panelHost.setPanelHeight(panelHeight);
        emojiLayout.setMinHeight(panelHeight);
        emojiLayout.setChangeHeightWithKeyboard(true);
        installPopupListener();
        updateButtons();
    }

    public void openKeyboard() {
        setSoftInputOnFocus(true);
        focusEditText();
        if (currentMode == ChatInputMode.EMOJI) {
            switchingToKeyboard = true;
            setMode(ChatInputMode.KEYBOARD);
        }
        if (emojiLayout.isShowing()) {
            emojiLayout.hideAndOpenKeyboard();
        } else {
            emojiLayout.openKeyboard();
        }
    }

    public void onInputClicked() {
        openKeyboard();
    }

    public void onEmojiButtonClicked() {
        if (currentMode == ChatInputMode.EMOJI) {
            setSoftInputOnFocus(true);
            switchingToKeyboard = true;
            setMode(ChatInputMode.KEYBOARD);
            emojiLayout.hideAndOpenKeyboard();
            return;
        }
        setSoftInputOnFocus(false);
        emojiLayout.hideSearchView();
        panelHost.showEmojiPanel();
        emojiLayout.show();
    }

    public void onPlusButtonClicked() {
        if (currentMode == ChatInputMode.PLUS) {
            setSoftInputOnFocus(true);
            emojiLayout.hideAndOpenKeyboard();
            return;
        }
        if (currentMode == ChatInputMode.EMOJI) {
            setMode(ChatInputMode.PLUS);
        }
        setSoftInputOnFocus(false);
        emojiLayout.hideSearchView();
        panelHost.showPlusPanel();
        emojiLayout.show();
    }

    public boolean onBackPressed() {
        return false;
    }

    private void installPopupListener() {
        emojiLayout.setPopupListener(new SimplePopupAdapter() {
            @Override
            public void onShow() {
                setSoftInputOnFocus(false);
                if (switchingToKeyboard) {
                    return;
                }
                setMode(panelHost.isShowingPlusPanel() ? ChatInputMode.PLUS : ChatInputMode.EMOJI);
            }

            @Override
            public void onDismiss() {
                switchingToKeyboard = false;
                setSoftInputOnFocus(true);
                setMode(ChatInputMode.NONE);
            }

            @Override
            public void onKeyboardOpened(int height) {
                int newPanelHeight = Math.max(height, Utils.dp(context, 264));
                if (newPanelHeight != panelHeight) {
                    panelHeight = newPanelHeight;
                    emojiLayout.setMinHeight(panelHeight);
                    panelHost.setPanelHeight(panelHeight);
                }
                setSoftInputOnFocus(true);
                switchingToKeyboard = false;
                setMode(ChatInputMode.KEYBOARD);
            }

            @Override
            public void onKeyboardClosed() {
                if (emojiLayout.isShowing()) {
                    setMode(panelHost.isShowingPlusPanel() ? ChatInputMode.PLUS : ChatInputMode.EMOJI);
                } else {
                    setMode(ChatInputMode.NONE);
                }
            }
        });
    }

    private void focusEditText() {
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();
    }

    private void setSoftInputOnFocus(boolean enabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            editText.setShowSoftInputOnFocus(enabled);
        }
    }

    private void setMode(ChatInputMode mode) {
        if (currentMode == mode) {
            return;
        }
        currentMode = mode;
        updatePanelHeight();
        updateButtons();
    }

    private void updatePanelHeight() {
        panelHost.setPanelHeight(panelHeight);
        emojiLayout.setMinHeight(panelHeight);
        emojiLayout.setPopupHeightExtension(currentMode == ChatInputMode.EMOJI ? emojiPanelExtraHeight : 0,
                emojiLayout.isShowing());
    }

    private void updateButtons() {
        setIcon(plusButton, R.drawable.ic_wechat_plus);
        setIcon(emojiButton, currentMode == ChatInputMode.EMOJI ? R.drawable.ic_wechat_keyboard : R.drawable.ic_wechat_smile);
    }

    private void setIcon(AppCompatImageView view, @DrawableRes int resId) {
        Drawable drawable = ContextCompat.getDrawable(context, resId);
        if (drawable == null) {
            view.setImageDrawable(null);
            return;
        }
        drawable = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTint(drawable, iconColor);
        view.setImageDrawable(drawable);
    }
}
