package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.R
import com.example.data.Exercise
import com.example.data.FocusArea
import com.example.data.StickFigureAnim

data class ExerciseVideoClip(
    @RawRes val videoResId: Int,
    @DrawableRes val posterResId: Int,
    val label: String,
    val categoryTag: String
)

/**
 * Maps every exercise and movement pattern in Jimku Polam to its stitched,
 * full-resolution realistic video clip extracted from both user gym montages (19 HD clips).
 */
object ExerciseVideoAssets {

    @RawRes
    val openingMontageVideoResId: Int = R.raw.jimku_intro_video

    @RawRes
    val openingPhonkAudioResId: Int = R.raw.jimku_phonk_intro

    private val crunchClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_crunch,
        posterResId = R.drawable.ex_poster_crunch,
        label = "Ab Crunch Form",
        categoryTag = "CORE"
    )
    private val chestPressClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_chest_press,
        posterResId = R.drawable.ex_poster_chest_press,
        label = "Chest Press Form",
        categoryTag = "CHEST"
    )
    private val chestPressAltClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_chest_press_v2,
        posterResId = R.drawable.ex_poster_chest_press_v2,
        label = "Incline Press Form",
        categoryTag = "CHEST"
    )
    private val latPulldownClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_lat_pulldown,
        posterResId = R.drawable.ex_poster_lat_pulldown,
        label = "Lat Pulldown Form",
        categoryTag = "BACK"
    )
    private val rowClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_dumbbell_row,
        posterResId = R.drawable.ex_poster_dumbbell_row,
        label = "Dumbbell Row Form",
        categoryTag = "BACK"
    )
    private val shoulderPressClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_shoulder_press,
        posterResId = R.drawable.ex_poster_shoulder_press,
        label = "Overhead Press Form",
        categoryTag = "SHOULDERS"
    )
    private val arnoldPressClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_arnold_press,
        posterResId = R.drawable.ex_poster_arnold_press,
        label = "Arnold Press Form",
        categoryTag = "SHOULDERS"
    )
    private val bicepCurlClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_bicep_curl,
        posterResId = R.drawable.ex_poster_bicep_curl,
        label = "Bicep Curl Form",
        categoryTag = "BICEPS"
    )
    private val hammerCurlClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_hammer_curl,
        posterResId = R.drawable.ex_poster_hammer_curl,
        label = "Hammer Curl Form",
        categoryTag = "BICEPS"
    )
    private val tricepExtensionClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_tricep_extension,
        posterResId = R.drawable.ex_poster_tricep_extension,
        label = "Overhead Tricep Ext.",
        categoryTag = "TRICEPS"
    )
    private val squatClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_squat,
        posterResId = R.drawable.ex_poster_squat,
        label = "Barbell Squat Form",
        categoryTag = "LEGS"
    )
    private val squatAltClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_squat_v2,
        posterResId = R.drawable.ex_poster_squat_v2,
        label = "Squat & Glutes Form",
        categoryTag = "LEGS & GLUTES"
    )
    private val lungeClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_lunge,
        posterResId = R.drawable.ex_poster_lunge,
        label = "Walking Lunge Form",
        categoryTag = "LEGS"
    )
    private val lungeAltClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_lunge_v2,
        posterResId = R.drawable.ex_poster_lunge_v2,
        label = "Split Squat & Lunge",
        categoryTag = "LEGS & GLUTES"
    )
    private val kbSwingClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_kb_swing,
        posterResId = R.drawable.ex_poster_kb_swing,
        label = "Kettlebell Swing Form",
        categoryTag = "FULL BODY"
    )
    private val burpeeClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_burpee,
        posterResId = R.drawable.ex_poster_burpee,
        label = "Explosive Burpee Form",
        categoryTag = "CONDITIONING"
    )
    private val plankClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_plank,
        posterResId = R.drawable.ex_poster_plank,
        label = "Forearm Plank Form",
        categoryTag = "PLANK"
    )
    private val legRaiseClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_leg_raise,
        posterResId = R.drawable.ex_poster_leg_raise,
        label = "Hanging Leg Raise Form",
        categoryTag = "ABS"
    )
    private val treadmillClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_treadmill,
        posterResId = R.drawable.ex_poster_treadmill,
        label = "Cardio Run Form",
        categoryTag = "CARDIO"
    )

    fun clipFor(anim: StickFigureAnim): ExerciseVideoClip = when (anim) {
        StickFigureAnim.BENCH_PRESS -> chestPressClip
        StickFigureAnim.CHEST_PRESS_ALT,
        StickFigureAnim.PUSH_UP,
        StickFigureAnim.DIP -> chestPressAltClip
        StickFigureAnim.LAT_PULLDOWN -> latPulldownClip
        StickFigureAnim.ROW,
        StickFigureAnim.DEADLIFT -> rowClip
        StickFigureAnim.OVERHEAD_PRESS -> shoulderPressClip
        StickFigureAnim.ARNOLD_PRESS -> arnoldPressClip
        StickFigureAnim.CURL -> bicepCurlClip
        StickFigureAnim.HAMMER_CURL -> hammerCurlClip
        StickFigureAnim.TRICEP_EXTENSION -> tricepExtensionClip
        StickFigureAnim.SQUAT -> squatClip
        StickFigureAnim.SQUAT_ALT -> squatAltClip
        StickFigureAnim.LUNGE -> lungeClip
        StickFigureAnim.LUNGE_ALT -> lungeAltClip
        StickFigureAnim.KETTLEBELL_SWING -> kbSwingClip
        StickFigureAnim.BURPEE,
        StickFigureAnim.JUMPING_JACK,
        StickFigureAnim.JUMP_ROPE -> burpeeClip
        StickFigureAnim.PLANK -> plankClip
        StickFigureAnim.CRUNCH -> crunchClip
        StickFigureAnim.LEG_RAISE,
        StickFigureAnim.PULL_UP -> legRaiseClip
        StickFigureAnim.TREADMILL,
        StickFigureAnim.SPRINT -> treadmillClip
    }

    fun clipFor(exercise: Exercise): ExerciseVideoClip = clipFor(exercise.anim)

    fun clipFor(focusArea: FocusArea): ExerciseVideoClip = when (focusArea) {
        FocusArea.CHEST -> chestPressAltClip
        FocusArea.BACK -> latPulldownClip
        FocusArea.SHOULDERS -> arnoldPressClip
        FocusArea.ARMS -> tricepExtensionClip
        FocusArea.LEGS -> squatAltClip
        FocusArea.ABS -> plankClip
        FocusArea.FULL_BODY -> burpeeClip
        FocusArea.CARDIO -> treadmillClip
    }
}
