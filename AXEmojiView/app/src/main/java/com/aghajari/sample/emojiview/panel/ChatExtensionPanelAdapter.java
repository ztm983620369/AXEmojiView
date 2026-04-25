package com.aghajari.sample.emojiview.panel;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aghajari.emojiview.utils.Utils;
import com.aghajari.sample.emojiview.R;

import java.util.ArrayList;
import java.util.List;

public class ChatExtensionPanelAdapter extends RecyclerView.Adapter<ChatExtensionPanelAdapter.ActionViewHolder> {

    public interface OnActionClickListener {
        void onActionClick(ChatExtensionPanelItem item, int position);
    }

    private final List<ChatExtensionPanelItem> items = new ArrayList<>();
    private OnActionClickListener listener;

    public void setItems(@NonNull List<ChatExtensionPanelItem> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnActionClickListener(OnActionClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ActionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_extension_item, parent, false);
        return new ActionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActionViewHolder holder, int position) {
        ChatExtensionPanelItem item = items.get(position);
        holder.title.setText(item.getTitle());

        Drawable icon = ContextCompat.getDrawable(holder.icon.getContext(), item.getIconRes());
        if (icon != null) {
            icon = DrawableCompat.wrap(icon.mutate());
            DrawableCompat.setTint(icon, ContextCompat.getColor(holder.icon.getContext(), R.color.chatPanelIconTint));
            holder.icon.setImageDrawable(icon);
        } else {
            holder.icon.setImageDrawable(null);
        }

        Drawable background = ContextCompat.getDrawable(holder.iconContainer.getContext(), R.drawable.chat_extension_item_surface);
        if (background != null) {
            background = DrawableCompat.wrap(background.mutate());
            DrawableCompat.setTint(background, item.getBackgroundColor());
            holder.iconContainer.setBackground(background);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onActionClick(item, holder.getBindingAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ActionViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout iconContainer;
        final AppCompatImageView icon;
        final TextView title;

        ActionViewHolder(@NonNull View itemView) {
            super(itemView);
            iconContainer = itemView.findViewById(R.id.icon_container);
            icon = itemView.findViewById(R.id.icon);
            title = itemView.findViewById(R.id.title);
            Utils.setClickEffect(itemView, false);
        }
    }
}
