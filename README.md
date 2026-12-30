# Login & Sign Up Customization App (Neon Green Dark UI)

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Branch:** `login-customization` (Launches directly into `LoginActivity`)

## Features
- **Minimal Neon Green Dark UI:** Matte charcoal background (`#131515`), circular dark brand emblem with neon green sync logo (`#22E564`), top-labeled flat dark inputs with neon green focus state, and high-contrast `#22E564` primary CTA button.
- **Seamless Login ↔ Sign Up Switching:** Single fluid screen supporting both **Login** (`Email or Phone`, `Password`, `Remember Me`, `Forget password`) and **Sign up** (`Your Name`, `Email or Phone`, `Password` with validation and account creation saved via `SharedPreferences`).
- **Interactive UX:** Custom eye visibility toggle (`ic_eye_open` / `ic_eye_closed`), tactile press & error shake feedback (`LuxuryMotionController`), inline loading spinner, and 4 square rounded social tiles (**Google**, **Facebook**, **Apple**, **Instagram**).
- Multi-language support (`en`, `vi`, `fr`).

## Key Files
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/LoginActivity.java`
- `app/src/main/res/layout/activity_login.xml`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/ui/LuxuryMotionController.java`