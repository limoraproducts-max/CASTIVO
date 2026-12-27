/**
 * CASTIVO Web PWA — Shared Firebase Configuration
 * Reuses the EXACT same Firebase project & named Firestore database as the Android app.
 *
 * ONE-TIME SETUP BEFORE PUBLIC LAUNCH (see DEPLOY.md):
 * 1. Open Firebase Console -> Project "gen-lang-client-0963779084" -> Project Settings -> Your apps.
 * 2. Click "Add app" -> Web (</>) -> name it "Castivo Web PWA".
 * 3. Copy the generated Web apiKey & appId below if your Android API key has platform restrictions.
 * 4. Add your public HTTPS domain (e.g. your-app.web.app or your-app.netlify.app) under
 *    Firebase Console -> Authentication -> Settings -> Authorized domains.
 */
export const FIREBASE_CONFIG = {
  apiKey: "AIzaSyAb6HbX_aGx1QD-muTgzF-W4c05VoeSg80",
  authDomain: "gen-lang-client-0963779084.firebaseapp.com",
  projectId: "gen-lang-client-0963779084",
  storageBucket: "gen-lang-client-0963779084.firebasestorage.app",
  messagingSenderId: "60374100425",
  // Replace with your Web App ID from Firebase Console -> Add App -> Web (optional for Firestore/Auth)
  appId: "",
};

// Same named Firestore database used by the Android app (must match firestore.rules deployment)
export const FIRESTORE_DATABASE_ID = "ai-studio-android-castivo-35fe7f8e-9078-4ea4-8b5c-f521f7a8defe";

// ReCAPTCHA v3 site key provisioned for Castivo (enable in App Check once your web domain is added)
export const RECAPTCHA_SITE_KEY = "6LfVB1IuAAAAAFpg7dRPeB-rGZ0LxYWPpAkhXCAh";

// Super Admin owner account (server-enforced inside firestore.rules)
export const SUPER_ADMIN_EMAIL = "ankitamandal2225@gmail.com";
