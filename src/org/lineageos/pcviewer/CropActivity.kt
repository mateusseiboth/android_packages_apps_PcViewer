package org.lineageos.pcviewer

/**
 * Crop requests from other apps (com.android.camera.action.CROP: the avatar picker, contacts). The viewer's
 * own activity opens in a task of its own, from which no result goes back; this one opens in the caller's
 * task, so the crop reaches the app that asked for it.
 */
class CropActivity : MainActivity()
