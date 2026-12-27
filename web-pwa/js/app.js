import { stringsFor } from './catalog.js';
import { clear, el, showToast } from './dom.js';
import {
  observeAuth,
  handleRedirectSignInResult,
  signInWithGoogle,
  signOutUser,
  isSuperAdminUser,
  subscribeUserData,
  subscribeMessages,
  saveOnboarding,
  updateLanguagePref,
  saveArtistProfile,
  saveRecruiterProfile,
  publishCastingCall,
  applyToCasting,
  updateApplicationStatus,
  toggleBookmark,
  publishTalentPost,
  likeTalentPost,
  startOrSendMessage,
  saveAudition,
  createBooking,
  requestAcademyEnrollment,
  submitVerification,
  submitSafetyReport,
  requestAccountDeletion,
  adminReviewVerification,
  adminResolveReport,
} from './firebase-service.js';
import {
  renderAuthView,
  renderOnboardingView,
  renderHomeView,
  renderDiscoverView,
  renderCreateView,
  renderMessagesView,
} from './views.js';
import {
  renderAcademyView,
  renderAuditionRoomView,
  renderSmartMatchingView,
  renderPhotoshootView,
  renderSafetyView,
  renderProfileView,
  renderAdminView,
} from './studio-views.js';

const appRoot = document.getElementById('app');
const installBanner = document.getElementById('install-banner');
const installBtn = document.getElementById('install-btn');
const installDismiss = document.getElementById('install-dismiss');
const offlinePill = document.getElementById('offline-pill');

let deferredInstallPrompt = null;
let unsubUserStreams = null;
let unsubMessages = null;

const VALID_ROUTES = new Set([
  'home', 'discover', 'create', 'messages', 'profile',
  'academy', 'audition', 'matching', 'photoshoot', 'safety', 'admin',
]);

function readHashRoute() {
  const raw = (window.location.hash || '#home').replace(/^#\/?/, '').toLowerCase();
  return VALID_ROUTES.has(raw) ? raw : 'home';
}

const state = {
  authReady: false,
  user: null,
  isAdmin: false,
  authLoading: false,
  authError: null,
  language: localStorage.getItem('castivo_lang') || 'EN',
  route: readHashRoute(),
  discoverTab: 'castings',
  createMode: null,
  searchQuery: '',
  accountLoaded: false,
  account: null,
  artistProfile: null,
  recruiterProfile: null,
  publicArtists: [],
  castingCalls: [],
  myApplications: [],
  recruiterApplications: [],
  bookmarks: [],
  auditions: [],
  talentPosts: [],
  conversations: [],
  activeConversationId: null,
  activeMessages: [],
  bookings: [],
  enrollment: null,
  myVerifications: [],
  myReports: [],
  adminUsers: [],
  adminVerifications: [],
  adminReports: [],
  matchBrief: '',
  matchResults: [],
};

// ─── PWA Service Worker & Install-to-Home-Screen ───
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js', { scope: './' })
      .catch((err) => console.warn('Service worker registration skipped:', err?.message));
  });
}

window.addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  deferredInstallPrompt = e;
  if (!sessionStorage.getItem('castivo_install_dismissed')) {
    installBanner?.classList.remove('hidden');
  }
  render();
});

window.addEventListener('appinstalled', () => {
  deferredInstallPrompt = null;
  installBanner?.classList.add('hidden');
  showToast('CASTIVO installed on your home screen!');
});

installBtn?.addEventListener('click', () => ctx.promptInstall());
installDismiss?.addEventListener('click', () => {
  sessionStorage.setItem('castivo_install_dismissed', '1');
  installBanner?.classList.add('hidden');
});

function updateOnlineStatus() {
  offlinePill?.classList.toggle('hidden', navigator.onLine);
}
window.addEventListener('online', updateOnlineStatus);
window.addEventListener('offline', updateOnlineStatus);
updateOnlineStatus();

window.addEventListener('hashchange', () => {
  state.route = readHashRoute();
  render();
});

