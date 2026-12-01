package org.lineageos.pcviewer.core

/**
 * What an app asks with com.android.camera.action.CROP (the avatar picker, contacts): the box's proportion
 * (aspectX:aspectY) and the size of the image it wants back (outputX by outputY). Each is optional; a value
 * that is missing or not positive is ignored.
 */
data class CropRequest(
    val aspectX: Int? = null,
    val aspectY: Int? = null,
    val outputWidth: Int? = null,
    val outputHeight: Int? = null,
) {
    /** The box's width over its height, when the app fixed it. */
    val ratio: Float?
        get() = if (aspectX != null && aspectY != null) aspectX.toFloat() / aspectY else null

    /** The size to write the crop at, when the app gave both sides. */
    val outputSize: Pair<Int, Int>?
        get() = if (outputWidth != null && outputHeight != null) outputWidth to outputHeight else null

    companion object {
        const val ACTION = "com.android.camera.action.CROP"
        private const val MAX_OUTPUT_SIDE = 4096

        /** [extra] reads an int extra of the intent, null when it is not there. */
        fun of(extra: (String) -> Int?): CropRequest {
            val positive = { name: String -> extra(name)?.takeIf { it > 0 } }
            val side = { name: String -> positive(name)?.coerceAtMost(MAX_OUTPUT_SIDE) }
            return CropRequest(positive("aspectX"), positive("aspectY"), side("outputX"), side("outputY"))
        }
    }
}
