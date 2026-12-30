package com.nguyendinhhuy.talent_k24411T;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.nguyendinhhuy.talent_k24411T.ui.LuxuryMotionController;

public class AboutUsActivity extends AppCompatActivity {

    private LuxuryMotionController motion;

    private View layoutTopBar, btnBack, layoutAvatar, viewAvatarHalo, imgAvatar;
    private View tvBadge, tvName, tvRole, layoutStats, cardStatMssv;
    private View cardProfileInfo, rowMssv, cardBio, viewShimmerBeam, tvFooter;
    private MaterialCardView btnBackHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_about_us);

        View scrollContainer = findViewById(R.id.scrollContainer);
        ViewCompat.setOnApplyWindowInsetsListener(scrollContainer, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        motion = new LuxuryMotionController(this);
        initViews();
        setupListeners();
        startMotion();
    }

    private void initViews() {
        layoutTopBar = findViewById(R.id.layoutTopBar);
        btnBack = findViewById(R.id.btnBack);
        layoutAvatar = findViewById(R.id.layoutAvatar);
        viewAvatarHalo = findViewById(R.id.viewAvatarHalo);
        imgAvatar = findViewById(R.id.imgAvatar);

        tvBadge = findViewById(R.id.tvBadge);
        tvName = findViewById(R.id.tvName);
        tvRole = findViewById(R.id.tvRole);
        layoutStats = findViewById(R.id.layoutStats);
        cardStatMssv = findViewById(R.id.cardStatMssv);

        cardProfileInfo = findViewById(R.id.cardProfileInfo);
        rowMssv = findViewById(R.id.rowMssv);
        cardBio = findViewById(R.id.cardBio);
        btnBackHome = findViewById(R.id.btnBackHome);
        viewShimmerBeam = findViewById(R.id.viewShimmerBeam);
        tvFooter = findViewById(R.id.tvFooter);
    }

    private void setupListeners() {
        motion.bindTactilePress(0.95f, btnBack, btnBackHome, cardStatMssv);

        View.OnClickListener backAction = v -> finish();
        btnBack.setOnClickListener(backAction);
        btnBackHome.setOnClickListener(backAction);

        View.OnClickListener copyMssvAction = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("MSSV", getString(R.string.about_mssv_value));
                clipboard.setPrimaryClip(clip);
            }
            Toast.makeText(this, R.string.about_copied_mssv, Toast.LENGTH_SHORT).show();
        };
        cardStatMssv.setOnClickListener(copyMssvAction);
        rowMssv.setOnClickListener(copyMssvAction);

        imgAvatar.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            layoutAvatar.animate()
                    .scaleX(1.07f)
                    .scaleY(1.07f)
                    .setDuration(160L)
                    .setInterpolator(motion.getSilkEaseOut())
                    .withEndAction(() -> layoutAvatar.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(320L)
                            .setInterpolator(new OvershootInterpolator(2.0f))
                            .start())
                    .start();
        });
    }

    private void startMotion() {
        motion.startAmbient(
                findViewById(R.id.orbIndigo),
                findViewById(R.id.orbGold),
                findViewById(R.id.orbCyan),
                viewAvatarHalo
        );
        motion.playEntrance(
                layoutAvatar,
                new View[]{
                        layoutTopBar, tvBadge, tvName, tvRole, layoutStats,
                        cardProfileInfo, cardBio, btnBackHome, tvFooter
                },
                new View[]{cardProfileInfo, cardBio}
        );
        motion.startPeriodicShimmer(btnBackHome, viewShimmerBeam, 1500L, 3600L, null);
    }
}