// ─── App Actions Context ───
const ctx = {
  state,
  toast: showToast,
  render,
  canInstall: () => Boolean(deferredInstallPrompt),
  promptInstall: async () => {
    if (!deferredInstallPrompt) return;
    deferredInstallPrompt.prompt();
    const res = await deferredInstallPrompt.userChoice;
    if (res?.outcome === 'accepted') installBanner?.classList.add('hidden');
    deferredInstallPrompt = null;
    render();
  },
  shareApp: async () => {
    const shareUrl = window.location.origin + window.location.pathname;
    if (navigator.share) {
      try {
        await navigator.share({
          title: 'CASTIVO — India\'s Talent & Casting Platform',
          text: 'Your Talent. Your Stage. Your Opportunity. Open Castivo directly in your browser!',
          url: shareUrl,
        });
        return;
      } catch { /* cancelled */ }
    }
    try {
      await navigator.clipboard.writeText(shareUrl);
      showToast('Castivo web link copied to clipboard!');
    } catch {
      showToast(shareUrl);
    }
  },
  navigate: (route) => {
    const target = VALID_ROUTES.has(route) ? route : 'home';
    state.route = target;
    window.location.hash = `#${target}`;
    window.scrollTo({ top: 0, behavior: 'instant' });
    render();
  },
  setLanguage: async (lang) => {
    state.language = lang;
    localStorage.setItem('castivo_lang', lang);
    document.documentElement.lang = lang.toLowerCase();
    render();
    try {
      await updateLanguagePref(lang);
    } catch { /* non-blocking */ }
  },
  signIn: async () => {
    state.authError = null;
    state.authLoading = true;
    render();
    const res = await signInWithGoogle();
    state.authLoading = false;
    if (!res.ok && !res.cancelled) state.authError = res.message;
    render();
  },
  signOut: async () => {
    await signOutUser();
    showToast('Signed out of Castivo.');
  },
  completeOnboarding: async (payload) => {
    try {
      await saveOnboarding(payload);
      showToast('Welcome to CASTIVO!');
      ctx.navigate('home');
    } catch (e) { showToast(e.message || 'Could not save details.'); }
  },
  saveArtistProfile: async (profile) => {
    try {
      await saveArtistProfile(profile, state.account?.castivoId);
      showToast('Artist portfolio saved.');
    } catch (e) { showToast(e.message || 'Save failed.'); }
  },
  saveRecruiterProfile: async (profile) => {
    try {
      await saveRecruiterProfile(profile);
      showToast('Recruiter profile saved.');
    } catch (e) { showToast(e.message || 'Save failed.'); }
  },
  publishCasting: async (call) => {
    try {
      await publishCastingCall(call);
      showToast('Casting call published live!');
      state.discoverTab = 'castings';
      ctx.navigate('discover');
    } catch (e) { showToast(e.message || 'Could not publish casting call.'); }
  },
  applyToCasting: async (call, note, link) => {
    try {
      await applyToCasting(
        call,
        state.account?.fullName || state.user?.displayName || 'Castivo Artist',
        state.account?.castivoId || '',
        note,
        link
      );
      showToast(`Applied to ${call.roleName}!`);
    } catch (e) { showToast(e.message || 'Application failed.'); }
  },
  toggleBookmark: async (call, isSaved) => {
    try {
      await toggleBookmark(call, isSaved);
      showToast(isSaved ? 'Removed from saved.' : 'Casting call saved.');
    } catch (e) { showToast(e.message || 'Bookmark failed.'); }
  },
  publishPost: async (type, title, caption, mediaLabel) => {
    try {
      await publishTalentPost(
        state.account?.fullName || state.user?.displayName || 'Castivo Artist',
        state.artistProfile?.category || 'Artist',
        type, title, caption, mediaLabel
      );
      showToast('Shared to Talent Feed!');
      state.discoverTab = 'feed';
      ctx.navigate('discover');
    } catch (e) { showToast(e.message || 'Could not publish post.'); }
  },
  likePost: async (postId) => {
    try { await likeTalentPost(postId); }
    catch (e) { showToast(e.message || 'Could not like post.'); }
  },
  openConversation: (convoId) => {
    state.activeConversationId = convoId;
    if (unsubMessages) { unsubMessages(); unsubMessages = null; }
    if (state.user && convoId) {
      unsubMessages = subscribeMessages(
        state.user.uid, convoId,
        (msgs) => { state.activeMessages = msgs; render(); },
        (err) => console.warn('Messages stream:', err?.message)
      );
    }
    ctx.navigate('messages');
  },
  closeConversation: () => {
    state.activeConversationId = null;
    state.activeMessages = [];
    if (unsubMessages) { unsubMessages(); unsubMessages = null; }
    render();
  },
  startChat: async (peerId, peerTitle, text) => {
    try {
      const cid = await startOrSendMessage(peerId, peerTitle, state.account?.fullName || state.user?.displayName || 'Member', text);
      ctx.openConversation(cid);
    } catch (e) { showToast(e.message || 'Could not open chat.'); }
  },
  sendMessage: async (peerId, peerTitle, text) => {
    try {
      await startOrSendMessage(peerId, peerTitle, state.account?.fullName || state.user?.displayName || 'Member', text);
    } catch (e) { showToast(e.message || 'Message failed.'); }
  },
  saveAudition: async (data) => {
    try { await saveAudition(data); showToast('Audition saved privately.'); }
    catch (e) { showToast(e.message || 'Save failed.'); }
  },
  createBooking: async (data) => {
    try {
      await createBooking(state.account?.fullName || state.user?.displayName || 'Member', data);
      showToast('Studio booking inquiry sent.');
    } catch (e) { showToast(e.message || 'Booking failed.'); }
  },
  requestEnrollment: async (orderRef) => {
    try {
      await requestAcademyEnrollment(orderRef);
      showToast('Enrollment request submitted.');
    } catch (e) { showToast(e.message || 'Request failed.'); }
  },
  updateAppStatus: async (appId, status) => {
    try { await updateApplicationStatus(appId, status); showToast(`Status updated to ${status}.`); }
    catch (e) { showToast(e.message || 'Update failed.'); }
  },
  submitVerification: async (data) => {
    try {
      await submitVerification(state.account?.fullName || state.user?.displayName || 'Member', data);
      showToast('Verification request submitted.');
    } catch (e) { showToast(e.message || 'Submit failed.'); }
  },
  reportEntity: async (targetType, targetId, reason, details = 'Submitted via Castivo Web PWA') => {
    try {
      await submitSafetyReport(targetType, targetId, reason, details);
      showToast('Safety report submitted.');
    } catch (e) { showToast(e.message || 'Report failed.'); }
  },
  requestDeletion: async () => {
    try { await requestAccountDeletion(); showToast('Account deletion request recorded.'); }
    catch (e) { showToast(e.message || 'Request failed.'); }
  },
  adminReview: async (reqId, uid, approve) => {
    try { await adminReviewVerification(reqId, uid, approve); showToast(approve ? 'Approved.' : 'Rejected.'); }
    catch (e) { showToast(e.message || 'Action failed.'); }
  },
  adminResolve: async (repId, status) => {
    try { await adminResolveReport(repId, status); showToast(`Marked ${status}.`); }
    catch (e) { showToast(e.message || 'Action failed.'); }
  },
  runLocalMatch: (brief, targetMode) => {
    state.matchBrief = brief;
    const tokens = String(brief || '').toLowerCase().split(/[^a-z0-9]+/).filter((t) => t.length >= 2);
    if (!tokens.length) { showToast('Enter keywords like role, city, language, or skill.'); return; }

    const items = targetMode === 'talent'
      ? state.publicArtists.map((a) => {
        const hay = [a.displayName, a.category, a.city, a.state, a.headline, a.bio, ...(a.languages || []), ...(a.skills || [])].join(' ').toLowerCase();
        const matched = tokens.filter((t) => hay.includes(t));
        return {
          title: a.displayName,
          subtitle: `${a.category} • ${a.city}, ${a.state}`,
          score: Math.min(98, Math.round((matched.length / tokens.length) * 100)),
          reasons: matched.length ? matched.map((m) => `Matched: ${m}`) : ['Profile available'],
        };
      })
      : state.castingCalls.map((c) => {
        const hay = [c.projectName, c.roleName, c.category, c.locationCity, c.locationState, c.roleDescription, ...(c.languages || []), ...(c.requiredSkills || [])].join(' ').toLowerCase();
        const matched = tokens.filter((t) => hay.includes(t));
        return {
          title: `${c.roleName} — ${c.projectName}`,
          subtitle: `${c.category} • ${c.locationCity || 'India'}`,
          score: Math.min(98, Math.round((matched.length / tokens.length) * 100)),
          reasons: matched.length ? matched.map((m) => `Matched: ${m}`) : ['Open casting'],
        };
      });

    state.matchResults = items.filter((i) => i.score > 0).sort((a, b) => b.score - a.score).slice(0, 12);
    if (!state.matchResults.length) showToast('No matching live records found for those keywords.');
    render();
  },
};

