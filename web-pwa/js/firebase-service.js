import { initializeApp } from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js';
import {
  getAuth,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signInWithRedirect,
  getRedirectResult,
  signOut,
} from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js';
import {
  getFirestore,
  collection,
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  addDoc,
  query,
  where,
  onSnapshot,
  serverTimestamp,
  increment,
} from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js';
import { FIREBASE_CONFIG, FIRESTORE_DATABASE_ID, SUPER_ADMIN_EMAIL } from './firebase-config.js';

const app = initializeApp(FIREBASE_CONFIG);
export const auth = getAuth(app);
export const db = getFirestore(app, FIRESTORE_DATABASE_ID);

const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: 'select_account' });

export function isSuperAdminUser(user) {
  return Boolean(
    user &&
    user.emailVerified === true &&
    String(user.email || '').toLowerCase() === SUPER_ADMIN_EMAIL.toLowerCase()
  );
}

export function generateCastivoId(uid) {
  let hash = 0;
  for (let i = 0; i < uid.length; i++) {
    hash = ((hash << 5) - hash) + uid.charCodeAt(i);
    hash |= 0;
  }
  return `CST-${String(Math.abs(hash)).padStart(6, '0').slice(0, 6)}`;
}

export function observeAuth(callback) {
  return onAuthStateChanged(auth, callback);
}

export async function handleRedirectSignInResult() {
  try {
    await getRedirectResult(auth);
  } catch (err) {
    console.warn('Redirect sign-in note:', err?.code || err?.message);
  }
}

export async function signInWithGoogle() {
  try {
    await signInWithPopup(auth, googleProvider);
    return { ok: true };
  } catch (err) {
    const code = err?.code || '';
    // Mobile Chrome / in-app browsers sometimes block popups — gracefully fall back to redirect
    if (code === 'auth/popup-blocked' || code === 'auth/operation-not-supported-in-this-environment') {
      await signInWithRedirect(auth, googleProvider);
      return { ok: true, redirecting: true };
    }
    if (code === 'auth/popup-closed-by-user' || code === 'auth/cancelled-popup-request') {
      return { ok: false, cancelled: true };
    }
    if (code === 'auth/unauthorized-domain') {
      return {
        ok: false,
        message: 'This domain is not yet authorized in Firebase Auth. Add it under Firebase Console → Authentication → Settings → Authorized domains (see DEPLOY.md).',
      };
    }
    return { ok: false, message: err?.message || 'Google Sign-In failed. Please try again.' };
  }
}

export async function signOutUser() {
  await signOut(auth);
}

function requireUid() {
  const uid = auth.currentUser?.uid;
  if (!uid) throw new Error('Please sign in with Google first.');
  return uid;
}

function safeStr(val, maxLen) {
  return String(val ?? '').trim().slice(0, maxLen);
}

function safeInt(val, min, max) {
  const n = Math.round(Number(val) || 0);
  return Math.max(min, Math.min(max, n));
}

function splitTags(raw, maxItems = 15) {
  if (Array.isArray(raw)) {
    return raw.map((s) => safeStr(s, 40)).filter(Boolean).slice(0, maxItems);
  }
  return String(raw ?? '')
    .split(',')
    .map((s) => s.trim().slice(0, 40))
    .filter(Boolean)
    .slice(0, maxItems);
}

function sortByTimestampDesc(list, field = 'createdAt') {
  return [...list].sort((a, b) => {
    const ta = a[field]?.toMillis ? a[field].toMillis() : 0;
    const tb = b[field]?.toMillis ? b[field].toMillis() : 0;
    return tb - ta;
  });
}

function sortByTimestampAsc(list, field = 'createdAt') {
  return [...list].sort((a, b) => {
    const ta = a[field]?.toMillis ? a[field].toMillis() : 0;
    const tb = b[field]?.toMillis ? b[field].toMillis() : 0;
    return ta - tb;
  });
}

// ─── Real-Time Firestore Listeners (identical schema to Android app) ───
export function listenDoc(path, id, onData, onError) {
  return onSnapshot(
    doc(db, path, id),
    (snap) => onData(snap.exists() ? { id: snap.id, ...snap.data() } : null),
    (err) => onError?.(err)
  );
}

export function listenQuery(q, onData, onError, sorter = null) {
  return onSnapshot(
    q,
    (snap) => {
      const items = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      onData(sorter ? sorter(items) : items);
    },
    (err) => onError?.(err)
  );
}

