package com.nguyendinhhuy.talent_k24411T.ui;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import java.util.ArrayList;
import java.util.List;

/**
 * Deep UI motion module centralizing Luxury Obsidian & Gold animations
 * (aurora orb float, halo breathing, tactile spring press, shimmer sweep, staggered entrance, shake)
 * with automatic lifecycle cleanup.
 */
public final class LuxuryMotionController implements DefaultLifecycleObserver {

    private final List<Animator> runningAnimators = new ArrayList<>();
    private final List<ObjectAnimator> shimmerAnimators = new ArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final PathInterpolator silkEaseOut = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
    private boolean released = false;

    public LuxuryMotionController(@NonNull LifecycleOwner owner) {
        owner.getLifecycle().addObserver(this);
    }

    public PathInterpolator getSilkEaseOut() {
        return silkEaseOut;
    }

    public void startAmbient(@Nullable View orbIndigo,
                             @Nullable View orbGold,
                             @Nullable View orbCyan,
                             @Nullable View halo) {
        if (orbIndigo != null) animateOrbFloat(orbIndigo, 26f, 22f, 7200L);
        if (orbGold != null) animateOrbFloat(orbGold, -24f, 26f, 8900L);
        if (orbCyan != null) animateOrbFloat(orbCyan, 20f, -24f, 10200L);

        if (halo != null) {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(halo, View.SCALE_X, 0.90f, 1.12f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(halo, View.SCALE_Y, 0.90f, 1.12f);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(halo, View.ALPHA, 0.45f, 0.95f);

            for (ObjectAnimator anim : new ObjectAnimator[]{scaleX, scaleY, alpha}) {
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setRepeatMode(ValueAnimator.REVERSE);
                anim.setDuration(2850L);
                anim.setInterpolator(new AccelerateDecelerateInterpolator());
            }

            AnimatorSet set = new AnimatorSet();
            set.playTogether(scaleX, scaleY, alpha);
            set.start();
            runningAnimators.add(set);
        }
    }

    public void startPeriodicShimmer(@NonNull View buttonContainer,
                                     @NonNull View shimmerBeam,
                                     long initialDelayMs,
                                     long intervalMs,
                                     @Nullable ShimmerCondition condition) {
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (released) return;
                if (condition == null || condition.shouldRun()) {
                    sweepShimmerOnce(buttonContainer, shimmerBeam);
                }
                mainHandler.postDelayed(this, intervalMs);
            }
        };
        mainHandler.postDelayed(runnable, initialDelayMs);
    }

    @SuppressLint("ClickableViewAccessibility")
    public void bindTactilePress(float pressedScale, @NonNull View... views) {
        for (View view : views) {
            if (view == null) continue;
            view.setOnTouchListener((v, event) -> {
                if (!v.isEnabled()) return false;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate()
                                .scaleX(pressedScale)
                                .scaleY(pressedScale)
                                .setDuration(110L)
                                .setInterpolator(silkEaseOut)
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(240L)
                                .setInterpolator(new OvershootInterpolator(1.6f))
                                .start();
                        break;
                }
                return false;
            });
        }
    }

    public void playEntrance(@Nullable View hero,
                             @NonNull View[] staggeredViews,
                             @Nullable View[] scaleRevealViews) {
        if (hero != null) {
            hero.setAlpha(0f);
            hero.setScaleX(0.78f);
            hero.setScaleY(0.78f);
            hero.setTranslationY(24f);
            hero.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setDuration(680L)
                    .setStartDelay(60L)
                    .setInterpolator(silkEaseOut)
                    .start();
        }

        for (View v : staggeredViews) {
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(38f);
            if (contains(scaleRevealViews, v)) {
                v.setScaleX(0.96f);
                v.setScaleY(0.96f);
            }
        }

        long delay = 100L;
        for (View v : staggeredViews) {
            if (v == null) continue;
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(580L)
                    .setStartDelay(delay)
                    .setInterpolator(silkEaseOut)
                    .start();
            delay += 65L;
        }
    }

    public void shake(@NonNull View view) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                view, View.TRANSLATION_X, 0f, 20f, -20f, 14f, -14f, 8f, -8f, 0f
        );
        animator.setDuration(440L);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
    }

    public void postDelayed(@NonNull Runnable action, long delayMs) {
        if (released) return;
        mainHandler.postDelayed(() -> {
            if (!released) action.run();
        }, delayMs);
    }

    public void release() {
        released = true;
        mainHandler.removeCallbacksAndMessages(null);
        for (ObjectAnimator anim : shimmerAnimators) {
            anim.cancel();
        }
        shimmerAnimators.clear();
        for (Animator animator : runningAnimators) {
            animator.cancel();
        }
        runningAnimators.clear();
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        release();
    }

    public interface ShimmerCondition {
        boolean shouldRun();
    }

    private void animateOrbFloat(View orb, float deltaX, float deltaY, long durationMs) {
        ObjectAnimator moveX = ObjectAnimator.ofFloat(orb, View.TRANSLATION_X, 0f, deltaX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(orb, View.TRANSLATION_Y, 0f, deltaY);
        ObjectAnimator pulseAlpha = ObjectAnimator.ofFloat(orb, View.ALPHA, 0.72f, 1f);

        for (ObjectAnimator anim : new ObjectAnimator[]{moveX, moveY, pulseAlpha}) {
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setRepeatMode(ValueAnimator.REVERSE);
            anim.setDuration(durationMs);
            anim.setInterpolator(new AccelerateDecelerateInterpolator());
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(moveX, moveY, pulseAlpha);
        set.start();
        runningAnimators.add(set);
    }

    private void sweepShimmerOnce(View container, View beam) {
        int buttonWidth = container.getWidth();
        if (buttonWidth <= 0) return;

        float startX = -beam.getWidth() - 60f;
        float endX = buttonWidth + 80f;

        beam.setTranslationX(startX);
        ObjectAnimator animator = ObjectAnimator.ofFloat(beam, View.TRANSLATION_X, startX, endX);
        animator.setDuration(950L);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
        shimmerAnimators.add(animator);
    }

    private static boolean contains(@Nullable View[] array, View target) {
        if (array == null) return false;
        for (View v : array) {
            if (v == target) return true;
        }
        return false;
    }
}
