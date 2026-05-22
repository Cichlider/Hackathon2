package com.example.myapplication;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.UUID;

import dao.model.Post;
import dao.model.User;

public class UserProfileActivity extends AppCompatActivity {
    public static final String EXTRA_USER_ID = "user_id";

    private UUID userId;
    private TextView textProfileAvatar;
    private TextView textProfileName;
    private TextView textProfileMeta;
    private RecyclerView recyclerProfilePosts;
    private Button buttonFollow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiPreferences.applyAppearance(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);
        View root = findViewById(R.id.userProfileRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    view.getPaddingLeft(),
                    view.getPaddingTop() + systemBars.top,
                    view.getPaddingRight(),
                    view.getPaddingBottom() + systemBars.bottom
            );
            return insets;
        });

        String id = getIntent().getStringExtra(EXTRA_USER_ID);
        userId = id == null ? null : UUID.fromString(id);
        textProfileAvatar = findViewById(R.id.textProfileAvatar);
        textProfileName = findViewById(R.id.textProfileName);
        textProfileMeta = findViewById(R.id.textProfileMeta);
        recyclerProfilePosts = findViewById(R.id.recyclerProfilePosts);
        recyclerProfilePosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerProfilePosts.setNestedScrollingEnabled(false);
        buttonFollow = findViewById(R.id.buttonProfileFollow);

        findViewById(R.id.buttonProfileBack).setOnClickListener(v -> finish());
        buttonFollow.setOnClickListener(v -> {
            AppData.toggleFollow(userId);
            refresh();
        });
        refresh();
    }

    private void refresh() {
        User user = AppData.getUser(userId);
        if (user == null) {
            finish();
            return;
        }
        textProfileName.setText(AppData.getDisplayName(this, userId));
        textProfileAvatar.setText(AppData.getAvatarLetter(this, userId));
        GradientDrawable avatar = (GradientDrawable) ContextCompat.getDrawable(this, R.drawable.bg_avatar_circle).mutate();
        avatar.setColor(AppData.getAvatarColor(this, userId));
        textProfileAvatar.setBackground(avatar);
        ArrayList<Post> posts = AppData.getPostsByUser(userId);
        textProfileMeta.setText(getString(R.string.profile_meta_format, user.username(), posts.size()));
        boolean following = AppData.isFollowing(userId);
        buttonFollow.setVisibility(userId.equals(AppData.getCurrentUserId()) ? View.GONE : View.VISIBLE);
        buttonFollow.setText(following ? R.string.action_following : R.string.action_follow);
        buttonFollow.setAlpha(following ? 0.55f : 1.0f);

        PostAdapter adapter = new PostAdapter(posts);
        adapter.setOnClickListener(this::openPost);
        adapter.setOnVoteClickListener((post, direction) -> AppData.togglePostVote(post, direction));
        adapter.setOnBookmarkClickListener(AppData::togglePostBookmark);
        adapter.setOnUserClickListener(clickedUserId -> {
            if (!userId.equals(clickedUserId)) {
                Intent intent = new Intent(this, UserProfileActivity.class);
                intent.putExtra(EXTRA_USER_ID, clickedUserId.toString());
                startActivity(intent);
            }
        });
        recyclerProfilePosts.setAdapter(adapter);
    }

    private void openPost(Post post) {
        Intent intent = new Intent(this, PostViewerActivity.class);
        intent.putExtra(PostViewerActivity.EXTRA_POST_ID, post.id.toString());
        startActivity(intent);
    }
}