function renderShell(contentNode) {
  const s = stringsFor(state.language);
  const tabs = [
    { id: 'home', label: s.navHome, icon: '⌂' },
    { id: 'discover', label: s.navDiscover, icon: '◎' },
    { id: 'create', label: s.navCreate, icon: '⊕' },
    { id: 'messages', label: s.navMessages, icon: '✉' },
    { id: 'profile', label: s.navProfile, icon: '◯' },
  ];
  const activeTab = ['academy', 'audition', 'matching', 'photoshoot'].includes(state.route)
    ? 'home'
    : (['safety', 'admin'].includes(state.route) ? 'profile' : state.route);

  const rail = el('aside', { className: 'side-rail', 'aria-label': 'Primary Navigation' },
    el('button', { type: 'button', className: 'rail-brand', onClick: () => ctx.navigate('home') },
      el('img', { src: './assets/castivo-emblem.png', alt: 'CASTIVO', className: 'brand-emblem' }),
      el('span', { className: 'brand-word gold-text' }, 'CASTIVO'),
    ),
    tabs.map((t) =>
      el('button', {
        type: 'button',
        className: `rail-item${activeTab === t.id ? ' active' : ''}`,
        onClick: () => ctx.navigate(t.id),
      }, el('span', {}, t.icon), t.label)
    ),
    el('div', { className: 'rail-footer' },
      el('div', {}, s.tagline),
      ctx.canInstall()
        ? el('button', { type: 'button', className: 'btn btn-outline btn-sm btn-full', style: 'margin-top:10px;', onClick: ctx.promptInstall }, '📲 Install App')
        : null,
    ),
  );

  const bottomNav = el('nav', { className: 'bottom-nav', 'aria-label': 'Bottom Navigation' },
    tabs.map((t) =>
      el('button', {
        type: 'button',
        className: `nav-item${activeTab === t.id ? ' active' : ''}`,
        onClick: () => ctx.navigate(t.id),
      }, el('span', { className: 'nav-icon' }, t.icon), t.label)
    )
  );

  return el('div', { className: 'shell' },
    rail,
    el('main', { className: 'main-scroll' }, contentNode),
    bottomNav,
  );
}

