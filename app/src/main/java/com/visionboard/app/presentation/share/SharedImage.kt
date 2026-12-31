package com.visionboard.app.presentation.share

/**
 * Whether a shared item may be copied into the board. Any app can send one, so file paths and
 * this app's own content are refused: either could be used to pull private data into a picture.
 */
fun isAcceptableShare(scheme: String?, authority: String?, type: String?, ownPackage: String): Boolean {
    if (scheme != "content" || authority == null) return false
    if (type?.startsWith("image/") != true) return false
    // An authority may be prefixed with a user id, as in "0@name".
    val name = authority.substringAfterLast('@')
    return name != ownPackage && !name.startsWith("$ownPackage.")
}
