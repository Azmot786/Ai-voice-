const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alice",
    defaultCharacterKey: "hi_02",
    defaultLanguageCode: "hi-IN",
    themeMode: "DARK",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validScript(uid, ts) {
  return {
    userId: uid,
    title: "Hindi YouTube Intro",
    scriptText: "Namaskar doston! Aaj ki video mein swagat hai.",
    voiceId: "Puck",
    characterKey: "hi_02",
    languageCode: "hi-IN",
    styleId: "excited",
    durationMs: 4200,
    fileSizeBytes: 201644,
    favorite: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write profiles or scripts", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("scripts").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("scripts").doc("s1").set(validScript(ALICE_UID, ts)));
});

test("Owner can create, update, list, and delete own profile and scripts", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Profile create + partial update
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      defaultCharacterKey: "bn_01",
      defaultLanguageCode: "bn-IN",
      updatedAt: updated,
    })
  );

  // Script create (no @DocumentId `id` field)
  const scriptRef = alice.collection("users").doc(ALICE_UID).collection("scripts").doc("script_1");
  await assertSucceeds(scriptRef.set(validScript(ALICE_UID, created)));

  // List matches Kotlin repository: users/{uid}/scripts ordered by createdAt desc
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("scripts").orderBy("createdAt", "desc").get()
  );

  // Favorite toggle partial update
  await assertSucceeds(scriptRef.update({ favorite: true, updatedAt: updated }));

  // Delete own script
  await assertSucceeds(scriptRef.delete());
});

test("Cross-user access and listing users collection are strictly denied", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("scripts").doc("bob_s1").set(validScript(BOB_UID, ts));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.collection("users").get());
  await assertFails(alice.collection("users").doc(BOB_UID).get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("scripts").get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("scripts").doc("bob_s1").get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("scripts").doc("bob_s1").update({ favorite: true, updatedAt: ts }));
});

test("Shadow fields, @DocumentId id key, future timestamps, and immutable field edits fail", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const future = new Date(Date.now() + 60000);
  const scriptsCol = alice.collection("users").doc(ALICE_UID).collection("scripts");

  // Extra ghost field
  await assertFails(scriptsCol.doc("ghost_1").set({ ...validScript(ALICE_UID, created), isAdmin: true }));
  // Forbidden @DocumentId `id` field
  await assertFails(scriptsCol.doc("with_id").set({ ...validScript(ALICE_UID, created), id: "with_id" }));
  // Future timestamp
  await assertFails(scriptsCol.doc("future_1").set(validScript(ALICE_UID, future)));
  // Oversized script (> 20000 chars)
  await assertFails(scriptsCol.doc("big_1").set({ ...validScript(ALICE_UID, created), scriptText: "a".repeat(20001) }));
  // Invalid theme enum
  await assertFails(alice.collection("users").doc(ALICE_UID).set({ ...validProfile(ALICE_UID, created), themeMode: "PURPLE" }));

  // Immutable createdAt mutation on update
  await assertSucceeds(scriptsCol.doc("ok_1").set(validScript(ALICE_UID, created)));
  await assertFails(scriptsCol.doc("ok_1").update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));
});
