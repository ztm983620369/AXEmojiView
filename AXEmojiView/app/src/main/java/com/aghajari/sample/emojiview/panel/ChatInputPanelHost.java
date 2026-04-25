package com.aghajari.sample.emojiview.panel;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;

import com.aghajari.emojiview.view.AXEmojiLayout;
import com.aghajari.emojiview.view.AXEmojiPager;

public class ChatInputPanelHost extends AXEmojiLayout {

    public enum Panel {
        EMOJI,
        PLUS
    }

    private final AXEmojiPager emojiPager;
    private final ChatExtensionPanelView extensionPanel;
    private Panel currentPanel = Panel.EMOJI;

    public ChatInputPanelHost(@NonNull Context context, @NonNull AXEmojiPager emojiPager) {
        super(context);
        this.emojiPager = emojiPager;
        this.extensionPanel = new ChatExtensionPanelView(context);

        if (emojiPager.getEditText() != null) {
            setEditText(emojiPager.getEditText());
        }

        emojiPager.show();
        addView(emojiPager, new AXEmojiLayout.LayoutParams());
        addView(extensionPanel, new AXEmojiLayout.LayoutParams());

        showEmojiPanel();
    }

    public void showEmojiPanel() {
        currentPanel = Panel.EMOJI;
        emojiPager.setVisibility(View.VISIBLE);
        extensionPanel.hidePanel();
    }

    public void showPlusPanel() {
        currentPanel = Panel.PLUS;
        emojiPager.setVisibility(View.GONE);
        extensionPanel.showPanel(extensionPanel.getLayoutParams() != null ? extensionPanel.getLayoutParams().height : 0);
    }

    public void setPanelHeight(int height) {
        extensionPanel.setPanelHeight(height);
    }

    public boolean isShowingPlusPanel() {
        return currentPanel == Panel.PLUS;
    }

    public ChatExtensionPanelView getExtensionPanel() {
        return extensionPanel;
    }

    @Override
    public void setEditText(android.widget.EditText editText) {
        super.setEditText(editText);
        emojiPager.setEditText(editText);
    }

    @Override
    public void setPopupInterface(com.aghajari.emojiview.view.AXPopupInterface popupInterface) {
        super.setPopupInterface(popupInterface);
        emojiPager.setPopupInterface(popupInterface);
    }

    @Override
    public void dismiss() {
        emojiPager.dismiss();
    }

    @Override
    protected void refresh() {
    }

    @Override
    protected void onShow() {
    }
}
