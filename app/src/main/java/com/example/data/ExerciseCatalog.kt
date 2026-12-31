package com.example.data

object ExerciseCatalog {

    val exercises: List<Exercise> = listOf(
        // ---- CHEST ----
        Exercise(
            id = "barbell_bench_press",
            name = "Barbell Bench Press",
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
            id = "incline_dumbbell_press",
            name = "Incline Dumbbell Press",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.BENCH_PRESS,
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
            id = "weighted_chest_dip",
            name = "Weighted Parallel Dip",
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
        Exercise(
            id = "overhead_barbell_press",
            name = "Overhead Barbell Press",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            category = ExerciseCategory.WEIGHTLIFTING,
            anim = StickFigureAnim.OVERHEAD_PRESS,
            equipment = "Barbell",
            primaryMuscles = "Anterior Deltoids, Upper Chest",
            secondaryMuscles = "Triceps, Core Stabilizers",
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

        // ---- BACK ----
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
            id = "barbell_bicep_curl",
            name = "Strict Barbell Curl",
            focusArea = FocusArea.BACK,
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

        // ---- LEGS ----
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
            id = "bodyweight_squat",
            name = "Air Squat",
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
            id = "romanian_deadlift",
            name = "Romanian Deadlift",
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
            id = "sprint_intervals",
            name = "HIIT Treadmill Sprints",
            focusArea = FocusArea.LEGS,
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

        // ---- ABS ----
        Exercise(
            id = "forearm_plank",
            name = "Hollow Forearm Plank",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.BODYWEIGHT,
            anim = StickFigureAnim.PLANK,
            equipment = "Exercise Mat",
            primaryMuscles = "Transverse Abdominis, Rectus Abdominis",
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

        // ---- FULL BODY / CARDIO ----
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
        )
    )

    val starterRoutines: List<StarterRoutine> = listOf(
        StarterRoutine(
            id = "starter_beginner_full",
            name = "Iron Foundation",
            focusArea = FocusArea.FULL_BODY,
            level = DifficultyLevel.BEGINNER,
            exerciseIds = listOf("bodyweight_squat", "push_up", "dumbbell_single_row", "forearm_plank", "jumping_jacks"),
            restSeconds = 60,
            estimatedMinutes = 35,
            subtitle = "Zero-intimidating full-body builder for Day 1."
        ),
        StarterRoutine(
            id = "starter_chest_power",
            name = "Chest & Press Armor",
            focusArea = FocusArea.CHEST,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("barbell_bench_press", "incline_dumbbell_press", "overhead_barbell_press", "push_up"),
            restSeconds = 90,
            estimatedMinutes = 45,
            subtitle = "Compound pressing strength with upper-pec focus."
        ),
        StarterRoutine(
            id = "starter_back_width",
            name = "V-Taper Back Attack",
            focusArea = FocusArea.BACK,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("deadlift", "pull_up", "barbell_bent_row", "barbell_bicep_curl"),
            restSeconds = 105,
            estimatedMinutes = 50,
            subtitle = "Heavy hinge, vertical pull, and arm finisher."
        ),
        StarterRoutine(
            id = "starter_leg_furnace",
            name = "Heavy Iron Legs",
            focusArea = FocusArea.LEGS,
            level = DifficultyLevel.ADVANCED,
            exerciseIds = listOf("barbell_back_squat", "romanian_deadlift", "walking_lunge", "sprint_intervals"),
            restSeconds = 120,
            estimatedMinutes = 55,
            subtitle = "Brutal lower-body strength plus HIIT finishers."
        ),
        StarterRoutine(
            id = "starter_core_shred",
            name = "Six-Pack & Engine",
            focusArea = FocusArea.ABS,
            level = DifficultyLevel.INTERMEDIATE,
            exerciseIds = listOf("hanging_leg_raise", "ab_wheel_plank_roll", "bicycle_crunch", "burpee", "jump_rope"),
            restSeconds = 45,
            estimatedMinutes = 30,
            subtitle = "Core bracing and high-output cardio intervals."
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
