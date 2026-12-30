package com.nguyendinhhuy.talent_k24411T;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.nguyendinhhuy.talent_k24411T.ui.LuxuryMotionController;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "login_prefs";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_SAVED_USERNAME = "saved_username";

    private LuxuryMotionController motion;

    private View layoutTopBar, btnBackLogin, layoutLogo, viewLogoHalo, cardLogin, layoutDivider, layoutSocial;
    private View btnGoogleLogin, btnFacebookLogin, viewShimmerBeam;
    private MaterialCardView btnLogin;
    private MaterialCheckBox cbRememberMe;
    private TextView tvWelcome, tvSubtitle, tvForgotPassword, tvSignUp, tvLoginLabel;
    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private CircularProgressIndicator progressLogin;

    private boolean isLoggingIn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
        setContentView(R.layout.activity_login);

        View scrollContainer = findViewById(R.id.scrollContainer);
        ViewCompat.setOnApplyWindowInsetsListener(scrollContainer, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomInset);
            return insets;
        });

        motion = new LuxuryMotionController(this);
        initViews();
        restoreRememberedUser();
        setupSignUpText();
        setupInputFocusEffects();
        setupListeners();
        startMotion();
    }

    private void initViews() {
        layoutTopBar = findViewById(R.id.layoutTopBar);
        btnBackLogin = findViewById(R.id.btnBackLogin);
        layoutLogo = findViewById(R.id.layoutLogo);
        viewLogoHalo = findViewById(R.id.viewLogoHalo);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvSubtitle = findViewById(R.id.tvSubtitle);

        cardLogin = findViewById(R.id.cardLogin);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin = findViewById(R.id.btnLogin);
        viewShimmerBeam = findViewById(R.id.viewShimmerBeam);
        tvLoginLabel = findViewById(R.id.tvLoginLabel);
        progressLogin = findViewById(R.id.progressLogin);

        layoutDivider = findViewById(R.id.layoutDivider);
        layoutSocial = findViewById(R.id.layoutSocial);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        btnFacebookLogin = findViewById(R.id.btnFacebookLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
    }

    private void restoreRememberedUser() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean remember = prefs.getBoolean(KEY_REMEMBER, false);
        cbRememberMe.setChecked(remember);
        if (remember) {
            String savedUsername = prefs.getString(KEY_SAVED_USERNAME, "");
            if (!savedUsername.isEmpty()) {
                etUsername.setText(savedUsername);
            }
        }
    }

    private void saveRememberedUser(String username) {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        if (cbRememberMe.isChecked()) {
            editor.putBoolean(KEY_REMEMBER, true);
            editor.putString(KEY_SAVED_USERNAME, username);
        } else {
            editor.putBoolean(KEY_REMEMBER, false);
            editor.remove(KEY_SAVED_USERNAME);
        }
        editor.apply();
    }

    private void setupSignUpText() {
        String normalText = getString(R.string.dont_have_account);
        String highlightText = getString(R.string.sign_up_now);
        String fullText = normalText + highlightText;

        SpannableString spannable = new SpannableString(fullText);
        int start = normalText.length();
        int end = fullText.length();

        int goldColor = ContextCompat.getColor(this, R.color.login_primary);
        spannable.setSpan(new ForegroundColorSpan(goldColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvSignUp.setText(spannable);
    }

    private void setupInputFocusEffects() {
        int goldColor = ContextCompat.getColor(this, R.color.login_primary);
        int mutedColor = ContextCompat.getColor(this, R.color.login_text_secondary);

        bindFocusEffect(etUsername, tilUsername, goldColor, mutedColor);
        bindFocusEffect(etPassword, tilPassword, goldColor, mutedColor);

        etUsername.addTextChangedListener(createErrorClearingWatcher(tilUsername));
        etPassword.addTextChangedListener(createErrorClearingWatcher(tilPassword));
    }

    private void bindFocusEffect(TextInputEditText editText, TextInputLayout layout,
                                 int activeColor, int inactiveColor) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            int color = hasFocus ? activeColor : inactiveColor;
            layout.setStartIconTintList(ColorStateList.valueOf(color));
            layout.setEndIconTintList(ColorStateList.valueOf(color));
            layout.animate()
                    .scaleX(hasFocus ? 1.012f : 1f)
                    .scaleY(hasFocus ? 1.012f : 1f)
                    .setDuration(220L)
                    .setInterpolator(motion.getSilkEaseOut())
                    .start();
        });
    }

    private TextWatcher createErrorClearingWatcher(TextInputLayout layout) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (layout.getError() != null) {
                    layout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    private void setupListeners() {
        motion.bindTactilePress(0.96f, btnBackLogin, btnLogin, btnGoogleLogin, btnFacebookLogin);

        btnBackLogin.setOnClickListener(v -> finish());
        btnLogin.setOnClickListener(v -> handleLogin());

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                handleLogin();
                return true;
            }
            return false;
        });

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, R.string.msg_forgot_password_dev, Toast.LENGTH_SHORT).show()
        );

        btnGoogleLogin.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            Toast.makeText(this, R.string.msg_google_login_success, Toast.LENGTH_SHORT).show();
        });

        btnFacebookLogin.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            Toast.makeText(this, R.string.msg_facebook_login_success, Toast.LENGTH_SHORT).show();
        });

        tvSignUp.setOnClickListener(v ->
                Toast.makeText(this, R.string.msg_navigate_sign_up, Toast.LENGTH_SHORT).show()
        );
    }

    private void startMotion() {
        motion.startAmbient(
                findViewById(R.id.orbIndigo),
                findViewById(R.id.orbGold),
                findViewById(R.id.orbCyan),
                viewLogoHalo
        );
        motion.playEntrance(
                layoutLogo,
                new View[]{layoutTopBar, tvWelcome, tvSubtitle, cardLogin, layoutDivider, layoutSocial, tvSignUp},
                new View[]{cardLogin}
        );
        motion.startPeriodicShimmer(btnLogin, viewShimmerBeam, 1300L, 3600L, () -> !isLoggingIn);
    }

    private void handleLogin() {
        if (isLoggingIn) return;

        tilUsername.setError(null);
        tilPassword.setError(null);

        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean hasError = false;
        if (username.isEmpty()) {
            tilUsername.setError(getString(R.string.login_empty_error));
            hasError = true;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.login_empty_error));
            hasError = true;
        }

        if (hasError) {
            cardLogin.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            motion.shake(cardLogin);
            return;
        }

        saveRememberedUser(username);
        isLoggingIn = true;
        hideKeyboard();
        setLoginLoadingState(true);

        motion.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }, 600L);
    }

    private void setLoginLoadingState(boolean loading) {
        btnLogin.setEnabled(!loading);
        if (loading) {
            tvLoginLabel.animate()
                    .alpha(0f)
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .setDuration(180L)
                    .withEndAction(() -> {
                        tvLoginLabel.setVisibility(View.INVISIBLE);
                        progressLogin.setAlpha(0f);
                        progressLogin.setVisibility(View.VISIBLE);
                        progressLogin.animate()
                                .alpha(1f)
                                .setDuration(200L)
                                .start();
                    })
                    .start();
        } else {
            progressLogin.setVisibility(View.GONE);
            tvLoginLabel.setVisibility(View.VISIBLE);
            tvLoginLabel.setAlpha(1f);
            tvLoginLabel.setScaleX(1f);
            tvLoginLabel.setScaleY(1f);
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
