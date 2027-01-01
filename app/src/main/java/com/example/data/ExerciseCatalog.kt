package com.example.data

object ExerciseCatalog {

    val exercises: List<Exercise> = listOf(
        // ==================== CHEST ====================
        Exercise(
            id = "barbell_bench_press",
            name = "Barbell Bench Press (Flat)",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.BENCH_PRESS,
            equipment = "Barbell & Flat Bench",
            primaryMuscles = "Pectoralis Major",
            secondaryMuscles = "Front Delts, Triceps",
            defaultSets = 4,
            defaultReps = "6-8",
            restSeconds = 120,
            formCues = listOf(
                "Retract shoulder blades and plant feet firmly on the floor.",
                "Lower bar smoothly to mid-chest with elbows tucked ~45 degrees.",
                "Press upward and slightly back until arms lock cleanly."
            ),
            mistakes = listOf("Bouncing the bar off the sternum", "Flaring elbows out to 90 degrees"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "incline_dumbbell_press",
            name = "Incline Dumbbell Press",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CHEST_PRESS_ALT,
            equipment = "Dumbbells & Incline Bench",
            primaryMuscles = "Upper Chest",
            secondaryMuscles = "Front Delts, Triceps",
            defaultSets = 4,
            defaultReps = "8-10",
            restSeconds = 90,
            formCues = listOf(
                "Set bench to a 30-degree angle to emphasize upper pec fibers.",
                "Keep wrists stacked directly above elbows throughout the press.",
                "Control the stretch at the bottom for a full second."
            ),
            mistakes = listOf("Setting bench too steep (turns into shoulder press)", "Clanging dumbbells at top"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "decline_bench_press",
            name = "Decline Barbell / DB Press",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.BENCH_PRESS,
            equipment = "Decline Bench & Barbell/Dumbbells",
            primaryMuscles = "Lower Pectorals",
            secondaryMuscles = "Triceps, Front Delts",
            defaultSets = 3,
            defaultReps = "8-10",
            restSeconds = 90,
            formCues = listOf(
                "Hook shins snugly under pads and pin shoulder blades back.",
                "Lower controlled to lower-chest line while keeping wrists neutral.",
                "Drive smoothly upward without locking elbows harshly."
            ),
            mistakes = listOf("Excessive arch", "Letting weights drift over the neck"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "chest_press_machine",
            name = "Chest Press Machine",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CHEST_PRESS_ALT,
            equipment = "Chest Press Machine",
            primaryMuscles = "Mid Pectoralis Major",
            secondaryMuscles = "Triceps, Anterior Delts",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Adjust seat so handles align directly with mid-chest.",
                "Keep head and upper back glued flat against the pad.",
                "Press smoothly and squeeze pecs for a full beat at extension."
            ),
            mistakes = listOf("Letting shoulders roll forward", "Slamming weight stack between reps"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "smith_machine_press",
            name = "Smith Machine Chest Press",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.BENCH_PRESS,
            equipment = "Smith Machine & Bench",
            primaryMuscles = "Pectoralis Major",
            secondaryMuscles = "Front Delts, Triceps",
            defaultSets = 4,
            defaultReps = "8-10",
            restSeconds = 90,
            formCues = listOf(
                "Center bench cleanly so bar descends to lower sternum.",
                "Engage safety stops before loading heavy working sets.",
                "Control the eccentric slowly for maximum pec tension."
            ),
            mistakes = listOf("Positioning bar over collarbone", "Relying on bounce off safeties"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "dumbbell_flyes",
            name = "Dumbbell Chest Flyes",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CHEST_PRESS_ALT,
            equipment = "Dumbbells & Flat/Incline Bench",
            primaryMuscles = "Pectoralis Major (Stretch)",
            secondaryMuscles = "Anterior Delts",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Keep a gentle soft bend in elbows like hugging a wide tree.",
                "Open arms wide until you feel a controlled deep chest stretch.",
                "Bring dumbbells up together using pure pec contraction."
            ),
            mistakes = listOf("Straightening elbows completely", "Dropping shoulders below comfortable range"),
            tempo = "3-1-2-0"
        ),
        Exercise(
            id = "cable_crossover",
            name = "Cable Crossovers",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CHEST_PRESS_ALT,
            equipment = "Dual Cable Stack",
            primaryMuscles = "Inner & Lower Chest",
            secondaryMuscles = "Front Delts, Core",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Take a staggered stance and lean slightly forward for stability.",
                "Sweep handles together in front of hips/chest with constant cable tension.",
                "Hold the peak squeeze for 1 second before opening back slowly."
            ),
            mistakes = listOf("Turning the fly into a press", "Using torso momentum to swing cables"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "push_up",
            name = "Classic Push-Up",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PUSH_UP,
            equipment = "Bodyweight",
            primaryMuscles = "Chest, Triceps",
            secondaryMuscles = "Core, Anterior Deltoids",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Keep a rigid straight line from heels through crown of head.",
                "Lower chest just above the floor while bracing your core.",
                "Drive palms through the floor and protract shoulder blades at top."
            ),
            mistakes = listOf("Sagging hips", "Partial half-reps"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "weighted_chest_dip",
            name = "Chest Dips (Weighted / BW)",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.DIP,
            equipment = "Dip Bars & Belt",
            primaryMuscles = "Lower Pecs, Triceps",
            secondaryMuscles = "Anterior Delts",
            defaultSets = 4,
            defaultReps = "6-10",
            restSeconds = 120,
            formCues = listOf(
                "Lean torso forward ~20 degrees to load the chest fibers.",
                "Descend until upper arms are parallel to the floor.",
                "Drive steadily upward without swinging legs."
            ),
            mistakes = listOf("Shrugging shoulders toward ears", "Dropping too deep under fatigue"),
            tempo = "3-1-1-0"
        ),

        // ==================== BACK ====================
        Exercise(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.LAT_PULLDOWN,
            equipment = "Cable Lat Pulldown Machine",
            primaryMuscles = "Latissimus Dorsi",
            secondaryMuscles = "Biceps, Rear Delts, Traps",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Lock knees firmly under thigh pads and keep chest tall.",
                "Pull bar smoothly to upper collarbone by driving elbows down.",
                "Control the bar back up to a full lat stretch."
            ),
            mistakes = listOf("Pulling behind the neck", "Swinging torso heavily backward"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "pull_up",
            name = "Strict Pull-Up",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PULL_UP,
            equipment = "Pull-Up Bar",
            primaryMuscles = "Latissimus Dorsi",
            secondaryMuscles = "Biceps, Rhomboids, Rear Delts",
            defaultSets = 4,
            defaultReps = "6-10",
            restSeconds = 90,
            formCues = listOf(
                "Initiate each rep by depressing shoulder blades down and back.",
                "Drive elbows toward your ribcage until chin clears the bar.",
                "Lower slowly to a full dead hang with controlled tension."
            ),
            mistakes = listOf("Kipping/swinging with momentum", "Stopping halfway down"),
            tempo = "3-0-1-1"
        ),
        Exercise(
            id = "chin_up",
            name = "Underhand Chin-Up",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.LAT_PULLDOWN,
            equipment = "Pull-Up Bar",
            primaryMuscles = "Lats, Biceps",
            secondaryMuscles = "Forearms, Mid-Back",
            defaultSets = 3,
            defaultReps = "8-12",
            restSeconds = 90,
            formCues = listOf(
                "Use a shoulder-width supinated (palms-facing-you) grip.",
                "Pull chest up toward the bar keeping shoulders packed down.",
                "Lower under full control until arms are straight."
            ),
            mistakes = listOf("Half-reps at top", "Shrugging at the bottom"),
            tempo = "3-0-1-1"
        ),
        Exercise(
            id = "seated_cable_row",
            name = "Seated Cable Row",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ROW,
            equipment = "Cable Row Machine",
            primaryMuscles = "Mid-Back, Rhomboids, Lats",
            secondaryMuscles = "Biceps, Rear Delts",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Sit tall with soft knee bend and neutral braced spine.",
                "Row handle cleanly toward lower ribs/navel squeezing shoulder blades.",
                "Allow shoulders to glide forward slightly for a stretch without rounding back."
            ),
            mistakes = listOf("Rocking torso violently back and forth", "Pulling up toward the throat"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "barbell_bent_row",
            name = "Barbell Bent-Over Row",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ROW,
            equipment = "Barbell",
            primaryMuscles = "Mid-Back, Lats, Rhomboids",
            secondaryMuscles = "Biceps, Rear Delts, Lower Back",
            defaultSets = 4,
            defaultReps = "8-10",
            restSeconds = 90,
            formCues = listOf(
                "Hinge torso ~45 degrees with flat back and braced core.",
                "Pull bar toward your lower sternum / upper navel.",
                "Pause briefly to squeeze shoulder blades together."
            ),
            mistakes = listOf("Heaving upright with hips", "Shrugging traps during the pull"),
            tempo = "2-1-1-1"
        ),
        Exercise(
            id = "dumbbell_single_row",
            name = "Dumbbell Single-Arm Row",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ROW,
            equipment = "Dumbbell & Bench",
            primaryMuscles = "Lats, Rhomboids",
            secondaryMuscles = "Biceps, Core",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Keep shoulders level and hips squared toward the floor.",
                "Row dumbbell in a smooth arc toward your hip pocket.",
                "Lower with control to feel a deep lat stretch."
            ),
            mistakes = listOf("Twisting torso to heave weight up", "Pulling straight up to armpit"),
            tempo = "3-0-1-1"
        ),
        Exercise(
            id = "deadlift",
            name = "Conventional Deadlift",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.DEADLIFT,
            equipment = "Barbell & Bumper Plates",
            primaryMuscles = "Posterior Chain, Spinal Erectors",
            secondaryMuscles = "Glutes, Hamstrings, Lats, Traps",
            defaultSets = 4,
            defaultReps = "5",
            restSeconds = 180,
            formCues = listOf(
                "Bar sits directly over mid-foot; pull slack out before initiating lift.",
                "Brace hard, flatten spine, and push the floor away with your legs.",
                "Lock out hips cleanly without leaning far backward."
            ),
            mistakes = listOf("Rounding the lower back", "Letting the bar drift ahead of shins"),
            tempo = "3-1-1-1"
        ),
        Exercise(
            id = "face_pulls",
            name = "Cable Face Pulls",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ROW,
            equipment = "Cable Machine & Rope",
            primaryMuscles = "Rear Delts, Upper Back",
            secondaryMuscles = "Rotator Cuff, Traps",
            defaultSets = 3,
            defaultReps = "15-20",
            restSeconds = 45,
            formCues = listOf(
                "Set pulley at upper-chest to forehead height with rope attachment.",
                "Pull rope apart toward your temples while rotating thumbs backward.",
                "Hold the rear-delt squeeze for a full second."
            ),
            mistakes = listOf("Going too heavy and arching back", "Letting elbows drop below wrists"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "reverse_pec_deck",
            name = "Reverse Pec Deck Fly",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ROW,
            equipment = "Reverse Pec Deck Machine",
            primaryMuscles = "Rear Deltoids, Rhomboids",
            secondaryMuscles = "Mid Traps",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Adjust seat so hands align level with shoulder joints.",
                "Sweep arms smoothly wide using rear delts without shrugging.",
                "Return slowly while keeping continuous tension on the pads."
            ),
            mistakes = listOf("Yanking with lower back", "Stopping short of rear contraction"),
            tempo = "2-1-2-0"
        ),

        // ==================== SHOULDERS ====================
        Exercise(
            id = "overhead_barbell_press",
            name = "Overhead Barbell Press",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Barbell",
            primaryMuscles = "Anterior & Lateral Delts",
            secondaryMuscles = "Triceps, Upper Chest, Core",
            defaultSets = 4,
            defaultReps = "6-8",
            restSeconds = 120,
            formCues = listOf(
                "Squeeze glutes and brace abs to prevent lower-back arch.",
                "Move head slightly back as bar passes, then push head through.",
                "Lock bar cleanly over mid-foot at the top."
            ),
            mistakes = listOf("Excessive lumbar hyperextension", "Pressing bar forward away from body"),
            tempo = "2-0-1-1"
        ),
        Exercise(
            id = "dumbbell_shoulder_press",
            name = "Dumbbell Overhead Press",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Dumbbells & Upright Bench",
            primaryMuscles = "Deltoids",
            secondaryMuscles = "Triceps, Stabilizers",
            defaultSets = 4,
            defaultReps = "8-12",
            restSeconds = 90,
            formCues = listOf(
                "Start dumbbells at ear height with elbows angled ~30 degrees forward.",
                "Press overhead in a smooth arc without clanging bells.",
                "Lower slowly to full shoulder depth every rep."
            ),
            mistakes = listOf("Flaring elbows completely flat", "Hyperextending lower back"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "machine_shoulder_press",
            name = "Shoulder Press Machine",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Shoulder Press Machine",
            primaryMuscles = "Anterior & Medial Delts",
            secondaryMuscles = "Triceps",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Adjust seat so grips start just beneath ear level.",
                "Press evenly overhead while keeping head resting calmly on pad.",
                "Control descent smoothly without resting stack."
            ),
            mistakes = listOf("Shrugging traps at lockout", "Partial reps"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "lateral_raise_dumbbell",
            name = "Dumbbell Lateral Raise",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Dumbbells",
            primaryMuscles = "Lateral Deltoids",
            secondaryMuscles = "Upper Traps, Forearms",
            defaultSets = 4,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Stand tall with slight forward hinge and soft elbows.",
                "Sweep bells outward slightly ahead of torso until shoulder height.",
                "Lower slowly on a 2-second count to keep constant tension."
            ),
            mistakes = listOf("Swinging hips to throw weights up", "Shrugging ears upward"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "lateral_raise_cable",
            name = "Cable Lateral Raise",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ARNOLD_PRESS,
            equipment = "Single Cable Pulley",
            primaryMuscles = "Lateral Deltoids",
            secondaryMuscles = "Core Stabilizers",
            defaultSets = 3,
            defaultReps = "12-15 / side",
            restSeconds = 45,
            formCues = listOf(
                "Set cable at wrist height and stand sideways to the stack.",
                "Lead smoothly with the elbow out to shoulder height.",
                "Control back across your midline without letting weight clang."
            ),
            mistakes = listOf("Using too much weight", "Rotating torso away from stack"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "front_raise",
            name = "Dumbbell Front Raise",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ARNOLD_PRESS,
            equipment = "Dumbbells / Plate",
            primaryMuscles = "Anterior Deltoids",
            secondaryMuscles = "Upper Chest, Core",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Keep core locked tight so your torso stays completely still.",
                "Raise bells forward to eye level with controlled tempo.",
                "Lower smoothly without dropping arms."
            ),
            mistakes = listOf("Leaning backward on every rep", "Raising excessively high above head"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "arnold_press",
            name = "Arnold Press",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ARNOLD_PRESS,
            equipment = "Dumbbells & Seated Bench",
            primaryMuscles = "All Three Deltoid Heads",
            secondaryMuscles = "Triceps, Upper Chest",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Start palms facing your face directly in front of chin.",
                "Rotate palms smoothly outward as you press overhead.",
                "Reverse the rotation cleanly back to the starting tuck."
            ),
            mistakes = listOf("Rushing the rotation", "Arching lower back"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "dumbbell_shrugs",
            name = "Dumbbell Shrugs",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.ARNOLD_PRESS,
            equipment = "Dumbbells",
            primaryMuscles = "Upper Trapezius",
            secondaryMuscles = "Forearms, Grip",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Hold heavy dumbbells neutrally at sides with relaxed straight arms.",
                "Elevate shoulders straight up toward ears without rolling.",
                "Hold peak squeeze for 1 full second before lowering slowly."
            ),
            mistakes = listOf("Rolling shoulders in circles", "Bending elbows to lift"),
            tempo = "2-1-2-0"
        ),

        // ==================== ARMS (BICEPS & TRICEPS) ====================
        Exercise(
            id = "barbell_bicep_curl",
            name = "Strict Barbell Curl",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CURL,
            equipment = "Barbell or EZ-Bar",
            primaryMuscles = "Biceps Brachii",
            secondaryMuscles = "Forearms, Brachialis",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Pin elbows gently at your ribs without letting them drift forward.",
                "Curl smoothly and squeeze biceps hard at the top.",
                "Resist gravity for 2-3 seconds on the descent."
            ),
            mistakes = listOf("Swinging lower back", "Cutting bottom range short"),
            tempo = "3-0-1-1"
        ),
        Exercise(
            id = "dumbbell_bicep_curl",
            name = "Dumbbell Bicep Curl",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CURL,
            equipment = "Dumbbells",
            primaryMuscles = "Biceps Brachii",
            secondaryMuscles = "Forearms",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Supinate wrists outward as you curl upward toward shoulders.",
                "Keep upper arms pinned vertical throughout the entire rep.",
                "Fully extend elbows at bottom for complete bicep stretch."
            ),
            mistakes = listOf("Shrugging shoulders", "Using hip swing"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "hammer_curl",
            name = "Dumbbell Hammer Curl",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.HAMMER_CURL,
            equipment = "Dumbbells",
            primaryMuscles = "Brachialis, Biceps, Forearms",
            secondaryMuscles = "Grip",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Maintain a strict neutral palms-facing-inward grip the whole set.",
                "Curl cleanly up toward the front of your shoulder without twisting.",
                "Lower slowly with full control to maximize arm thickness."
            ),
            mistakes = listOf("Swinging body momentum", "Letting elbows flare outward"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "preacher_curl",
            name = "Preacher Curl",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CURL,
            equipment = "Preacher Bench & EZ-Bar/DB",
            primaryMuscles = "Biceps (Short Head)",
            secondaryMuscles = "Brachialis, Forearms",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Set armpits snug against top edge of preacher pad.",
                "Lower steadily stopping just shy of violent elbow lockout.",
                "Curl upward smoothly without lifting shoulders off pad."
            ),
            mistakes = listOf("Bouncing off the bottom", "Hyperextending elbows under heavy load"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "cable_bicep_curl",
            name = "Cable Bicep Curl",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.HAMMER_CURL,
            equipment = "Low Cable Pulley & Bar/Rope",
            primaryMuscles = "Biceps Brachii",
            secondaryMuscles = "Forearms",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 45,
            formCues = listOf(
                "Step slightly back so cable keeps continuous tension from bottom to top.",
                "Curl elbows locked at your sides and hold a peak squeeze.",
                "Control the eccentric slowly without letting stack touch."
            ),
            mistakes = listOf("Elbows creeping forward", "Leaning backward"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "tricep_overhead_extension",
            name = "Overhead Rope Tricep Extension",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.TRICEP_EXTENSION,
            equipment = "Cable Rope / Dumbbell",
            primaryMuscles = "Triceps (Long Head)",
            secondaryMuscles = "Core Stabilizers",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Step forward with staggered stance and keep elbows close beside ears.",
                "Extend forearms cleanly overhead and flare rope ends slightly outward.",
                "Control the deep stretch behind your head every rep."
            ),
            mistakes = listOf("Flaring elbows super wide", "Excessive lower-back arch"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "cable_tricep_pushdown",
            name = "Cable Tricep Pushdown",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.TRICEP_EXTENSION,
            equipment = "High Cable Pulley & Rope/Bar",
            primaryMuscles = "Triceps Lateral & Medial Heads",
            secondaryMuscles = "Forearms",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Glue elbows softly against your sides before pressing down.",
                "Extend wrists smoothly down to full lockout and split rope.",
                "Let forearms rise just past 90 degrees without shrugging."
            ),
            mistakes = listOf("Turning pushdown into a shoulder press", "Swinging elbows forward"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "tricep_kickback",
            name = "Tricep Dumbbell Kickback",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.TRICEP_EXTENSION,
            equipment = "Dumbbells or Cable",
            primaryMuscles = "Triceps Brachii",
            secondaryMuscles = "Rear Delts",
            defaultSets = 3,
            defaultReps = "12-15 / side",
            restSeconds = 45,
            formCues = listOf(
                "Hinge flat-backed and keep upper arm locked horizontal along torso.",
                "Extend forearm straight back until arm fully locks and squeeze.",
                "Return smoothly without letting momentum swing the weight."
            ),
            mistakes = listOf("Dropping the elbow low", "Using overly heavy dumbbells"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "close_grip_bench",
            name = "Close-Grip Bench Press",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CHEST_PRESS_ALT,
            equipment = "Barbell & Flat Bench",
            primaryMuscles = "Triceps Brachii",
            secondaryMuscles = "Inner Chest, Front Delts",
            defaultSets = 4,
            defaultReps = "6-10",
            restSeconds = 90,
            formCues = listOf(
                "Grip barbell shoulder-width apart to protect wrists while loading triceps.",
                "Tuck elbows neatly along your ribcage on descent.",
                "Drive upward powerfully into full tricep lockout."
            ),
            mistakes = listOf("Hands placed touching together (wrist strain)", "Flaring elbows outward"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "bench_dips",
            name = "Bench Tricep Dips",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.DIP,
            equipment = "Flat Bench",
            primaryMuscles = "Triceps Brachii",
            secondaryMuscles = "Front Delts, Chest",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Keep palms flat at bench edge with back grazing close to the bench.",
                "Lower until elbows reach ~90 degrees without shrugging.",
                "Press smoothly up through heels of your palms."
            ),
            mistakes = listOf("Hips drifting too far away from bench", "Dropping painfully deep"),
            tempo = "2-1-1-0"
        ),

        // ==================== LEGS & GLUTES ====================
        Exercise(
            id = "barbell_back_squat",
            name = "Barbell Back Squat",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT,
            equipment = "Barbell & Squat Rack",
            primaryMuscles = "Quadriceps, Glutes",
            secondaryMuscles = "Hamstrings, Adductors, Core",
            defaultSets = 4,
            defaultReps = "6-8",
            restSeconds = 150,
            formCues = listOf(
                "Take a big diaphragmatic breath and brace 360 degrees before descending.",
                "Track knees over toes and drop hips until creases pass below knees.",
                "Drive upward smoothly keeping chest proud."
            ),
            mistakes = listOf("Knees caving inward", "Heels lifting off the floor"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "barbell_front_squat",
            name = "Barbell Front Squat",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "Barbell & Squat Rack",
            primaryMuscles = "Quadriceps, Upper Back",
            secondaryMuscles = "Glutes, Core",
            defaultSets = 4,
            defaultReps = "6-8",
            restSeconds = 150,
            formCues = listOf(
                "Rest bar cleanly across front deltoids with high horizontal elbows.",
                "Keep torso very upright as you descend deeply.",
                "Drive elbows upward as you stand to prevent rolling forward."
            ),
            mistakes = listOf("Letting elbows drop", "Collapsing upper back"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "goblet_squat",
            name = "Goblet Squat",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "Dumbbell or Kettlebell",
            primaryMuscles = "Quads, Glutes",
            secondaryMuscles = "Core, Upper Back",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 75,
            formCues = listOf(
                "Cup dumbbell/kettlebell tightly against upper chest.",
                "Sink smoothly between your knees with chest tall.",
                "Push floor away evenly through full mid-foot."
            ),
            mistakes = listOf("Letting weight pull torso forward", "Heels rising"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "smith_machine_squat",
            name = "Smith Machine Squat",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "Smith Machine",
            primaryMuscles = "Quadriceps, Glutes",
            secondaryMuscles = "Hamstrings",
            defaultSets = 3,
            defaultReps = "10-12",
            restSeconds = 90,
            formCues = listOf(
                "Place feet slightly forward of the bar path for upright quad drive.",
                "Lower to parallel with controlled spine neutrality.",
                "Drive steadily upward without snapping knees locked."
            ),
            mistakes = listOf("Feet jammed directly underneath", "Bouncing off bottom"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "bodyweight_squat",
            name = "Air Squat (Bodyweight)",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.SQUAT,
            equipment = "Bodyweight",
            primaryMuscles = "Quads, Glutes",
            secondaryMuscles = "Calves, Core",
            defaultSets = 3,
            defaultReps = "15-20",
            restSeconds = 45,
            formCues = listOf(
                "Feet shoulder-width apart with toes turned out slightly.",
                "Keep arms forward for counterbalance as hips travel back and down.",
                "Stand tall and fully extend hips at the top."
            ),
            mistakes = listOf("Collapsing chest downward", "Shallow depth"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "leg_press",
            name = "Leg Press",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "45° Leg Press Machine",
            primaryMuscles = "Quads, Glutes",
            secondaryMuscles = "Hamstrings",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 90,
            formCues = listOf(
                "Set feet shoulder-width mid-sled and keep lower back pressed into pad.",
                "Lower sled smoothly until knees hit ~90 degrees without tailbone lifting.",
                "Press powerfully while stopping just shy of knee lockout."
            ),
            mistakes = listOf("Locking knees aggressively", "Rounding lower back off seat"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "hack_squat",
            name = "Hack Squat Machine",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "Hack Squat Machine",
            primaryMuscles = "Quadriceps",
            secondaryMuscles = "Glutes",
            defaultSets = 4,
            defaultReps = "8-12",
            restSeconds = 120,
            formCues = listOf(
                "Pin shoulders and spine firmly into back pad before unhooking.",
                "Descend deep with knees tracking over toes.",
                "Drive hard through mid-foot keeping tension in quads."
            ),
            mistakes = listOf("Hips lifting away from pad", "Shortening depth with too much load"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "walking_lunge",
            name = "Dumbbell Walking Lunge",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.LUNGE,
            equipment = "Dumbbells",
            primaryMuscles = "Quads, Glutes",
            secondaryMuscles = "Hamstrings, Stabilizers",
            defaultSets = 3,
            defaultReps = "12 / leg",
            restSeconds = 75,
            formCues = listOf(
                "Take a controlled step forward keeping torso tall and stacked.",
                "Lower back knee gently toward the floor without slamming.",
                "Drive through the front mid-foot into the next step."
            ),
            mistakes = listOf("Walking on a tightrope (feet too narrow)", "Front heel lifting"),
            tempo = "2-1-1-0"
        ),
        Exercise(
            id = "bulgarian_split_squat",
            name = "Bulgarian Split Squat",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.LUNGE_ALT,
            equipment = "Dumbbells & Bench",
            primaryMuscles = "Glutes, Quads",
            secondaryMuscles = "Hamstrings, Adductors",
            defaultSets = 3,
            defaultReps = "10 / leg",
            restSeconds = 90,
            formCues = listOf(
                "Rest rear laces comfortably on bench and hop front foot cleanly forward.",
                "Drop hips down and slightly back keeping knee aligned with toes.",
                "Drive firmly through front heel and glute to rise."
            ),
            mistakes = listOf("Standing too close to bench", "Collapsing front knee inward"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "step_ups",
            name = "Dumbbell Step-Ups",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.LUNGE_ALT,
            equipment = "Dumbbells & Plyo Box/Bench",
            primaryMuscles = "Glutes, Quads",
            secondaryMuscles = "Core, Calves",
            defaultSets = 3,
            defaultReps = "10 / leg",
            restSeconds = 60,
            formCues = listOf(
                "Plant entire lead foot securely on top of box.",
                "Drive up through lead heel without pushing hard off trailing toes.",
                "Lower slowly back to floor keeping hips square."
            ),
            mistakes = listOf("Springing off rear foot", "Box set overly high"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "romanian_deadlift",
            name = "Romanian Deadlift (RDL)",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.DEADLIFT,
            equipment = "Barbell or Dumbbells",
            primaryMuscles = "Hamstrings, Glutes",
            secondaryMuscles = "Lower Back, Forearms",
            defaultSets = 4,
            defaultReps = "8-10",
            restSeconds = 90,
            formCues = listOf(
                "Maintain a soft knee bend and slide hips straight back.",
                "Keep the bar skimming right down your thighs and shins.",
                "Stop at peak hamstring tension and drive hips forward."
            ),
            mistakes = listOf("Turning into a squat", "Rounding upper/lower back"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "leg_curl",
            name = "Lying / Seated Leg Curl",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.LUNGE_ALT,
            equipment = "Leg Curl Machine",
            primaryMuscles = "Hamstrings",
            secondaryMuscles = "Calves",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Align knee pivot directly with machine axis and lock thigh pad snug.",
                "Curl heels fully toward glutes with a 1-second peak squeeze.",
                "Control return smoothly to maintain hamstring stretch."
            ),
            mistakes = listOf("Lifting hips off bench", "Bouncing weight stack"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "barbell_hip_thrust",
            name = "Barbell Hip Thrust / Glute Bridge",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT_ALT,
            equipment = "Barbell, Pad & Bench",
            primaryMuscles = "Gluteus Maximus",
            secondaryMuscles = "Hamstrings, Core",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 90,
            formCues = listOf(
                "Rest shoulder blades cleanly across bench edge with padded bar over hips.",
                "Drive hips straight up until shins are vertical and torso forms flat tabletop.",
                "Squeeze glutes hard while keeping chin tucked softly."
            ),
            mistakes = listOf("Overarching lower back at top", "Feet placed too close or too far"),
            tempo = "2-2-1-0"
        ),
        Exercise(
            id = "standing_calf_raise",
            name = "Standing Calf Raise",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT,
            equipment = "Calf Machine / Step & DBs",
            primaryMuscles = "Gastrocnemius (Calves)",
            secondaryMuscles = "Soleus, Ankle Stabilizers",
            defaultSets = 4,
            defaultReps = "12-20",
            restSeconds = 45,
            formCues = listOf(
                "Sink heels fully below step level for a deep 1-second calf stretch.",
                "Drive all the way up onto balls of feet and squeeze peak.",
                "Avoid bouncing quickly using Achilles tendon elasticity."
            ),
            mistakes = listOf("Half bouncing reps", "Bending knees"),
            tempo = "2-2-2-1"
        ),
        Exercise(
            id = "seated_calf_raise",
            name = "Seated Calf Raise",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.SQUAT,
            equipment = "Seated Calf Raise Machine",
            primaryMuscles = "Soleus (Lower Calf)",
            secondaryMuscles = "Gastrocnemius",
            defaultSets = 3,
            defaultReps = "15-20",
            restSeconds = 45,
            formCues = listOf(
                "Secure knee pads comfortably across lower thighs.",
                "Pause for 1 full second in the deep stretched bottom position.",
                "Lift heels as high as possible cleanly and repeat."
            ),
            mistakes = listOf("Rushing reps", "Incomplete range of motion"),
            tempo = "2-2-2-1"
        ),

        // ==================== CORE & FULL-BODY CONDITIONING ====================
        Exercise(
            id = "forearm_plank",
            name = "Hollow Forearm Plank",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PLANK,
            equipment = "Exercise Mat",
            primaryMuscles = "Transverse & Rectus Abdominis",
            secondaryMuscles = "Glutes, Shoulders",
            defaultSets = 3,
            defaultReps = "45-60s",
            restSeconds = 45,
            formCues = listOf(
                "Tuck pelvis slightly under and squeeze glutes + quads tight.",
                "Push forearms away from the floor to engage upper back.",
                "Breathe calmly through your nose while holding tension."
            ),
            mistakes = listOf("Hips sagging toward floor", "Holding breath"),
            tempo = "ISO HOLD"
        ),
        Exercise(
            id = "dead_bug",
            name = "Dead Bug",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.CRUNCH,
            equipment = "Exercise Mat",
            primaryMuscles = "Deep Core, Stabilizers",
            secondaryMuscles = "Hip Flexors",
            defaultSets = 3,
            defaultReps = "10 / side",
            restSeconds = 45,
            formCues = listOf(
                "Glue lower back flat into the mat with zero gap underneath.",
                "Extend opposite arm and leg slowly hovering above the floor.",
                "Exhale hard as you return without letting ribs flare."
            ),
            mistakes = listOf("Lower back arching off mat", "Rushing limbs rapidly"),
            tempo = "3-1-2-0"
        ),
        Exercise(
            id = "bird_dog",
            name = "Bird-Dog",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PLANK,
            equipment = "Exercise Mat",
            primaryMuscles = "Core, Lumbar Stabilizers",
            secondaryMuscles = "Glutes, Rear Delts",
            defaultSets = 3,
            defaultReps = "10 / side",
            restSeconds = 45,
            formCues = listOf(
                "Start on hands & knees with neutral flat spine.",
                "Extend opposite arm and leg straight out without tilting hips.",
                "Hold 2 full seconds focusing on glute and core stability."
            ),
            mistakes = listOf("Rotating hips open", "Hyperextending lower back"),
            tempo = "2-2-2-0"
        ),
        Exercise(
            id = "cable_crunch",
            name = "Kneeling Cable Crunch",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.CRUNCH,
            equipment = "High Cable Pulley & Rope",
            primaryMuscles = "Rectus Abdominis (Upper/Lower)",
            secondaryMuscles = "Obliques",
            defaultSets = 4,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Hold rope beside temples with hips locked stationary over knees.",
                "Curl ribs downward toward pelvis by rounding spine actively.",
                "Pause and squeeze abs hard at bottom before lifting back up."
            ),
            mistakes = listOf("Sitting hips back onto heels", "Pulling with arms instead of abs"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "bicycle_crunch",
            name = "Controlled Crunch",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.CRUNCH,
            equipment = "Exercise Mat",
            primaryMuscles = "Rectus Abdominis, Obliques",
            secondaryMuscles = "Hip Flexors",
            defaultSets = 3,
            defaultReps = "15-20",
            restSeconds = 45,
            formCues = listOf(
                "Press lower back gently into the mat before lifting shoulders.",
                "Exhale hard at the top squeeze rather than pulling on your neck.",
                "Return smoothly without collapsing to the mat."
            ),
            mistakes = listOf("Yanking neck with hands", "Using fast momentum"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "hanging_leg_raise",
            name = "Hanging Leg Raise",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.LEG_RAISE,
            equipment = "Pull-Up Bar",
            primaryMuscles = "Lower Abs, Hip Flexors",
            secondaryMuscles = "Forearms, Lats",
            defaultSets = 4,
            defaultReps = "10-12",
            restSeconds = 60,
            formCues = listOf(
                "Start from a calm dead hang with zero body sway.",
                "Curl pelvis upward toward your ribs as legs rise past parallel.",
                "Lower slowly to prevent swinging back."
            ),
            mistakes = listOf("Only swinging legs without pelvic tilt", "Kipping for speed"),
            tempo = "2-1-2-0"
        ),
        Exercise(
            id = "russian_twists",
            name = "Russian Twists",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.CRUNCH,
            equipment = "Mat & Optional Plate/KB",
            primaryMuscles = "Obliques, Rectus Abdominis",
            secondaryMuscles = "Hip Flexors",
            defaultSets = 3,
            defaultReps = "20 total",
            restSeconds = 45,
            formCues = listOf(
                "Lean back ~45 degrees with proud chest and braced core.",
                "Rotate shoulders fully side-to-side (not just moving hands).",
                "Control tempo smoothly with steady breathing."
            ),
            mistakes = listOf("Rounding shoulders slumped", "Tapping hands without twisting ribs"),
            tempo = "CONTROLLED"
        ),
        Exercise(
            id = "ab_wheel_plank_roll",
            name = "Power Plank Saw",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PLANK,
            equipment = "Mat or Sliders",
            primaryMuscles = "Core, Rectus Abdominis",
            secondaryMuscles = "Shoulders, Lats",
            defaultSets = 3,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Glide shoulders slightly behind elbows while keeping spine neutral.",
                "Brace hard at the extended point for a full count.",
                "Pull smoothly forward with your abs, not lower back."
            ),
            mistakes = listOf("Arching lower back at full reach", "Rushing reps"),
            tempo = "3-1-1-0"
        ),
        Exercise(
            id = "farmers_carry",
            name = "Farmer's Carry",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.KETTLEBELL_SWING,
            equipment = "Heavy Dumbbells / Kettlebells",
            primaryMuscles = "Grip, Traps, Core",
            secondaryMuscles = "Glutes, Calves, Conditioning",
            defaultSets = 4,
            defaultReps = "40m walk",
            restSeconds = 60,
            formCues = listOf(
                "Pick heavy weights up with flat deadlift posture and proud chest.",
                "Walk crisply with short controlled steps and zero side-to-side sway.",
                "Pack shoulder blades down and brace abs hard the entire walk."
            ),
            mistakes = listOf("Hunching shoulders forward", "Leaning away from heavier side"),
            tempo = "STEADY"
        ),
        Exercise(
            id = "burpee",
            name = "Explosive Burpee",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.BURPEE,
            equipment = "Bodyweight",
            primaryMuscles = "Full Body Conditioning",
            secondaryMuscles = "Chest, Quads, Core, Heart",
            defaultSets = 4,
            defaultReps = "12-15",
            restSeconds = 60,
            formCues = listOf(
                "Drop hands cleanly under shoulders and kick feet back into solid plank.",
                "Lower chest to floor, snap feet forward, and explode vertically.",
                "Land softly with bent knees to absorb force."
            ),
            mistakes = listOf("Snaking back off floor", "Landing stiff-legged"),
            tempo = "HIGH PACE"
        ),
        Exercise(
            id = "kettlebell_swing",
            name = "Kettlebell Swing",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.KETTLEBELL_SWING,
            equipment = "Kettlebell",
            primaryMuscles = "Posterior Chain, Conditioning",
            secondaryMuscles = "Core, Shoulders, Grip",
            defaultSets = 4,
            defaultReps = "15-20",
            restSeconds = 60,
            formCues = listOf(
                "Hinge hips crisply—this is a snap, not a squat.",
                "Float the bell to chest height using pure hip power.",
                "Brace core like a standing plank at the top of every rep."
            ),
            mistakes = listOf("Lifting with arms/shoulders", "Squatting low on the backswing"),
            tempo = "EXPLOSIVE"
        ),
        Exercise(
            id = "jumping_jacks",
            name = "Jumping Jacks",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.JUMPING_JACK,
            equipment = "Bodyweight",
            primaryMuscles = "Cardiovascular Warm-Up",
            secondaryMuscles = "Calves, Deltoids, Core",
            defaultSets = 3,
            defaultReps = "45s",
            restSeconds = 30,
            formCues = listOf(
                "Stay light on the balls of your feet.",
                "Swing arms full range overhead with soft elbows.",
                "Keep a steady rhythmic breathing cadence."
            ),
            mistakes = listOf("Heavy flat-footed landings", "Incomplete arm extension"),
            tempo = "RHYTHMIC"
        ),
        Exercise(
            id = "jump_rope",
            name = "Speed Jump Rope",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.JUMP_ROPE,
            equipment = "Speed Rope",
            primaryMuscles = "Cardio, Calves",
            secondaryMuscles = "Forearms, Core, Coordination",
            defaultSets = 5,
            defaultReps = "60s",
            restSeconds = 45,
            formCues = listOf(
                "Turn the rope primarily from your wrists while elbows stay tucked.",
                "Jump just 1-2 inches off the ground.",
                "Keep gaze forward and posture tall."
            ),
            mistakes = listOf("Flailing arms wide", "Double-jumping too high"),
            tempo = "FAST"
        ),
        Exercise(
            id = "clean_thruster",
            name = "Barbell Thruster",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Barbell",
            primaryMuscles = "Quads, Glutes, Shoulders",
            secondaryMuscles = "Core, Triceps, Cardio Engine",
            defaultSets = 4,
            defaultReps = "8-10",
            restSeconds = 120,
            formCues = listOf(
                "Front-rack bar across deltoids with high elbows.",
                "Hit full squat depth and drive violently upward.",
                "Carry leg momentum directly into an overhead lockout."
            ),
            mistakes = listOf("Pausing between squat and press", "Dropping elbows on descent"),
            tempo = "EXPLOSIVE"
        ),

        // ==================== CARDIO ====================
        Exercise(
            id = "treadmill_steady",
            name = "Treadmill Run / Incline Walk",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.TREADMILL,
            equipment = "Treadmill",
            primaryMuscles = "Cardiovascular Engine, Legs",
            secondaryMuscles = "Glutes, Calves, Core",
            defaultSets = 1,
            defaultReps = "20-30 min",
            restSeconds = 0,
            formCues = listOf(
                "Maintain tall running posture without gripping handrails.",
                "Land gently beneath your hips with quick light cadence.",
                "Use 2–10% incline to burn extra calories with less knee impact."
            ),
            mistakes = listOf("Hanging on console handles", "Overstriding aggressively"),
            tempo = "ZONE 2 / STEADY"
        ),
        Exercise(
            id = "sprint_intervals",
            name = "HIIT Treadmill Sprints",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.ADVANCED,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.SPRINT,
            equipment = "Treadmill / Track",
            primaryMuscles = "Cardiovascular, Quads, Glutes",
            secondaryMuscles = "Hamstrings, Calves, Core",
            defaultSets = 8,
            defaultReps = "30s on / 60s off",
            restSeconds = 60,
            formCues = listOf(
                "Drive arms powerfully from cheek to hip at a 90-degree elbow angle.",
                "Land underneath your center of mass on the mid-foot.",
                "Warm up thoroughly for 5 minutes before peak sprints."
            ),
            mistakes = listOf("Overstriding with heel strike", "Skipping cool-down walk"),
            tempo = "EXPLOSIVE"
        ),
        Exercise(
            id = "stationary_bike",
            name = "Stationary Bike / Cycling",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.TREADMILL,
            equipment = "Spin / Stationary Bike",
            primaryMuscles = "Quads, Heart & Lungs",
            secondaryMuscles = "Glutes, Calves",
            defaultSets = 1,
            defaultReps = "25-30 min",
            restSeconds = 0,
            formCues = listOf(
                "Set seat height so knee has a gentle 20–25° bend at bottom stroke.",
                "Drive smoothly through full pedal circle at 80–95 RPM.",
                "Keep shoulders relaxed away from ears and core gently braced."
            ),
            mistakes = listOf("Seat set too low (knee strain)", "Zero resistance spinning"),
            tempo = "ENDURANCE"
        ),
        Exercise(
            id = "rowing_machine",
            name = "Rowing Machine (Erg)",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.ROW,
            equipment = "Concept2 / Rowing Erg",
            primaryMuscles = "Full Body Cardio, Back, Legs",
            secondaryMuscles = "Biceps, Core, Posterior Chain",
            defaultSets = 4,
            defaultReps = "500m / 2 min",
            restSeconds = 90,
            formCues = listOf(
                "Drive order: Legs → Hips → Arms. Return order: Arms → Hips → Legs.",
                "Keep back flat and pull handle crisply to lower ribs.",
                "Control the recovery forward so your breathing stays rhythmic."
            ),
            mistakes = listOf("Pulling with arms first", "Rounding lower back at catch"),
            tempo = "24–28 SPM"
        ),
        Exercise(
            id = "stair_climber_elliptical",
            name = "Stair Climber / Elliptical",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.CARDIO,
            anim = StickFigureAnim.TREADMILL,
            equipment = "Stair Climber / Elliptical",
            primaryMuscles = "Glutes, Quads, Cardio Engine",
            secondaryMuscles = "Calves, Hamstrings",
            defaultSets = 1,
            defaultReps = "15-25 min",
            restSeconds = 0,
            formCues = listOf(
                "Stand upright with light fingertip touch for balance only.",
                "Push squarely through the full foot on each step/stride.",
                "Keep steady controlled breath and progressive speed levels."
            ),
            mistakes = listOf("Leaning full bodyweight onto rails", "Short choppy steps"),
            tempo = "STEADY BURN"
        )
    )

    val starterRoutines: List<StarterRoutine> = listOf(
        StarterRoutine(
            id = "starter_beginner_full",
            name = "Iron Foundation",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.BEGINNER,
            exerciseIds = listOf("goblet_squat", "push_up", "lat_pulldown", "forearm_plank", "treadmill_steady"),
            restSeconds = 60,
            estimatedMinutes = 35,
            subtitle = "Zero-intimidating full-body builder for Day 1."
        ),
        StarterRoutine(
            id = "starter_chest_power",
            name = "Chest & Press Armor",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("barbell_bench_press", "incline_dumbbell_press", "cable_crossover", "weighted_chest_dip"),
            restSeconds = 90,
            estimatedMinutes = 45,
            subtitle = "Flat, incline, flyes, and dips for complete chest growth."
        ),
        StarterRoutine(
            id = "starter_back_width",
            name = "V-Taper Back Attack",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("deadlift", "lat_pulldown", "seated_cable_row", "face_pulls", "reverse_pec_deck"),
            restSeconds = 105,
            estimatedMinutes = 50,
            subtitle = "Heavy hinge, wide pulldowns, thick rows, and rear delts."
        ),
        StarterRoutine(
            id = "starter_boulder_shoulders",
            name = "Boulder Shoulders",
            focusArea = FocusArea.SHOULDERS,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("arnold_press", "dumbbell_shoulder_press", "lateral_raise_dumbbell", "front_raise", "dumbbell_shrugs"),
            restSeconds = 75,
            estimatedMinutes = 40,
            subtitle = "3D delts hitting front, side, rear heads and traps."
        ),
        StarterRoutine(
            id = "starter_steel_arms",
            name = "Steel Arms (Bi + Tri)",
            focusArea = FocusArea.ARMS,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("barbell_bicep_curl", "hammer_curl", "preacher_curl", "tricep_overhead_extension", "cable_tricep_pushdown", "bench_dips"),
            restSeconds = 60,
            estimatedMinutes = 40,
            subtitle = "Full bicep peak & horseshoe tricep arm blaster."
        ),
        StarterRoutine(
            id = "starter_leg_furnace",
            name = "Heavy Iron Legs & Glutes",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.ADVANCED,
            exerciseIds = listOf("barbell_back_squat", "leg_press", "bulgarian_split_squat", "barbell_hip_thrust", "romanian_deadlift", "standing_calf_raise"),
            restSeconds = 120,
            estimatedMinutes = 60,
            subtitle = "Complete lower-body hypertrophy across quads, hams, glutes & calves."
        ),
        StarterRoutine(
            id = "starter_core_shred",
            name = "Core & Conditioning",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("hanging_leg_raise", "cable_crunch", "russian_twists", "dead_bug", "bird_dog", "farmers_carry", "burpee"),
            restSeconds = 45,
            estimatedMinutes = 35,
            subtitle = "Anti-rotation core stability plus athletic conditioning."
        ),
        StarterRoutine(
            id = "starter_cardio_engine",
            name = "Cardio Engine Builder",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.BEGINNER,
            exerciseIds = listOf("treadmill_steady", "rowing_machine", "stationary_bike", "stair_climber_elliptical"),
            restSeconds = 60,
            estimatedMinutes = 35,
            subtitle = "Conditioning circuit combining treadmill, row, bike & stairs."
        ),
        StarterRoutine(
            id = "starter_push_hypertrophy",
            name = "Push Hypertrophy Mix",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("decline_bench_press", "dumbbell_flyes", "machine_shoulder_press", "lateral_raise_cable", "cable_tricep_pushdown", "close_grip_bench"),
            restSeconds = 75,
            estimatedMinutes = 48,
            subtitle = "Balanced chest, lateral delts, and triceps with distinct pressing angles."
        ),
        StarterRoutine(
            id = "starter_pull_posterior",
            name = "Pull & Posterior Chain",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.ADVANCED,
            exerciseIds = listOf("pull_up", "barbell_bent_row", "dumbbell_single_row", "romanian_deadlift", "leg_curl", "cable_bicep_curl"),
            restSeconds = 90,
            estimatedMinutes = 52,
            subtitle = "Back thickness, hamstrings, and strict biceps in one cohesive session."
        ),
        StarterRoutine(
            id = "starter_upper_power",
            name = "Upper Body Strength",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.ADVANCED,
            exerciseIds = listOf("smith_machine_press", "chin_up", "overhead_barbell_press", "tricep_kickback", "dumbbell_bicep_curl", "ab_wheel_plank_roll"),
            restSeconds = 90,
            estimatedMinutes = 50,
            subtitle = "Compound upper pressing, vertical pulling, arms, and core stability."
        ),
        StarterRoutine(
            id = "starter_athletic_conditioning",
            name = "Athletic Conditioning",
            focusArea = FocusArea.CARDIO,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("clean_thruster", "kettlebell_swing", "walking_lunge", "jump_rope", "jumping_jacks", "sprint_intervals"),
            restSeconds = 45,
            estimatedMinutes = 32,
            subtitle = "Explosive power, agility, unilateral legs, and interval conditioning."
        )
    )

    val quotes: List<MotivationalQuote> = listOf(
        MotivationalQuote(
            "The last three or four reps is what makes the muscle grow. This area of pain divides a champion from someone who is not.",
            "Arnold Schwarzenegger", "7x Mr. Olympia"
        ),
        MotivationalQuote(
            "Everybody wants to be a bodybuilder, but nobody wants to lift no heavy-ass weights.",
            "Ronnie Coleman", "8x Mr. Olympia"
        ),
        MotivationalQuote(
            "If you don't go all out in the gym, you're just making excuses to look the same tomorrow.",
            "Dorian Yates", "6x Mr. Olympia"
        ),
        MotivationalQuote(
            "Stimulate, don't annihilate. Precision, recovery, and consistency forge timeless physiques.",
            "Lee Haney", "8x Mr. Olympia"
        ),
        MotivationalQuote(
            "The mind always fails first, not the body. Train your focus and the iron obeys.",
            "Frank Zane", "3x Mr. Olympia"
        ),
        MotivationalQuote(
            "Show up on the days you feel weakest. Those are the sessions that actually build armor.",
            "Jay Cutler", "4x Mr. Olympia"
        ),
        MotivationalQuote(
            "Strength does not come from what you can do once. It comes from overcoming what you thought you couldn't.",
            "Lou Ferrigno", "Bodybuilding Legend"
        ),
        MotivationalQuote(
            "Discipline is doing what needs to be done even when the barbell feels twice as heavy.",
            "Chris Bumstead", "Classic Physique Icon"
        )
    )

    val badges: List<BadgeItem> = listOf(
        BadgeItem("first_rep", "First Blood", "Complete 1 workout", 1, "workouts"),
        BadgeItem("streak_3", "Ignition", "3-day streak", 3, "streak"),
        BadgeItem("streak_7", "Iron Habit", "7-day streak", 7, "streak"),
        BadgeItem("workouts_10", "Rack Regular", "10 workouts logged", 10, "workouts"),
        BadgeItem("pr_3", "PR Hunter", "Log 3 personal records", 3, "prs"),
        BadgeItem("meal_5", "Macro Master", "Log 5 meals", 5, "meals")
    )

    fun byId(id: String): Exercise? = exercises.firstOrNull { it.id == id }
}
