const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";
const ADMIN_UID = "admin_vorisstv";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated context: cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboardEntries").get());
  await assertFails(unauthDb.collection("adminVocab").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      uiLanguage: "az",
      activeLearningLang: "en",
      totalXp: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, cross-user isolation, and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      uiLanguage: "az",
      activeLearningLang: "en",
      learningGoal: "career",
      dailyGoalMinutes: 15,
      totalXp: 100,
      weeklyXp: 100,
      monthlyXp: 100,
      streak: 1,
      streakFreezes: 1,
      lastStudyDate: "2026-12-09",
      badges: ["first_lesson"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice M.",
      totalXp: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or write Alice's private profile (PII protection)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ totalXp: 9999, updatedAt: new Date(Date.now() - 500) }));
});

test("Backend-enforced CEFR sequential level unlocking on languageProgress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").set({
      userId: ALICE_UID,
      language: "en",
      currentLevel: "A1",
      highestUnlockedIndex: 0,
      placementCompleted: true,
      completedLessonIds: ["en_a1_u1_l1"],
      passedExamLevels: [],
      lastExamScore: 0,
      xp: 50,
      wordsLearned: 12,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot skip directly from A1 (0) to B1 (2) or unlock A2 without passing exam >= 70
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").update({
      currentLevel: "B1",
      highestUnlockedIndex: 2,
      lastExamScore: 90,
      passedExamLevels: ["A1", "A2"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").update({
      currentLevel: "A2",
      highestUnlockedIndex: 1,
      lastExamScore: 55,
      passedExamLevels: ["A1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid A1 -> A2 progression after passing CEFR exam >= 70
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("en").update({
      currentLevel: "A2",
      highestUnlockedIndex: 1,
      lastExamScore: 85,
      passedExamLevels: ["A1"],
      xp: 200,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Memory strength & mistakes subcollections enforce owner-only access and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("memoryRecords").doc("en_w1").set({
      userId: ALICE_UID,
      language: "en",
      itemId: "en_w1",
      itemType: "word",
      strength: 72,
      correctCount: 4,
      wrongCount: 1,
      streak: 2,
      avgResponseMs: 1400,
      nextReviewAtMs: Date.now() + 86400000,
      lastReviewedAtMs: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Out-of-bounds strength > 100 fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("memoryRecords").doc("en_w2").set({
      userId: ALICE_UID,
      language: "en",
      itemId: "en_w2",
      itemType: "word",
      strength: 120,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user list/get fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("memoryRecords").get());
});

test("Global Leaderboard: signed-in users can read rankings and update only own entry", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboardEntries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      activeLanguage: "en",
      weeklyXp: 340,
      monthlyXp: 1200,
      totalXp: 2500,
      streak: 7,
      leagueTier: "gold",
      weekKey: "2026-W50",
      monthKey: "2026-12",
      rewardsClaimed: ["gold_week_bonus"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("leaderboardEntries").orderBy("weeklyXp", "desc").limit(50).get());
  await assertFails(bobDb.collection("leaderboardEntries").doc(ALICE_UID).update({ weeklyXp: 0, updatedAt: new Date(Date.now() - 500) }));
});

test("Admin Panel RBAC: non-admin and unverified email spoof rejected; verified vorisstv@gmail.com admin CRUD succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const prevNonAdminDb = testEnv.authenticatedContext("non_admin_2", { email: "nermin.abasowa@gmail.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", { email: "vorisstv@gmail.com", email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "vorisstv@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const vocabPayload = {
    wordId: "custom_en_1",
    language: "en",
    cefrLevel: "A2",
    topic: "Travel",
    word: "itinerary",
    ipa: "/aɪˈtɪn.ə.rer.i/",
    partOfSpeech: "noun",
    translationAz: "səyahət marşrutu",
    translationEn: "planned route of a journey",
    translationRu: "маршрут путешествия",
    translationDe: "Reiseroute",
    exampleSentence: "We checked our itinerary before boarding.",
    exampleTranslationAz: "Minməzdən əvvəl səyahət marşrutumuzu yoxladıq.",
    synonyms: "schedule, route",
    antonyms: "improvisation",
    usageNote: "Common in travel planning.",
    deleted: false,
    updatedBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Non-admin, former non-admin, and spoofed unverified email must fail
  await assertFails(aliceDb.collection("adminVocab").doc("custom_en_1").set({ ...vocabPayload, updatedBy: ALICE_UID }));
  await assertFails(prevNonAdminDb.collection("adminVocab").doc("custom_en_1").set({ ...vocabPayload, updatedBy: "non_admin_2" }));
  await assertFails(spoofAdminDb.collection("adminVocab").doc("custom_en_1").set({ ...vocabPayload, updatedBy: "spoof_1" }));

  // Verified admin succeeds: create, edit, soft/hard delete
  await assertSucceeds(realAdminDb.collection("adminVocab").doc("custom_en_1").set(vocabPayload));
  await assertSucceeds(
    realAdminDb.collection("adminVocab").doc("custom_en_1").update({
      translationAz: "səfər planı",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular signed-in user can read admin vocab overrides
  await assertSucceeds(aliceDb.collection("adminVocab").get());
  await assertFails(aliceDb.collection("adminVocab").doc("custom_en_1").delete());
  await assertSucceeds(realAdminDb.collection("adminVocab").doc("custom_en_1").delete());
});
