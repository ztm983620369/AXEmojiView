package com.aghajari.sample.emojiview.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.widget.Toast;
import android.view.View;
import android.widget.TextView;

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
import com.aghajari.sample.emojiview.panel.ChatVoiceInputController;

public class EmojiPopupViewActivity extends AppCompatActivity {
    AXEmojiPopupLayout layout;
    ChatInputPanelHost panelHost;

    View edtParent;
    View inputBox;
    AXEmojiEditText edt;
    AppCompatImageView plusImg;
    AppCompatImageView emojiImg;
    AppCompatImageView voiceImg;
    AppCompatImageView inputMicImg;
    TextView sendView;
    TextView voiceHoldView;
    AXEmojiTextView textView;
    ChatInputPanelController inputPanelController;
    ChatVoiceInputController voiceInputController;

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
        inputBox = findViewById(R.id.inputBox);
        edt = findViewById(R.id.edt);
        plusImg = findViewById(R.id.plusView);
        emojiImg = findViewById(R.id.emojiView);
        voiceImg = findViewById(R.id.voiceView);
        inputMicImg = findViewById(R.id.inputMicView);
        sendView = findViewById(R.id.send_emoji);
        voiceHoldView = findViewById(R.id.voiceHoldView);
        textView = findViewById(R.id.textview);
        updateSendVisibility();

        AXEmojiPager emojiPager = UI.loadView(this,edt);
        panelHost = new ChatInputPanelHost(this, emojiPager);

        // create emoji popup
        layout.initPopupView(panelHost);
        inputPanelController = new ChatInputPanelController(this, layout, panelHost, edt, plusImg, emojiImg, color);
        voiceInputController = new ChatVoiceInputController(this, layout, edt, inputBox, voiceHoldView, voiceImg,
                inputMicImg, color, voiceMode -> updateSendVisibility());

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
                voiceInputController.exitVoiceMode();
                inputPanelController.onInputClicked();
            }
            return false;
        });
        plusImg.setOnClickListener(view -> {
            voiceInputController.exitVoiceMode();
            inputPanelController.onPlusButtonClicked();
        });
        emojiImg.setOnClickListener(view -> {
            voiceInputController.exitVoiceMode();
            inputPanelController.onEmojiButtonClicked();
        });
        voiceImg.setOnClickListener(view -> {
            if (voiceInputController.isVoiceMode()) {
                voiceInputController.exitVoiceMode();
                inputPanelController.onInputClicked();
            } else {
                voiceInputController.toggleVoiceMode();
            }
        });
        edt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSendVisibility();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        sendView.setOnClickListener(view -> {
            if (!TextUtils.isEmpty(edt.getText())){
                textView.setText(edt.getText().toString());
                edt.setText("");
            }
        });
    }

    private void updateSendVisibility() {
        boolean hasText = edt != null && edt.getText() != null && !TextUtils.isEmpty(edt.getText().toString().trim());
        if (plusImg != null) {
            plusImg.setVisibility(hasText && (voiceInputController == null || !voiceInputController.isVoiceMode())
                    ? View.GONE : View.VISIBLE);
        }
        if (sendView != null) {
            sendView.setVisibility(hasText && (voiceInputController == null || !voiceInputController.isVoiceMode())
                    ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        if (!layout.onBackPressed())
            super.onBackPressed();
    }
}
