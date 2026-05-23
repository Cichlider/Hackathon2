package com.example.myapplication;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Locale;

import dao.model.User;

public class YouFragment extends Fragment implements RefreshablePage {
    private TextView textYouAvatar;
    private TextView textYouNickname;
    private TextView textYouUid;
    private TextView textYouLanguageValue;
    private TextView textYouThemeValue;
    private TextView textYouMode;
    private Button buttonYouToggleMode;
    private Button buttonYouLogout;
    private Button buttonYouQueue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_you, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textYouAvatar = view.findViewById(R.id.textYouAvatar);
        textYouNickname = view.findViewById(R.id.textYouNickname);
        textYouUid = view.findViewById(R.id.textYouUid);
        textYouLanguageValue = view.findViewById(R.id.textYouLanguageValue);
        textYouThemeValue = view.findViewById(R.id.textYouThemeValue);
        textYouMode = view.findViewById(R.id.textYouMode);
        buttonYouToggleMode = view.findViewById(R.id.buttonYouToggleMode);
        buttonYouLogout = view.findViewById(R.id.buttonYouLogout);
        buttonYouQueue = view.findViewById(R.id.buttonYouQueue);
        Button buttonEditAvatar = view.findViewById(R.id.buttonEditAvatar);
        Button buttonEditNickname = view.findViewById(R.id.buttonEditNickname);
        LinearLayout buttonYouLanguage = view.findViewById(R.id.buttonYouLanguage);
        LinearLayout buttonYouTheme = view.findViewById(R.id.buttonYouTheme);

        Button buttonYouFollowing = view.findViewById(R.id.buttonYouFollowing);
        buttonEditAvatar.setOnClickListener(v -> host().showAvatarPicker());
        buttonEditNickname.setOnClickListener(v -> host().showNicknameDialog());
        buttonYouLanguage.setOnClickListener(v -> host().showLanguageDialog());
        buttonYouTheme.setOnClickListener(v -> host().showThemeDialog());
        buttonYouToggleMode.setOnClickListener(v -> host().signOutToLogin());
        buttonYouLogout.setOnClickListener(v -> host().signOutToLogin());
        buttonYouQueue.setOnClickListener(v -> host().openModerationQueue());
        buttonYouFollowing.setOnClickListener(v -> showFollowingList());

        refreshContent();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshContent();
    }

    @Override
    public void refreshContent() {
        if (!isAdded() || getView() == null || textYouAvatar == null) {
            return;
        }

        String nickname = UiPreferences.getProfileNickname(requireContext());
        String uid = UiPreferences.getProfileUid(requireContext());

        textYouNickname.setText(nickname);
        textYouUid.setText(getString(R.string.you_uid_format, uid));
        String avatarImageUri = UiPreferences.getAvatarImageUri(requireContext());
        if (avatarImageUri != null) {
            try {
                Bitmap bmp = BitmapFactory.decodeFile(Uri.parse(avatarImageUri).getPath());
                if (bmp != null) {
                    RoundedBitmapDrawable d = RoundedBitmapDrawableFactory.create(getResources(), bmp);
                    d.setCircular(true);
                    textYouAvatar.setBackground(d);
                    textYouAvatar.setText("");
                } else {
                    showDefaultAvatar(nickname);
                }
            } catch (Exception ignored) {
                showDefaultAvatar(nickname);
            }
        } else {
            showDefaultAvatar(nickname);
        }
        textYouLanguageValue.setText("zh-CN".equals(UiPreferences.getLanguageTag(requireContext()))
                ? getString(R.string.settings_language_zh)
                : getString(R.string.settings_language_en));
        textYouThemeValue.setText(UiPreferences.isDarkTheme(requireContext())
                ? getString(R.string.settings_theme_dark)
                : getString(R.string.settings_theme_light));
        textYouMode.setText(AppData.getCurrentModeLabel(requireContext()));
        buttonYouToggleMode.setText(R.string.action_switch_account);
        buttonYouQueue.setVisibility(AppData.isAdminMode() ? View.VISIBLE : View.GONE);
        buttonYouQueue.setEnabled(AppData.isAdminMode());
    }

    private void showFollowingList() {
        ArrayList<User> followed = AppData.getFollowedPeople();
        if (followed.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_no_following, Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundResource(R.drawable.bg_avatar_picker_dialog);
        content.setPadding(dp(20), dp(18), dp(20), dp(14));

        TextView title = new TextView(requireContext());
        title.setText(R.string.you_following);
        title.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_primary));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, dp(10));
        content.addView(title, titleParams);

        androidx.appcompat.app.AlertDialog[] dialogHolder = new androidx.appcompat.app.AlertDialog[1];

        for (int i = 0; i < followed.size(); i++) {
            final int idx = i;
            TextView item = new TextView(requireContext());
            item.setText(AppData.getDisplayName(requireContext(), followed.get(i).id()));
            item.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_primary));
            item.setTextSize(16);
            item.setPadding(0, dp(12), 0, dp(12));
            item.setOnClickListener(v -> {
                if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                Intent intent = new Intent(requireContext(), UserProfileActivity.class);
                intent.putExtra(UserProfileActivity.EXTRA_USER_ID, followed.get(idx).id().toString());
                startActivity(intent);
            });
            content.addView(item, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        TextView cancelBtn = new TextView(requireContext());
        cancelBtn.setText(R.string.action_cancel);
        cancelBtn.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_primary));
        cancelBtn.setTextSize(14);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setPadding(dp(12), dp(10), dp(4), dp(8));
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelParams.gravity = Gravity.END;
        cancelParams.setMargins(0, dp(8), 0, 0);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(
                requireContext(), R.style.ThemeOverlay_App_MaterialAlertDialog)
                .setView(content)
                .create();
        dialogHolder[0] = dialog;
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        content.addView(cancelBtn, cancelParams);

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private MainActivity host() {
        return (MainActivity) requireActivity();
    }

    private void showDefaultAvatar(String nickname) {
        textYouAvatar.setText(getAvatarLetter(nickname));
        textYouAvatar.setBackground(makeAvatarBackground(UiPreferences.getAvatarIndex(requireContext())));
    }

    private GradientDrawable makeAvatarBackground(int avatarIndex) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(UiPreferences.getGoogleColor(avatarIndex));
        return drawable;
    }

    private String getAvatarLetter(String nickname) {
        String trimmed = nickname == null ? "" : nickname.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.getDefault());
    }
}
