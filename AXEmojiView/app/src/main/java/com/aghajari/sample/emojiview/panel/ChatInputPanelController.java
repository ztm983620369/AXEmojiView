package com.aghajari.sample.emojiview.panel;

import android.content.Context;
import android.graphics.drawable.Drawable;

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

    private ChatInputMode currentMode = ChatInputMode.NONE;
    private int panelHeight = 0;

    public ChatInputPanelController(Context context,
                                    AXEmojiPopupLayout emojiLayout,
                                    ChatInputPanelHost panelHost,
                                    AXEmojiEditText editText,
                                    AppCompatImageView plusButton,
                                    AppCompatImageView emojiButton) {
        this.context = context;
        this.emojiLayout = emojiLayout;
        this.panelHost = panelHost;
        this.editText = editText;
        this.plusButton = plusButton;
        this.emojiButton = emojiButton;
        panelHeight = Math.max(Utils.getKeyboardHeight(context, 0), Utils.dp(context, 264));
        panelHost.setPanelHeight(panelHeight);
        emojiLayout.setMinHeight(panelHeight);
        installPopupListener();
        updateButtons();
    }

    public void openKeyboard() {
        focusEditText();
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
            openKeyboard();
            return;
        }
        panelHost.showEmojiPanel();
        emojiLayout.show();
    }

    public void onPlusButtonClicked() {
        if (currentMode == ChatInputMode.PLUS) {
            openKeyboard();
            return;
        }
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
                setMode(panelHost.isShowingPlusPanel() ? ChatInputMode.PLUS : ChatInputMode.EMOJI);
            }

            @Override
            public void onDismiss() {
                setMode(ChatInputMode.NONE);
            }

            @Override
            public void onKeyboardOpened(int height) {
                int newPanelHeight = Math.max(height, Utils.dp(context, 264));
                if (newPanelHeight != panelHeight) {
                    panelHeight = newPanelHeight;
                    panelHost.setPanelHeight(panelHeight);
                    emojiLayout.setMinHeight(panelHeight);
                }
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

    private void setMode(ChatInputMode mode) {
        if (currentMode == mode) {
            return;
        }
        currentMode = mode;
        updateButtons();
    }

    private void updateButtons() {
        setIcon(plusButton, currentMode == ChatInputMode.PLUS ? R.drawable.ic_msg_panel_kb : android.R.drawable.ic_input_add);
        setIcon(emojiButton, currentMode == ChatInputMode.EMOJI ? R.drawable.ic_msg_panel_kb : R.drawable.ic_msg_panel_smiles);
    }

    private void setIcon(AppCompatImageView view, @DrawableRes int resId) {
        Drawable drawable = ContextCompat.getDrawable(context, resId);
        if (drawable == null) {
            view.setImageDrawable(null);
            return;
        }
        drawable = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTint(drawable, 0xFF111111);
        view.setImageDrawable(drawable);
    }
}
