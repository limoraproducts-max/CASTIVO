# CASTIVO Web PWA — Free HTTPS Deployment Guide

Your Android project is **100% untouched**. The complete Progressive Web App (PWA) lives inside the **`web-pwa/`** folder and connects directly to the **exact same Firebase project and Firestore database**:

- **Firebase Project ID:** `gen-lang-client-0963779084`
- **Firestore Database ID:** `ai-studio-android-castivo-35fe7f8e-9078-4ea4-8b5c-f521f7a8defe`
- **Super Admin Owner:** `ankitamandal2225@gmail.com`

---

## Step 1: One-Time Firebase Web Setup (Required Before Public Login)

1. Go to **Firebase Console** → select project **`gen-lang-client-0963779084`**.
2. Open **Project settings** → **General** → **Your apps** → click **Add app** → **Web (`</>`)**.
   - Name it **`Castivo Web PWA`**.
   - Open `web-pwa/js/firebase-config.js` and paste the generated **`appId`** (and update **`apiKey`** if Firebase gives you a separate web key).
3. Open **Authentication** → **Settings** → **Authorized domains** → click **Add domain** and add your public hosting domain (after Step 2, e.g., `gen-lang-client-0963779084.web.app`, `castivo.netlify.app`, or `castivo.vercel.app`).
4. Confirm **Authentication** → **Sign-in method** → **Google** is **Enabled** (it already is for your Android app).

---

## Step 2: Choose a Free HTTPS Host (Pick Any One)

All options below include **free SSL/HTTPS**, custom domain support, and **zero Play Store fees**.

### Option A: Firebase Hosting (Recommended — Same Google Account)
Already pre-configured with `web-pwa/firebase.json` and `web-pwa/.firebaserc`.

```bash
npm install -g firebase-tools
firebase login
cd web-pwa
firebase deploy --only hosting
```

Your live HTTPS public URL will be:
- `https://gen-lang-client-0963779084.web.app`
- `https://gen-lang-client-0963779084.firebaseapp.com`

> Bonus: Both domains are usually pre-authorized in Firebase Auth automatically!

---

### Option B: Netlify Drop (Easiest — No Terminal Required)
Already pre-configured with `web-pwa/netlify.toml` and `web-pwa/_headers`.

1. Export/download your project and open the `web-pwa` folder.
2. Go to **https://app.netlify.com/drop** and sign in (free).
3. Drag and drop the **`web-pwa`** folder onto the page.
4. Copy your free `https://*.netlify.app` URL and add that domain to **Firebase Console → Authentication → Settings → Authorized domains**.

---

### Option C: Vercel (Free & Fast Global CDN)
Already pre-configured with `web-pwa/vercel.json`.

```bash
npm install -g vercel
cd web-pwa
vercel --prod
```

Add the generated `https://*.vercel.app` domain to **Firebase Auth → Authorized domains**.

---

### Option D: Cloudflare Pages (Free Unlimited Bandwidth)
Already pre-configured with `web-pwa/_headers`.

1. Push the repo to GitHub.
2. Open **Cloudflare Dashboard → Workers & Pages → Create → Pages → Connect to Git**.
3. Set **Root directory** to `web-pwa` and leave Build command empty (zero-build static ES-modules).
4. Add your `https://*.pages.dev` domain to **Firebase Auth → Authorized domains**.

---

## Step 3: Installing CASTIVO on Android Chrome (No APK Needed)

1. Open your public `https://` Castivo URL in **Google Chrome** on Android.
2. Tap the golden **"Add CASTIVO to Home Screen"** banner (or tap **⋮ Menu → Add to Home screen / Install app**).
3. CASTIVO appears directly on the phone's home screen with your golden **C** emblem icon and opens full-screen like a native app (no browser address bar).

---

## Feature Notes
- **Real-time shared backend:** Users, portfolios, casting calls, applications, auditions, talent posts, chat messages, studio bookings, Academy enrollment requests, verification requests, and safety reports sync live between **Android App** and **Web PWA**.
- **Payments:** Acting Academy enrollment (`₹50 / 30 days`) records a `PENDING_PAYMENT` order reference strictly per `firestore.rules` (payment activation is verified server/admin-side).
- **AI Matching:** The Web PWA runs transparent local skill/language/city compatibility matching against live Firestore data. Full Gemini cloud AI Logic remains active inside the Android app.
