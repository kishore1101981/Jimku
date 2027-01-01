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
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("feedPosts").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("challenges").where("visibility", "==", "public").get());
});

test("User profile isolation and strict schema validation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Iron",
      email: "alice@example.com",
      heightCm: 175,
      streakDays: 5,
      totalWorkouts: 12,
      proUnlocked: false,
      unitSystem: "KG",
      reminderEnabled: true,
      reminderHour: 7,
      reminderMinute: 30,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read & write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hack", updatedAt: now }));

  // Ghost field denied
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: now })
  );

  // Future timestamp denied
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({ updatedAt: new Date(Date.now() + 60000) })
  );
});

test("Personal records, routines, workout logs, health logs, and meals owner scoping", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("personalRecords").doc("pr_1").set({
      userId: ALICE_UID,
      exerciseId: "barbell_bench_press",
      exerciseName: "Barbell Bench Press",
      focusArea: "CHEST",
      value: 100,
      unit: "kg",
      reps: 5,
      notes: "Clean pause",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("personalRecords").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("personalRecords").get()
  );

  // Reject extra `id` field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("personalRecords").doc("pr_bad").set({
      id: "pr_bad",
      userId: ALICE_UID,
      exerciseId: "squat",
      exerciseName: "Squat",
      focusArea: "LEGS",
      value: 120,
      unit: "kg",
      reps: 5,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("routines").doc("rt_1").set({
      userId: ALICE_UID,
      name: "Push Power",
      focusArea: "CHEST",
      level: "INTERMEDIATE",
      exerciseIds: ["barbell_bench_press", "overhead_press"],
      restSeconds: 90,
      estimatedMinutes: 45,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("healthLogs").doc("2026-12-30").set({
      userId: ALICE_UID,
      dateKey: "2026-12-30",
      weightKg: 78.5,
      steps: 8500,
      waterMl: 2500,
      heartRateBpm: 62,
      sleepHours: 7.5,
      caloriesBurned: 2450,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("meals").doc("meal_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-30",
      mealName: "Chicken Rice Bowl",
      calories: 620,
      proteinG: 48,
      carbsG: 65,
      fatG: 16,
      fiberG: 6,
      aiAnalyzed: true,
      notes: "Scanned photo",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Community feed filtered query and atomic like toggle", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const postRef = alice.collection("feedPosts").doc("post_1");
  await assertSucceeds(
    postRef.set({
      userId: ALICE_UID,
      authorName: "Alice",
      visibility: "public",
      routineName: "Iron Legs",
      focusArea: "LEGS",
      durationSeconds: 3200,
      setsCompleted: 18,
      totalVolumeKg: 6400,
      caption: "New PR on squats!",
      streakDays: 7,
      likesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query succeeds, unfiltered query denied
  await assertSucceeds(bob.collection("feedPosts").where("visibility", "==", "public").get());
  await assertFails(bob.collection("feedPosts").get());

  // Non-author cannot edit caption
  await assertFails(bob.collection("feedPosts").doc("post_1").update({ caption: "Spoof", updatedAt: now }));

  // Atomic like succeeds
  const bobBatch = bob.batch();
  bobBatch.set(bob.collection("feedPosts").doc("post_1").collection("likes").doc(BOB_UID), {
    userId: BOB_UID,
    createdAt: now,
  });
  bobBatch.update(bob.collection("feedPosts").doc("post_1"), {
    likesCount: 1,
    updatedAt: now,
  });
  await assertSucceeds(bobBatch.commit());

  // Atomic unlike succeeds
  const bobUnlikeBatch = bob.batch();
  bobUnlikeBatch.delete(bob.collection("feedPosts").doc("post_1").collection("likes").doc(BOB_UID));
  bobUnlikeBatch.update(bob.collection("feedPosts").doc("post_1"), {
    likesCount: 0,
    updatedAt: now,
  });
  await assertSucceeds(bobUnlikeBatch.commit());
});

test("Group challenges create and atomic join", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const createBatch = alice.batch();
  const chRef = alice.collection("challenges").doc("ch_1");
  createBatch.set(chRef, {
    userId: ALICE_UID,
    creatorName: "Alice",
    visibility: "public",
    title: "30-Day Core Furnace",
    description: "Complete 15 minutes of abs every day.",
    targetLabel: "30 sessions",
    focusArea: "ABS",
    durationDays: 30,
    participantsCount: 1,
    createdAt: now,
    updatedAt: now,
  });
  createBatch.set(chRef.collection("participants").doc(ALICE_UID), {
    userId: ALICE_UID,
    displayName: "Alice",
    progressValue: 1,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(createBatch.commit());

  await assertSucceeds(bob.collection("challenges").where("visibility", "==", "public").get());
  await assertFails(bob.collection("challenges").get());

  const joinBatch = bob.batch();
  const bobChRef = bob.collection("challenges").doc("ch_1");
  joinBatch.set(bobChRef.collection("participants").doc(BOB_UID), {
    userId: BOB_UID,
    displayName: "Bob",
    progressValue: 0,
    createdAt: now,
    updatedAt: now,
  });
  joinBatch.update(bobChRef, {
    participantsCount: 2,
    updatedAt: now,
  });
  await assertSucceeds(joinBatch.commit());
});

test("Group challenge tasks, completions, activityEvents, and expanded focus areas", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);

  const chRef = alice.collection("challenges").doc("ch_tasks");
  const createBatch = alice.batch();
  createBatch.set(chRef, {
    userId: ALICE_UID,
    creatorName: "Alice",
    visibility: "public",
    title: "Shoulder Boulder 14",
    description: "Build stronger delts together.",
    targetLabel: "14 sessions",
    focusArea: "SHOULDERS",
    durationDays: 14,
    participantsCount: 1,
    createdAt: now,
    updatedAt: now,
  });
  createBatch.set(chRef.collection("participants").doc(ALICE_UID), {
    userId: ALICE_UID,
    displayName: "Alice",
    progressValue: 0,
    createdAt: now,
    updatedAt: now,
  });
  createBatch.set(chRef.collection("tasks").doc("task_1"), {
    challengeId: "ch_tasks",
    title: "Overhead Press 4x10",
    targetLabel: "4 sets x 10 reps",
    dayNumber: 1,
    createdByUid: ALICE_UID,
    createdByName: "Alice",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(createBatch.commit());

  // Expanded focus areas allowed
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("personalRecords").doc("pr_arms").set({
      userId: ALICE_UID,
      exerciseId: "bicep_curl",
      exerciseName: "Bicep Curl",
      focusArea: "ARMS",
      value: 20,
      unit: "kg",
      reps: 10,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("personalRecords").doc("pr_cardio").set({
      userId: ALICE_UID,
      exerciseId: "jump_rope",
      exerciseName: "Jump Rope",
      focusArea: "CARDIO",
      value: 20,
      unit: "min",
      reps: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-member (Charlie) cannot create a task, completion, or activity event
  await assertFails(
    charlie.collection("challenges").doc("ch_tasks").collection("tasks").doc("task_bad").set({
      challengeId: "ch_tasks",
      title: "Sneaky Task",
      targetLabel: "1x",
      dayNumber: 1,
      createdByUid: "charlie_789",
      createdByName: "Charlie",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    charlie.collection("challenges").doc("ch_tasks").collection("completions").doc("task_1_charlie_789").set({
      challengeId: "ch_tasks",
      taskId: "task_1",
      taskTitle: "Overhead Press 4x10",
      userId: "charlie_789",
      userName: "Charlie",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob joins atomically and logs a JOINED event
  const joinBatch = bob.batch();
  const bobChRef = bob.collection("challenges").doc("ch_tasks");
  joinBatch.set(bobChRef.collection("participants").doc(BOB_UID), {
    userId: BOB_UID,
    displayName: "Bob",
    progressValue: 0,
    createdAt: now,
    updatedAt: now,
  });
  joinBatch.update(bobChRef, { participantsCount: 2, updatedAt: now });
  joinBatch.set(bobChRef.collection("activityEvents").doc("ev_join_bob"), {
    challengeId: "ch_tasks",
    groupName: "Shoulder Boulder 14",
    eventType: "JOINED",
    actorUid: BOB_UID,
    actorName: "Bob",
    taskTitle: "",
    tasksLeftCount: 1,
    createdAt: now,
  });
  await assertSucceeds(joinBatch.commit());

  // Bob completes task_1 atomically with activity event
  const doneBatch = bob.batch();
  doneBatch.set(bobChRef.collection("completions").doc(`task_1_${BOB_UID}`), {
    challengeId: "ch_tasks",
    taskId: "task_1",
    taskTitle: "Overhead Press 4x10",
    userId: BOB_UID,
    userName: "Bob",
    createdAt: now,
    updatedAt: now,
  });
  doneBatch.update(bobChRef.collection("participants").doc(BOB_UID), {
    progressValue: 1,
    updatedAt: now,
  });
  doneBatch.set(bobChRef.collection("activityEvents").doc("ev_done_bob"), {
    challengeId: "ch_tasks",
    groupName: "Shoulder Boulder 14",
    eventType: "TASK_COMPLETED",
    actorUid: BOB_UID,
    actorName: "Bob",
    taskTitle: "Overhead Press 4x10",
    tasksLeftCount: 0,
    createdAt: now,
  });
  await assertSucceeds(doneBatch.commit());

  // Completion and activityEvents are immutable (updates denied)
  await assertFails(
    bobChRef.collection("completions").doc(`task_1_${BOB_UID}`).update({ taskTitle: "Tampered" })
  );
  await assertFails(
    bobChRef.collection("activityEvents").doc("ev_done_bob").update({ tasksLeftCount: 99 })
  );

  // Alice cannot delete Bob's completion, Bob can undo his own
  await assertFails(
    alice.collection("challenges").doc("ch_tasks").collection("completions").doc(`task_1_${BOB_UID}`).delete()
  );
  await assertSucceeds(
    bobChRef.collection("completions").doc(`task_1_${BOB_UID}`).delete()
  );
});

test("App usage telemetry allows own write/read and restricts list strictly to verified owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const unverifiedOwner = testEnv.authenticatedContext("owner_unv", {
    email: "kishore1101981@gmail.com",
    email_verified: false,
  }).firestore();
  const verifiedOwner = testEnv.authenticatedContext("owner_ver", {
    email: "kishore1101981@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("appUsage").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      watchBrand: "Samsung",
      daysUsed: 4,
      totalOpens: 12,
      lastOpenedAtMs: Date.now() - 1000,
      lastDateKey: "2026-12-30",
      lastActivity: "WORKOUT: Push Power",
      activitiesCount: 15,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Own read allowed, cross-user read and list denied for regular users
  await assertSucceeds(alice.collection("appUsage").doc(ALICE_UID).get());
  await assertFails(bob.collection("appUsage").doc(ALICE_UID).get());
  await assertFails(alice.collection("appUsage").get());
  await assertFails(bob.collection("appUsage").get());

  // Unverified owner email denied listing
  await assertFails(unverifiedOwner.collection("appUsage").get());

  // Ghost field rejected
  await assertFails(
    alice.collection("appUsage").doc(ALICE_UID).update({ isAdmin: true, updatedAt: now })
  );

  // Verified owner can read & list appUsage, but still CANNOT list private users/
  await assertSucceeds(verifiedOwner.collection("appUsage").doc(ALICE_UID).get());
  await assertSucceeds(verifiedOwner.collection("appUsage").get());
  await assertFails(verifiedOwner.collection("users").get());
});