export function subscribeUserData(uid, handlers, isAdmin = false) {
  const unsubs = [];
  const errLog = (label) => (err) => {
    console.warn(`Firestore stream [${label}]:`, err?.code || err?.message);
    handlers.onError?.(label, err);
  };

  unsubs.push(listenDoc('users', uid, handlers.onAccount, errLog('users')));
  unsubs.push(listenDoc('artistProfiles', uid, handlers.onArtistProfile, errLog('artistProfile')));
  unsubs.push(listenDoc('recruiterProfiles', uid, handlers.onRecruiterProfile, errLog('recruiterProfile')));
  unsubs.push(listenDoc('enrollments', uid, handlers.onEnrollment, errLog('enrollment')));

  unsubs.push(listenQuery(
    query(collection(db, 'artistProfiles'), where('publicProfile', '==', true)),
    handlers.onPublicArtists, errLog('publicArtists'), (l) => sortByTimestampDesc(l, 'updatedAt')
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'castingCalls'), where('status', '==', 'OPEN')),
    handlers.onCastingCalls, errLog('castingCalls'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'applications'), where('applicantId', '==', uid)),
    handlers.onMyApplications, errLog('myApplications'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'applications'), where('recruiterId', '==', uid)),
    handlers.onRecruiterApplications, errLog('recruiterApplications'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    collection(db, 'bookmarks', uid, 'items'),
    handlers.onBookmarks, errLog('bookmarks'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'auditions'), where('userId', '==', uid)),
    handlers.onAuditions, errLog('auditions'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'talentPosts'), where('likeCount', '>=', 0)),
    handlers.onTalentPosts, errLog('talentPosts'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'conversations'), where('participantIds', 'array-contains', uid)),
    handlers.onConversations, errLog('conversations'), (l) => sortByTimestampDesc(l, 'updatedAt')
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'bookings'), where('clientId', '==', uid)),
    handlers.onBookings, errLog('bookings'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'verificationRequests'), where('userId', '==', uid)),
    handlers.onMyVerifications, errLog('myVerifications'), sortByTimestampDesc
  ));
  unsubs.push(listenQuery(
    query(collection(db, 'reports'), where('reporterId', '==', uid)),
    handlers.onMyReports, errLog('myReports'), sortByTimestampDesc
  ));

  if (isAdmin) {
    unsubs.push(listenQuery(collection(db, 'users'), handlers.onAdminUsers, errLog('adminUsers')));
    unsubs.push(listenQuery(collection(db, 'verificationRequests'), handlers.onAdminVerifications, errLog('adminVerifications')));
    unsubs.push(listenQuery(collection(db, 'reports'), handlers.onAdminReports, errLog('adminReports')));
  }

  return () => unsubs.forEach((fn) => fn());
}

export function subscribeMessages(uid, conversationId, onMessages, onError) {
  return listenQuery(
    query(collection(db, 'conversations', conversationId, 'messages'), where('participantIds', 'array-contains', uid)),
    onMessages,
    onError,
    sortByTimestampAsc
  );
}

// ─── Write Operations (strictly aligned to firestore.rules whitelists) ───
export async function saveOnboarding(data) {
  const uid = requireUid();
  const ref = doc(db, 'users', uid);
  const existing = await getDoc(ref);
  const safeRole = data.role === 'RECRUITER' ? 'RECRUITER' : 'TALENT';
  const safeLang = ['EN', 'HI', 'BN'].includes(data.preferredLanguage) ? data.preferredLanguage : 'EN';
  const baseFields = {
    fullName: safeStr(data.fullName, 100) || 'Castivo Member',
    phone: safeStr(data.phone, 20),
    role: safeRole,
    preferredLanguage: safeLang,
    state: safeStr(data.state, 80),
    district: safeStr(data.district, 80),
    city: safeStr(data.city, 80),
    onboardingComplete: true,
    termsAccepted: Boolean(data.termsAccepted),
    minorAccount: Boolean(data.minorAccount),
    guardianConsent: Boolean(data.guardianConsent),
    updatedAt: serverTimestamp(),
  };

  if (!existing.exists()) {
    await setDoc(ref, {
      userId: uid,
      castivoId: generateCastivoId(uid),
      email: safeStr(auth.currentUser?.email, 160),
      membershipTier: 'FREE',
      accountStatus: 'ACTIVE',
      createdAt: serverTimestamp(),
      ...baseFields,
    });
  } else {
    await updateDoc(ref, baseFields);
  }
}

