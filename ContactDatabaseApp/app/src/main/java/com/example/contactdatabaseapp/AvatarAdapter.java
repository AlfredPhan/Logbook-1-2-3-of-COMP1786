package com.example.contactdatabaseapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder> {

    private int[] avatarResources;
    private int selectedPosition = RecyclerView.NO_POSITION; // lưu vị trí được chọn
    private OnAvatarClickListener listener;

    public interface OnAvatarClickListener {
        void onAvatarClick(int avatarResourceId);
    }

    public AvatarAdapter(int[] avatarResources) {
        this.avatarResources = avatarResources;
    }

    public void setOnAvatarClickListener(OnAvatarClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AvatarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avatar, parent, false);
        return new AvatarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AvatarViewHolder holder, int position) {
        int avatarResId = avatarResources[position];
        boolean isSelected = (position == selectedPosition);
        holder.bind(avatarResId, isSelected);
    }

    @Override
    public int getItemCount() {
        return avatarResources.length;
    }

    class AvatarViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewAvatar;

        public AvatarViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewAvatar = itemView.findViewById(R.id.imageViewAvatar);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    // cập nhật vị trí được chọn
                    int previousPosition = selectedPosition;
                    selectedPosition = position;
                    notifyItemChanged(previousPosition);
                    notifyItemChanged(selectedPosition);

                    if (listener != null) {
                        listener.onAvatarClick(avatarResources[position]);
                    }
                }
            });
        }

        public void bind(int avatarResourceId, boolean isSelected) {
            imageViewAvatar.setImageResource(avatarResourceId);
            imageViewAvatar.setAlpha(isSelected ? 0.6f : 1.0f);
            imageViewAvatar.setBackgroundResource(
                    isSelected ? R.drawable.avatar_selected_border : R.drawable.avatar_background
            );
        }
    }
}
