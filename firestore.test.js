const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_talent_01";
const BOB_UID = "bob_recruiter_02";
const ADMIN_EMAIL = "ankitamandal2225@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write Castivo collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("castingCalls").where("status", "==", "OPEN").get());
  await assertFails(db.collection("artistProfiles").where("publicProfile", "==", true).get());
});

test("User PII isolation and anti-privilege escalation on /users/{uid}", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Valid onboarding write
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      castivoId: "CST-123456",
      fullName: "Ananya Sen",
      email: "ananya@example.com",
      phone: "9876543210",
      role: "TALENT",
      preferredLanguage: "BN",
      state: "West Bengal",
      district: "Kolkata",
      city: "Kolkata",
      onboardingComplete: true,
      termsAccepted: true,
      minorAccount: false,
      guardianConsent: false,
      membershipTier: "FREE",
      accountStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user PII read MUST fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Self-escalation to ADMIN MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      city: "Mumbai",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Casting calls, applications & recruiter ownership checks", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Recruiter creates open casting call
  await assertSucceeds(
    bobDb.collection("castingCalls").doc("call_1").set({
      recruiterId: BOB_UID,
      projectName: "Midnight in Howrah",
      productionCompany: "Eastern Reel Studios",
      roleName: "Lead Actor",
      roleDescription: "Bengali-speaking lead for independent drama feature.",
      category: "Film Casting",
      requiredSkills: ["Camera Acting", "Dialogue"],
      ageRange: "24-30",
      genderRequirement: "Any",
      languages: ["Bengali", "English"],
      locationCity: "Kolkata",
      locationState: "West Bengal",
      compensationText: "₹20,000 / day",
      paidType: "PAID",
      experienceLevel: "Fresher Friendly",
      auditionType: "SELF_TAPE",
      deadlineText: "30 Jan 2027",
      shootingSchedule: "Feb 2027",
      contactInstructions: "Apply via Castivo",
      scriptSnippet: "I kept the envelope on the table.",
      fresherFriendly: true,
      recruiterVerified: false,
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered open query matches Kotlin repository
  await assertSucceeds(aliceDb.collection("castingCalls").where("status", "==", "OPEN").get());
  // Unfiltered query MUST fail
  await assertFails(aliceDb.collection("castingCalls").get());

  // Cannot self-verify casting call
  await assertFails(
    bobDb.collection("castingCalls").doc("call_1").update({
      recruiterVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Artist submits application
  await assertSucceeds(
    aliceDb.collection("applications").doc(`call_1_${ALICE_UID}`).set({
      castingCallId: "call_1",
      projectName: "Midnight in Howrah",
      roleName: "Lead Actor",
      applicantId: ALICE_UID,
      applicantName: "Ananya Sen",
      applicantCastivoId: "CST-123456",
      recruiterId: BOB_UID,
      auditionNote: "Theatre & short film experience",
      auditionLink: "",
      status: "SUBMITTED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Recruiter can shortlist
  await assertSucceeds(
    bobDb.collection("applications").doc(`call_1_${ALICE_UID}`).update({
      status: "SHORTLISTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Acting Academy enrollment blocks client self-activation without backend verification", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Client self-activating ACTIVE MUST fail
  await assertFails(
    aliceDb.collection("enrollments").doc(ALICE_UID).set({
      userId: ALICE_UID,
      courseId: "BEGINNER_ACTING_30D",
      courseName: "Beginner Acting Course (30 Days)",
      feeInr: 50,
      status: "ACTIVE",
      paymentOrderRef: "fake",
      completedLessons: [],
      attendanceCount: 0,
      certificateId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Client creating PENDING_PAYMENT succeeds
  await assertSucceeds(
    aliceDb.collection("enrollments").doc(ALICE_UID).set({
      userId: ALICE_UID,
      courseId: "BEGINNER_ACTING_30D",
      courseName: "Beginner Acting Course (30 Days)",
      feeInr: 50,
      status: "PENDING_PAYMENT",
      paymentOrderRef: "REQUESTED_IN_APP",
      completedLessons: [],
      attendanceCount: 0,
      certificateId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified Super Admin can activate enrollment
  await assertSucceeds(
    adminDb.collection("enrollments").doc(ALICE_UID).update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unverified spoofed admin email MUST fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("users").get());
});
