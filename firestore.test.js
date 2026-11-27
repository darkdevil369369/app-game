const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_harbor_001";
const BOB_UID = "bob_harbor_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aria Vance",
    coins: 250,
    gems: 80,
    energy: 200,
    maxEnergy: 200,
    xp: 0,
    level: 1,
    chapterIndex: 0,
    renovationStep: 0,
    mergesTotal: 0,
    ordersCompleted: 0,
    rushPoints: 0,
    rushTierClaimed: 0,
    passPoints: 0,
    passVipUnlocked: false,
    vaultSlots: 6,
    energyRefillsToday: 0,
    boardState: ["GEN:BAR:1", "DRINK:1", "DRINK:1", "EMPTY"],
    vaultItems: [],
    discoveredItems: ["DRINK:1"],
    storyChoices: {},
    activeTheme: "MIDNIGHT_VELVET",
    lastEnergyEpochSec: Math.floor(Date.now() / 1000),
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated users cannot read or write profiles or scandal cards", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scandalCards")
      .get()
  );
});

test("Authenticated owner can create and partially update PlayerProfile; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Valid partial update matching Kotlin repository payload
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 520,
      gems: 95,
      energy: 185,
      mergesTotal: 14,
      rushPoints: 70,
      passPoints: 70,
      boardState: ["GEN:BAR:1", "DRINK:2", "EMPTY", "EMPTY"],
      discoveredItems: ["DRINK:1", "DRINK:2"],
      storyChoices: { ch1: "REVENGE" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid theme enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeTheme: "HACKED_THEME",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 600,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject @DocumentId "id" key in create payload
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb
      .collection("users")
      .doc(BOB_UID)
      .set({ ...validProfile(BOB_UID, created), id: BOB_UID })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's profile or scandal cards", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, created));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("scandalCards")
      .doc("card_1")
      .set({
        userId: BOB_UID,
        chapterNumber: 1,
        headline: "HEIRESS EXPOSES BURNER PHONE!",
        choiceLabel: "Leak It Live",
        choiceTag: "REVENGE",
        globalPercent: 68,
        createdAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({ coins: 0 })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("scandalCards").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("scandalCards")
      .doc("card_1")
      .get()
  );
});

test("Owner can create, list, and delete own ScandalCards; update is blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scandalCards")
      .doc("card_ch1")
      .set({
        userId: ALICE_UID,
        chapterNumber: 1,
        headline: "SKY LOUNGE SABOTAGE LEAKED LIVE!",
        choiceLabel: "Leak To Press",
        choiceTag: "REVENGE",
        globalPercent: 72,
        createdAt: now,
      })
  );

  // Matches Kotlin repository query: users/{uid}/scandalCards
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("scandalCards").get()
  );

  // Scandal cards are immutable once published
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scandalCards")
      .doc("card_ch1")
      .update({ globalPercent: 99 })
  );

  // Owner can delete own card
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scandalCards")
      .doc("card_ch1")
      .delete()
  );
});
