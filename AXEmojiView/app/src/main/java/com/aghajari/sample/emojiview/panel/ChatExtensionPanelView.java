package com.aghajari.sample.emojiview.panel;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aghajari.sample.emojiview.R;

import java.util.ArrayList;
import java.util.List;

public class ChatExtensionPanelView extends androidx.appcompat.widget.LinearLayoutCompat {

    private final ChatExtensionPanelAdapter adapter = new ChatExtensionPanelAdapter();

    public ChatExtensionPanelView(@NonNull Context context) {
        this(context, null);
    }

    public ChatExtensionPanelView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ChatExtensionPanelView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.chat_extension_panel, this, true);
        RecyclerView recyclerView = findViewById(R.id.recycler);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 4));
        recyclerView.setAdapter(adapter);
        recyclerView.setOverScrollMode(OVER_SCROLL_NEVER);
        adapter.setItems(createDefaultItems());
        setVisibility(GONE);
    }

    public void setOnActionClickListener(ChatExtensionPanelAdapter.OnActionClickListener listener) {
        adapter.setOnActionClickListener(listener);
    }

    public void showPanel(int height) {
        setPanelHeight(height);
        setVisibility(VISIBLE);
    }

    public void hidePanel() {
        setVisibility(GONE);
    }

    public boolean isShowing() {
        return getVisibility() == VISIBLE;
    }

    public void setPanelHeight(int height) {
        if (height <= 0) {
            return;
        }
        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp == null) {
            lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
        } else {
            lp.height = height;
        }
        setLayoutParams(lp);
    }

    private List<ChatExtensionPanelItem> createDefaultItems() {
        List<ChatExtensionPanelItem> items = new ArrayList<>();
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_gallery, 0xFFE8F4FF, getContext().getString(R.string.chat_action_album)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_camera, 0xFFEAF8EE, getContext().getString(R.string.chat_action_camera)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_upload, 0xFFFFF1DF, getContext().getString(R.string.chat_action_file)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_mylocation, 0xFFFFE9EC, getContext().getString(R.string.chat_action_location)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_call, 0xFFF2ECFF, getContext().getString(R.string.chat_action_contact)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_menu_save, 0xFFFFF7D9, getContext().getString(R.string.chat_action_favorite)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_btn_speak_now, 0xFFE6F7F4, getContext().getString(R.string.chat_action_voice_call)));
        items.add(new ChatExtensionPanelItem(android.R.drawable.ic_media_play, 0xFFEFEFFF, getContext().getString(R.string.chat_action_music)));
        return items;
    }
}