export async function updateLanguagePref(langCode) {
  const uid = auth.currentUser?.uid;
  if (!uid) return;
  const safeLang = ['EN', 'HI', 'BN'].includes(langCode) ? langCode : 'EN';
  const ref = doc(db, 'users', uid);
  const snap = await getDoc(ref);
  if (snap.exists()) {
    await updateDoc(ref, { preferredLanguage: safeLang, updatedAt: serverTimestamp() });
  }
}

export async function requestAccountDeletion() {
  const uid = requireUid();
  await updateDoc(doc(db, 'users', uid), {
    accountStatus: 'DELETION_REQUESTED',
    updatedAt: serverTimestamp(),
  });
}

function computeCompleteness(p) {
  let score = 0;
  if (p.displayName) score += 15;
  if (p.headline) score += 10;
  if (p.category) score += 10;
  if (p.city && p.state) score += 10;
  if (p.languages?.length) score += 10;
  if (p.skills?.length) score += 10;
  if (p.bio) score += 15;
  if (p.previousProjects || p.education) score += 10;
  if (p.introVideoLink) score += 10;
  return Math.min(100, score);
}

export async function saveArtistProfile(profile, fallbackCastivoId) {
  const uid = requireUid();
  const ref = doc(db, 'artistProfiles', uid);
  const existing = await getDoc(ref);
  const languages = splitTags(profile.languages, 10);
  const skills = splitTags(profile.skills, 20);
  const payload = {
    displayName: safeStr(profile.displayName, 100) || 'Castivo Artist',
    headline: safeStr(profile.headline, 160),
    category: safeStr(profile.category, 60) || 'Actor',
    ageRange: safeStr(profile.ageRange, 30),
    heightCm: safeInt(profile.heightCm, 0, 260),
    gender: safeStr(profile.gender, 40),
    city: safeStr(profile.city, 80) || 'Mumbai',
    state: safeStr(profile.state, 80) || 'Maharashtra',
    languages,
    experienceYears: safeInt(profile.experienceYears, 0, 80),
    skills,
    specialTalents: safeStr(profile.specialTalents, 300),
    availability: safeStr(profile.availability, 60) || 'Available',
    preferredLocations: safeStr(profile.preferredLocations, 160),
    previousProjects: safeStr(profile.previousProjects, 500),
    education: safeStr(profile.education, 300),
    bio: safeStr(profile.bio, 600),
    introVideoLink: safeStr(profile.introVideoLink, 300),
    publicProfile: Boolean(profile.publicProfile),
    hideSensitiveInfo: Boolean(profile.hideSensitiveInfo),
    minorAccount: Boolean(profile.minorAccount),
    updatedAt: serverTimestamp(),
  };
  payload.profileCompleteness = computeCompleteness(payload);

  if (!existing.exists()) {
    await setDoc(ref, {
      userId: uid,
      castivoId: safeStr(fallbackCastivoId, 32) || generateCastivoId(uid),
      verifiedBadge: false,
      createdAt: serverTimestamp(),
      ...payload,
    });
  } else {
    await updateDoc(ref, payload);
  }
}

export async function saveRecruiterProfile(profile) {
  const uid = requireUid();
  const ref = doc(db, 'recruiterProfiles', uid);
  const existing = await getDoc(ref);
  const payload = {
    companyName: safeStr(profile.companyName, 120) || 'Independent Casting',
    category: safeStr(profile.category, 60) || 'Casting Director',
    city: safeStr(profile.city, 80) || 'Mumbai',
    state: safeStr(profile.state, 80) || 'Maharashtra',
    website: safeStr(profile.website, 200),
    about: safeStr(profile.about, 600),
    updatedAt: serverTimestamp(),
  };
  if (!existing.exists()) {
    await setDoc(ref, {
      userId: uid,
      verifiedBadge: false,
      createdAt: serverTimestamp(),
      ...payload,
    });
  } else {
    await updateDoc(ref, payload);
  }
}

