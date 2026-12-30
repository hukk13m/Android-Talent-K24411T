package com.nguyendinhhuy.talent_k24411T;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.nguyendinhhuy.talent_k24411T.ui.LuxuryMotionController;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "login_prefs";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_SAVED_USERNAME = "saved_username";
    private static final String KEY_REGISTERED_NAME = "registered_name";
    private static final String KEY_REGISTERED_ACCOUNT = "registered_account";
    private static final int COLOR_NEON_GREEN = Color.parseColor("#22E564");

    private LuxuryMotionController motion;

    private View btnBackLogin, layoutLogo, cardLogin, layoutFullName, layoutLoginOptions;
    private View btnLogin, btnGoogleLogin, btnFacebookLogin, btnAppleLogin, btnInstagramLogin;
    private ImageButton btnTogglePassword;
    private MaterialCheckBox cbRememberMe;
    private TextView tvAuthTitle, tvAuthSubtitle, tvAuthError, tvForgotPassword, tvSignUp, tvLoginLabel;
    private EditText etFullName, etUsername, etPassword;
    private CircularProgressIndicator progressLogin;

    private boolean isSignUpMode = false;
    private boolean isPasswordVisible = false;
    private boolean isSubmitting = false;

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
        setupListeners();
        applyMode(false, false);

        motion.playEntrance(
                layoutLogo,
                new View[]{
                        tvAuthTitle, tvAuthSubtitle, cardLogin,
                        findViewById(R.id.layoutDivider),
                        findViewById(R.id.layoutSocial),
                        tvSignUp
                },
                new View[]{cardLogin}
        );
    }

    private void initViews() {
        btnBackLogin = findViewById(R.id.btnBackLogin);
        layoutLogo = findViewById(R.id.layoutLogo);
        tvAuthTitle = findViewById(R.id.tvAuthTitle);
        tvAuthSubtitle = findViewById(R.id.tvAuthSubtitle);

        cardLogin = findViewById(R.id.cardLogin);
        layoutFullName = findViewById(R.id.layoutFullName);
        layoutLoginOptions = findViewById(R.id.layoutLoginOptions);
        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        tvAuthError = findViewById(R.id.tvAuthError);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin = findViewById(R.id.btnLogin);
        tvLoginLabel = findViewById(R.id.tvLoginLabel);
        progressLogin = findViewById(R.id.progressLogin);

        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        btnFacebookLogin = findViewById(R.id.btnFacebookLogin);
        btnAppleLogin = findViewById(R.id.btnAppleLogin);
        btnInstagramLogin = findViewById(R.id.btnInstagramLogin);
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

    private void setupListeners() {
        motion.bindTactilePress(0.95f, btnBackLogin, btnLogin, btnGoogleLogin, btnFacebookLogin, btnAppleLogin, btnInstagramLogin);

        btnBackLogin.setOnClickListener(v -> finish());
        btnLogin.setOnClickListener(v -> handleSubmit());

        btnTogglePassword.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            togglePasswordVisibility();
        });

        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hideError();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        etFullName.addTextChangedListener(clearErrorWatcher);
        etUsername.addTextChangedListener(clearErrorWatcher);
        etPassword.addTextChangedListener(clearErrorWatcher);

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                handleSubmit();
                return true;
            }
            return false;
        });

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, R.string.msg_forgot_password_dev, Toast.LENGTH_SHORT).show()
        );

        tvAuthSubtitle.setOnClickListener(v -> {
            if (!isSignUpMode && !isSubmitting) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                applyMode(true, true);
            }
        });

        tvSignUp.setOnClickListener(v -> {
            if (isSubmitting) return;
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            applyMode(!isSignUpMode, true);
        });

        btnGoogleLogin.setOnClickListener(v -> showSocialToast(v, R.string.msg_google_login_success));
        btnFacebookLogin.setOnClickListener(v -> showSocialToast(v, R.string.msg_facebook_login_success));
        btnAppleLogin.setOnClickListener(v -> showSocialToast(v, R.string.msg_apple_login_success));
        btnInstagramLogin.setOnClickListener(v -> showSocialToast(v, R.string.msg_instagram_login_success));
    }

    private void showSocialToast(View v, int messageRes) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    private void togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        int cursor = etPassword.getSelectionEnd();
        if (isPasswordVisible) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_eye_open);
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_eye_closed);
        }
        etPassword.setSelection(Math.max(0, cursor));
    }

    private void applyMode(boolean signUp, boolean animate) {
        isSignUpMode = signUp;
        hideError();

        if (signUp) {
            tvAuthTitle.setText(R.string.auth_signup_title);
            tvAuthSubtitle.setText(R.string.auth_signup_subtitle);
            layoutFullName.setVisibility(View.VISIBLE);
            layoutLoginOptions.setVisibility(View.GONE);
            tvLoginLabel.setText(R.string.auth_signup_btn);
            setHighlightedPrompt(tvSignUp, getString(R.string.auth_already_have_account), getString(R.string.auth_login_action));
        } else {
            tvAuthTitle.setText(R.string.auth_login_title);
            tvAuthSubtitle.setText(R.string.auth_login_subtitle);
            layoutFullName.setVisibility(View.GONE);
            layoutLoginOptions.setVisibility(View.VISIBLE);
            tvLoginLabel.setText(R.string.auth_login_btn);
            setHighlightedPrompt(tvSignUp, getString(R.string.dont_have_account), getString(R.string.auth_signup_action));
        }

        if (animate) {
            cardLogin.setAlpha(0.75f);
            cardLogin.setTranslationY(12f);
            cardLogin.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220L)
                    .setInterpolator(motion.getSilkEaseOut())
                    .start();
        }
    }

    private void setHighlightedPrompt(TextView target, String prefix, String action) {
        String fullText = prefix + " " + action.trim();
        SpannableString spannable = new SpannableString(fullText);
        int start = fullText.length() - action.trim().length();
        spannable.setSpan(new ForegroundColorSpan(COLOR_NEON_GREEN), start, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), start, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        target.setText(spannable);
    }

    private void handleSubmit() {
        if (isSubmitting) return;
        hideError();

        String fullName = etFullName.getText().toString().trim();
        String account = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (isSignUpMode && fullName.isEmpty()) {
            showError(getString(R.string.auth_name_empty_error));
            return;
        }
        if (account.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.login_empty_error));
            return;
        }
        if (isSignUpMode && password.length() < 6) {
            showError(getString(R.string.auth_password_short_error));
            return;
        }

        isSubmitting = true;
        hideKeyboard();
        setLoadingState(true);

        if (isSignUpMode) {
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                    .putString(KEY_REGISTERED_NAME, fullName)
                    .putString(KEY_REGISTERED_ACCOUNT, account)
                    .apply();

            motion.postDelayed(() -> {
                if (isFinishing() || isDestroyed()) return;
                isSubmitting = false;
                setLoadingState(false);
                Toast.makeText(this, R.string.auth_signup_success, Toast.LENGTH_SHORT).show();
                etPassword.setText("");
                applyMode(false, true);
            }, 550L);
        } else {
            saveRememberedUser(account);
            motion.postDelayed(() -> {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }, 550L);
        }
    }

    private void showError(String message) {
        tvAuthError.setText(message);
        tvAuthError.setVisibility(View.VISIBLE);
        cardLogin.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        motion.shake(cardLogin);
    }

    private void hideError() {
        if (tvAuthError.getVisibility() == View.VISIBLE) {
            tvAuthError.setVisibility(View.GONE);
        }
    }

    private void setLoadingState(boolean loading) {
        btnLogin.setEnabled(!loading);
        if (loading) {
            tvLoginLabel.setVisibility(View.INVISIBLE);
            progressLogin.setVisibility(View.VISIBLE);
        } else {
            progressLogin.setVisibility(View.GONE);
            tvLoginLabel.setVisibility(View.VISIBLE);
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
