# Login Customization App (Luxury Obsidian & Gold)

- **Student:** Nguyễn Đình Huy (`K244111403`)
- **Branch:** `login-customization` (Launches directly into `LoginActivity`)

## Features
- Custom Luxury Obsidian Midnight & Champagne Gold glassmorphism UI (`activity_login.xml`) with floating aurora orbs, breathing golden logo halo, frosted glass card with luminous top hairline, and metallic gold shimmer CTA button.
- Shared `ui/LuxuryMotionController.java` lifecycle-aware animation module (ambient float, halo pulse, tactile spring press, staggered entrance, periodic shimmer sweep, validation error shake).
- Interactive form UX: dynamic focus tinting & scaling, clear-text username field, password visibility toggle, Remember Me persistence via `SharedPreferences`, inline progress loader, and social login pills (Google / Facebook).
- Multi-language support (`en`, `vi`, `fr`).

## Key Files
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/LoginActivity.java`
- `app/src/main/java/com/nguyendinhhuy/talent_k24411T/ui/LuxuryMotionController.java`
- `app/src/main/res/layout/activity_login.xml`