export async function publishCastingCall(call) {
  const uid = requireUid();
  const projectName = safeStr(call.projectName, 140);
  const roleName = safeStr(call.roleName, 100);
  const roleDescription = safeStr(call.roleDescription, 1500);
  if (projectName.length < 2) throw new Error('Project name must be at least 2 characters.');
  if (roleName.length < 2) throw new Error('Role name must be at least 2 characters.');
  if (roleDescription.length < 5) throw new Error('Role description must be at least 5 characters.');

  await addDoc(collection(db, 'castingCalls'), {
    recruiterId: uid,
    projectName,
    productionCompany: safeStr(call.productionCompany, 120) || 'Independent Production',
    roleName,
    roleDescription,
    category: safeStr(call.category, 60) || 'Film Casting',
    requiredSkills: splitTags(call.requiredSkills, 15),
    ageRange: safeStr(call.ageRange, 40),
    genderRequirement: safeStr(call.genderRequirement, 40) || 'Any',
    languages: splitTags(call.languages, 10),
    locationCity: safeStr(call.locationCity, 80) || 'Mumbai',
    locationState: safeStr(call.locationState, 80) || 'Maharashtra',
    compensationText: safeStr(call.compensationText, 100),
    paidType: ['PAID', 'UNPAID', 'REVENUE_SHARE'].includes(call.paidType) ? call.paidType : 'PAID',
    experienceLevel: safeStr(call.experienceLevel, 60) || 'Fresher Friendly',
    auditionType: ['SELF_TAPE', 'IN_PERSON', 'ONLINE_LIVE'].includes(call.auditionType) ? call.auditionType : 'SELF_TAPE',
    deadlineText: safeStr(call.deadlineText, 60),
    shootingSchedule: safeStr(call.shootingSchedule, 160),
    contactInstructions: safeStr(call.contactInstructions, 300),
    scriptSnippet: safeStr(call.scriptSnippet, 1000),
    fresherFriendly: Boolean(call.fresherFriendly),
    recruiterVerified: false,
    status: 'OPEN',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function applyToCasting(call, applicantName, applicantCastivoId, auditionNote, auditionLink) {
  const uid = requireUid();
  if (!call?.id) throw new Error('Invalid casting call.');
  const appId = `${call.id}_${uid}`.slice(0, 120);
  await setDoc(doc(db, 'applications', appId), {
    castingCallId: call.id,
    projectName: safeStr(call.projectName, 140),
    roleName: safeStr(call.roleName, 100),
    applicantId: uid,
    applicantName: safeStr(applicantName, 100) || 'Castivo Artist',
    applicantCastivoId: safeStr(applicantCastivoId, 32),
    recruiterId: call.recruiterId,
    auditionNote: safeStr(auditionNote, 600),
    auditionLink: safeStr(auditionLink, 300),
    status: 'SUBMITTED',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function updateApplicationStatus(appId, status) {
  requireUid();
  await updateDoc(doc(db, 'applications', appId), { status, updatedAt: serverTimestamp() });
}

export async function toggleBookmark(call, isSaved) {
  const uid = requireUid();
  const ref = doc(db, 'bookmarks', uid, 'items', call.id);
  if (isSaved) {
    await deleteDoc(ref);
  } else {
    await setDoc(ref, {
      castingCallId: call.id,
      projectName: safeStr(call.projectName, 140),
      roleName: safeStr(call.roleName, 100),
      locationCity: safeStr(call.locationCity, 80),
      createdAt: serverTimestamp(),
    });
  }
}

export async function publishTalentPost(authorName, authorCategory, postType, title, caption, mediaLabel) {
  const uid = requireUid();
  const cleanTitle = safeStr(title, 120);
  if (cleanTitle.length < 2) throw new Error('Post title must be at least 2 characters.');
  await addDoc(collection(db, 'talentPosts'), {
    authorId: uid,
    authorName: safeStr(authorName, 100) || 'Castivo Artist',
    authorCategory: safeStr(authorCategory, 60),
    postType: ['REEL', 'MONOLOGUE', 'PHOTOSHOOT', 'DANCE', 'BTS'].includes(postType) ? postType : 'REEL',
    title: cleanTitle,
    caption: safeStr(caption, 600),
    mediaLabel: safeStr(mediaLabel, 160),
    likeCount: 0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function likeTalentPost(postId) {
  requireUid();
  await updateDoc(doc(db, 'talentPosts', postId), {
    likeCount: increment(1),
    updatedAt: serverTimestamp(),
  });
}

export async function startOrSendMessage(peerId, peerTitle, senderName, text) {
  const uid = requireUid();
  const cleanText = safeStr(text, 1000);
  if (!cleanText) throw new Error('Message cannot be empty.');
  const ids = [uid, peerId].sort();
  const convoId = `${ids[0]}_${ids[1]}`.slice(0, 120);
  const convoRef = doc(db, 'conversations', convoId);
  const existing = await getDoc(convoRef);
  if (!existing.exists()) {
    await setDoc(convoRef, {
      participantIds: ids,
      title: safeStr(peerTitle, 120) || 'Castivo Chat',
      lastMessage: cleanText.slice(0, 500),
      lastSenderId: uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  } else {
    await updateDoc(convoRef, {
      lastMessage: cleanText.slice(0, 500),
      lastSenderId: uid,
      updatedAt: serverTimestamp(),
    });
  }
  await addDoc(collection(db, 'conversations', convoId, 'messages'), {
    participantIds: ids,
    senderId: uid,
    senderName: safeStr(senderName, 100) || 'Castivo Member',
    text: cleanText,
    messageType: 'TEXT',
    createdAt: serverTimestamp(),
  });
  return convoId;
}

export async function saveAudition(data) {
  const uid = requireUid();
  const title = safeStr(data.title, 120);
  if (title.length < 2) throw new Error('Please enter an audition title.');
  await addDoc(collection(db, 'auditions'), {
    userId: uid,
    title,
    scriptTitle: safeStr(data.scriptTitle, 120),
    dialogueText: safeStr(data.dialogueText, 1500),
    videoLabel: safeStr(data.videoLabel, 160),
    privateLink: safeStr(data.privateLink, 300),
    description: safeStr(data.description, 500),
    feedback: '',
    status: 'SUBMITTED',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function createBooking(clientName, data) {
  const uid = requireUid();
  await addDoc(collection(db, 'bookings'), {
    clientId: uid,
    clientName: safeStr(clientName, 100) || 'Castivo Member',
    providerName: safeStr(data.providerName, 120) || 'Castivo Studio Partner',
    serviceCategory: safeStr(data.serviceCategory, 80) || 'Portfolio Photography',
    packageName: safeStr(data.packageName, 120) || 'Studio Package',
    priceInr: safeInt(data.priceInr, 0, 5000000),
    city: safeStr(data.city, 80),
    preferredDate: safeStr(data.preferredDate, 60),
    notes: safeStr(data.notes, 500),
    status: 'REQUESTED',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function requestAcademyEnrollment(orderRef) {
  const uid = requireUid();
  const ref = doc(db, 'enrollments', uid);
  const existing = await getDoc(ref);
  if (!existing.exists()) {
    await setDoc(ref, {
      userId: uid,
      courseId: 'BEGINNER_ACTING_30D',
      courseName: 'Beginner Acting Course (30 Days)',
      feeInr: 50,
      status: 'PENDING_PAYMENT',
      paymentOrderRef: safeStr(orderRef, 120),
      completedLessons: [],
      attendanceCount: 0,
      certificateId: '',
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  } else {
    await updateDoc(ref, {
      paymentOrderRef: safeStr(orderRef, 120),
      updatedAt: serverTimestamp(),
    });
  }
}

export async function submitVerification(userName, data) {
  const uid = requireUid();
  await addDoc(collection(db, 'verificationRequests'), {
    userId: uid,
    userName: safeStr(userName, 100) || 'Castivo Member',
    requestedType: data.requestedType || 'ARTIST',
    organizationName: safeStr(data.organizationName, 120),
    documentReference: safeStr(data.documentReference, 200),
    notes: safeStr(data.notes, 500),
    status: 'PENDING',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function submitSafetyReport(targetType, targetId, reason, details) {
  const uid = requireUid();
  const cleanReason = safeStr(reason, 120);
  if (cleanReason.length < 2) throw new Error('Please choose a report reason.');
  await addDoc(collection(db, 'reports'), {
    reporterId: uid,
    targetType: safeStr(targetType, 60) || 'Casting Call',
    targetId: safeStr(targetId, 128),
    reason: cleanReason,
    details: safeStr(details, 800),
    status: 'OPEN',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function adminReviewVerification(requestId, targetUserId, approve) {
  requireUid();
  await updateDoc(doc(db, 'verificationRequests', requestId), {
    status: approve ? 'APPROVED' : 'REJECTED',
    updatedAt: serverTimestamp(),
  });
  if (approve) {
    const artistRef = doc(db, 'artistProfiles', targetUserId);
    if ((await getDoc(artistRef)).exists()) {
      await updateDoc(artistRef, { verifiedBadge: true, updatedAt: serverTimestamp() });
    }
    const recRef = doc(db, 'recruiterProfiles', targetUserId);
    if ((await getDoc(recRef)).exists()) {
      await updateDoc(recRef, { verifiedBadge: true, updatedAt: serverTimestamp() });
    }
  }
}

export async function adminResolveReport(reportId, status) {
  requireUid();
  await updateDoc(doc(db, 'reports', reportId), { status, updatedAt: serverTimestamp() });
}