function render() {
  if (!appRoot) return;
  clear(appRoot);

  if (!state.authReady) {
    appRoot.appendChild(
      el('div', { className: 'boot-screen' },
        el('img', { src: './assets/castivo-logo.png', alt: 'CASTIVO', className: 'boot-logo' }),
        el('p', { className: 'boot-tagline' }, 'YOUR TALENT. YOUR STAGE. YOUR OPPORTUNITY.'),
        el('div', { className: 'gold-spinner' }),
      )
    );
    return;
  }

  if (!state.user) {
    appRoot.appendChild(renderAuthView(ctx));
    return;
  }

  if (state.accountLoaded && (!state.account || !state.account.onboardingComplete)) {
    appRoot.appendChild(renderOnboardingView(ctx));
    return;
  }

  let screen;
  switch (state.route) {
    case 'discover': screen = renderDiscoverView(ctx); break;
    case 'create': screen = renderCreateView(ctx); break;
    case 'messages': screen = renderMessagesView(ctx); break;
    case 'profile': screen = renderProfileView(ctx); break;
    case 'academy': screen = renderAcademyView(ctx); break;
    case 'audition': screen = renderAuditionRoomView(ctx); break;
    case 'matching': screen = renderSmartMatchingView(ctx); break;
    case 'photoshoot': screen = renderPhotoshootView(ctx); break;
    case 'safety': screen = renderSafetyView(ctx); break;
    case 'admin': screen = renderAdminView(ctx); break;
    default: screen = renderHomeView(ctx); break;
  }

  appRoot.appendChild(renderShell(screen));
}

// ─── Bootstrap Firebase Auth & Streams ───
handleRedirectSignInResult();

observeAuth((user) => {
  if (unsubUserStreams) { unsubUserStreams(); unsubUserStreams = null; }
  if (unsubMessages) { unsubMessages(); unsubMessages = null; }

  state.authReady = true;
  state.user = user;
  state.isAdmin = isSuperAdminUser(user);
  state.accountLoaded = false;
  state.account = null;
  state.activeConversationId = null;
  state.activeMessages = [];

  if (user) {
    unsubUserStreams = subscribeUserData(
      user.uid,
      {
        onAccount: (d) => { state.account = d; state.accountLoaded = true; render(); },
        onArtistProfile: (d) => { state.artistProfile = d; render(); },
        onRecruiterProfile: (d) => { state.recruiterProfile = d; render(); },
        onEnrollment: (d) => { state.enrollment = d; render(); },
        onPublicArtists: (d) => { state.publicArtists = d; render(); },
        onCastingCalls: (d) => { state.castingCalls = d; render(); },
        onMyApplications: (d) => { state.myApplications = d; render(); },
        onRecruiterApplications: (d) => { state.recruiterApplications = d; render(); },
        onBookmarks: (d) => { state.bookmarks = d; render(); },
        onAuditions: (d) => { state.auditions = d; render(); },
        onTalentPosts: (d) => { state.talentPosts = d; render(); },
        onConversations: (d) => { state.conversations = d; render(); },
        onBookings: (d) => { state.bookings = d; render(); },
        onMyVerifications: (d) => { state.myVerifications = d; render(); },
        onMyReports: (d) => { state.myReports = d; render(); },
        onAdminUsers: (d) => { state.adminUsers = d; render(); },
        onAdminVerifications: (d) => { state.adminVerifications = d; render(); },
        onAdminReports: (d) => { state.adminReports = d; render(); },
        onError: () => { state.accountLoaded = true; render(); },
      },
      state.isAdmin
    );
  }
  render();
});
