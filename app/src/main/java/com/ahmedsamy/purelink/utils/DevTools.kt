package com.ahmedsamy.purelink.utils

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * The two developer tools that survived the scope review: percent-encoding and decoding.
 * Both are pure string work and never touch the network.
 */
object DevTools {

    fun urlEncode(input: String): String = URLEncoder.encode(input, "UTF-8")

    fun urlDecode(input: String): String? = try {
        URLDecoder.decode(input, "UTF-8")
    } catch (_: Exception) {
        null
    }
}
