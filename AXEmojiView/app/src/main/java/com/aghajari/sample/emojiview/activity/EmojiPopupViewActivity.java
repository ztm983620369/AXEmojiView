package com.aghajari.sample.emojiview.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import com.aghajari.emojiview.AXEmojiManager;
import com.aghajari.emojiview.AXEmojiUtils;
import com.aghajari.emojiview.search.AXEmojiSearchView;
import com.aghajari.emojiview.view.AXEmojiEditText;
import com.aghajari.emojiview.view.AXEmojiPager;
import com.aghajari.emojiview.view.AXEmojiPopupLayout;
import com.aghajari.emojiview.view.AXEmojiTextView;
import com.aghajari.sample.emojiview.R;
import com.aghajari.sample.emojiview.UI;
import com.aghajari.sample.emojiview.panel.ChatInputPanelHost;
import com.aghajari.sample.emojiview.panel.ChatInputPanelController;

public class EmojiPopupViewActivity extends AppCompatActivity {
    AXEmojiPopupLayout layout;
    ChatInputPanelHost panelHost;

    View edtParent;
    AXEmojiEditText edt;
    AppCompatImageView plusImg;
    AppCompatImageView emojiImg;
    AXEmojiTextView textView;
    ChatInputPanelController inputPanelController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getIntent().hasExtra("load")) {
            setContentView(R.layout.emoji_activity_layout_view);
            init(Color.BLACK);
        }
    }

    protected void init(final int color){

        getSupportActionBar().setTitle(AXEmojiUtils.replaceWithEmojis(this,
                "AXEmojiView "+AXEmojiUtils.getEmojiUnicode(0x1f60d),20));

        layout = findViewById(R.id.layout);

        // get emoji edit text
        edtParent = findViewById(R.id.edt_parent);
        edt = findViewById(R.id.edt);
        plusImg = findViewById(R.id.plusView);
        emojiImg = findViewById(R.id.emojiView);
        textView = findViewById(R.id.textview);

        AXEmojiPager emojiPager = UI.loadView(this,edt);
        panelHost = new ChatInputPanelHost(this, emojiPager);

        // create emoji popup
        layout.initPopupView(panelHost);
        inputPanelController = new ChatInputPanelController(this, layout, panelHost, edt, plusImg, emojiImg);

        // SearchView
        if (AXEmojiManager.isAXEmojiView(emojiPager.getPage(0))) {
            layout.setSearchView(new AXEmojiSearchView(this, emojiPager.getPage(0)));
            emojiPager.setOnFooterItemClicked((view, leftIcon) -> {
                if (leftIcon) layout.showSearchView();
            });
        }

        panelHost.getExtensionPanel().setOnActionClickListener((item, position) ->
                Toast.makeText(this, getString(R.string.chat_action_clicked, item.getTitle()), Toast.LENGTH_SHORT).show());

        edt.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                inputPanelController.onInputClicked();
            }
            return false;
        });
        plusImg.setOnClickListener(view -> inputPanelController.onPlusButtonClicked());
        emojiImg.setOnClickListener(view -> inputPanelController.onEmojiButtonClicked());


        findViewById(R.id.send_emoji).setOnClickListener(view -> {
            if (!TextUtils.isEmpty(edt.getText())){
                textView.setText(edt.getText().toString());
                edt.setText("");
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (!layout.onBackPressed())
            super.onBackPressed();
    }
}
