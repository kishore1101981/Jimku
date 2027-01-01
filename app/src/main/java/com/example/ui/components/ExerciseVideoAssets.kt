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
 * Maps every exercise and focus area in Jimku Polam exclusively to the new
 * monochrome anime gym montage and its smooth ping-pong extracted form loops.
 */
object ExerciseVideoAssets {

    @RawRes
    val openingMontageVideoResId: Int = R.raw.jimku_intro_video

    @RawRes
    val openingPhonkAudioResId: Int = R.raw.jimku_phonk_intro

    @DrawableRes
    val introPosterResId: Int = R.drawable.ex_poster_anime_intro

    private val inclinePressClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_incline_press,
        posterResId = R.drawable.ex_poster_incline_press,
        label = "Incline Dumbbell Press",
        categoryTag = "CHEST"
    )
    private val latPulldownClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_lat_pulldown,
        posterResId = R.drawable.ex_poster_lat_pulldown,
        label = "Lat Pulldown Form",
        categoryTag = "BACK"
    )
    private val shoulderPressClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_shoulder_press,
        posterResId = R.drawable.ex_poster_shoulder_press,
        label = "Dumbbell Shoulder Press",
        categoryTag = "SHOULDERS"
    )
    private val bicepCurlClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_bicep_curl,
        posterResId = R.drawable.ex_poster_bicep_curl,
        label = "Dumbbell Bicep Curl",
        categoryTag = "ARMS"
    )
    private val lungeClip = ExerciseVideoClip(
        videoResId = R.raw.ex_vid_lunge,
        posterResId = R.drawable.ex_poster_lunge,
        label = "Dumbbell Lunge Form",
        categoryTag = "LEGS"
    )
    private val fullMontageClip = ExerciseVideoClip(
        videoResId = R.raw.jimku_intro_video,
        posterResId = R.drawable.ex_poster_anime_intro,
        label = "Full Anime Gym Circuit",
        categoryTag = "FULL BODY"
    )

    fun clipFor(anim: StickFigureAnim): ExerciseVideoClip = when (anim) {
        StickFigureAnim.BENCH_PRESS,
        StickFigureAnim.CHEST_PRESS_ALT,
        StickFigureAnim.PUSH_UP,
        StickFigureAnim.DIP -> inclinePressClip
        StickFigureAnim.LAT_PULLDOWN,
        StickFigureAnim.ROW,
        StickFigureAnim.DEADLIFT,
        StickFigureAnim.PULL_UP -> latPulldownClip
        StickFigureAnim.OVERHEAD_PRESS,
        StickFigureAnim.ARNOLD_PRESS -> shoulderPressClip
        StickFigureAnim.CURL,
        StickFigureAnim.HAMMER_CURL,
        StickFigureAnim.TRICEP_EXTENSION -> bicepCurlClip
        StickFigureAnim.SQUAT,
        StickFigureAnim.SQUAT_ALT,
        StickFigureAnim.LUNGE,
        StickFigureAnim.LUNGE_ALT -> lungeClip
        StickFigureAnim.KETTLEBELL_SWING,
        StickFigureAnim.BURPEE,
        StickFigureAnim.JUMPING_JACK,
        StickFigureAnim.JUMP_ROPE,
        StickFigureAnim.PLANK,
        StickFigureAnim.CRUNCH,
        StickFigureAnim.LEG_RAISE,
        StickFigureAnim.TREADMILL,
        StickFigureAnim.SPRINT -> fullMontageClip
    }

    fun clipFor(exercise: Exercise): ExerciseVideoClip = clipFor(exercise.anim)

    fun clipFor(focusArea: FocusArea): ExerciseVideoClip = when (focusArea) {
        FocusArea.CHEST -> inclinePressClip
        FocusArea.BACK -> latPulldownClip
        FocusArea.SHOULDERS -> shoulderPressClip
        FocusArea.ARMS -> bicepCurlClip
        FocusArea.LEGS -> lungeClip
        FocusArea.ABS,
        FocusArea.FULL_BODY,
        FocusArea.CARDIO -> fullMontageClip
    }
}
