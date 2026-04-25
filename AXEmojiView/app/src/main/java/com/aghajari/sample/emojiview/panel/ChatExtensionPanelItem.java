package com.aghajari.sample.emojiview.panel;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

public class ChatExtensionPanelItem {
    @DrawableRes
    private final int iconRes;
    @ColorInt
    private final int backgroundColor;
    @NonNull
    private final String title;

    public ChatExtensionPanelItem(@DrawableRes int iconRes, @ColorInt int backgroundColor, @NonNull String title) {
        this.iconRes = iconRes;
        this.backgroundColor = backgroundColor;
        this.title = title;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    @ColorInt
    public int getBackgroundColor() {
        return backgroundColor;
    }

    @NonNull
    public String getTitle() {
        return title;
    }
}
