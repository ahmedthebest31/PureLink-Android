package com.ahmedsamy.purelink.utils

import android.content.Context
import android.content.res.Resources
import com.ahmedsamy.purelink.R

/**
 * Resource lookups that can never crash the app.
 *
 * Android throws [Resources.NotFoundException] from getQuantityString() when the id is not a
 * plurals resource, or when the plural has neither the requested form nor an "other" form.
 * It throws [IllegalFormatException] when the arguments do not match the placeholders. Both
 * happen at runtime on the main thread, and a toast is not worth a process death.
 *
 * Every quantity string in PureLink goes through [quantityText], so a broken or half-translated
 * plural can only cost the wording, never the app.
 */
object SafeResources {

    /**
     * Sample counts that hit every CLDR plural category: zero, one, two, few (3), many (11) and
     * other (100). If the exact count fails, these are tried in order.
     */
    private val FALLBACK_QUANTITIES = intArrayOf(0, 1, 2, 3, 11, 100)

    /** Last resort text when even the fallback resource cannot be read. */
    private const val EMPTY = ""

    fun quantityText(context: Context, resId: Int, quantity: Int, vararg args: Any): String {
        val resources = context.resources
        quantityOrNull(resources, resId, quantity, args)?.let { return it }
        for (fallback in FALLBACK_QUANTITIES) {
            quantityOrNull(resources, resId, fallback, args)?.let { return it }
        }
        return plainOrEmpty(resources, R.string.toast_cleaned)
    }

    fun plainText(context: Context, resId: Int, vararg args: Any): String =
        try {
            if (args.isEmpty()) context.getString(resId) else context.getString(resId, *args)
        } catch (_: Exception) {
            EMPTY
        }

    private fun quantityOrNull(
        resources: Resources,
        resId: Int,
        quantity: Int,
        args: Array<out Any>
    ): String? =
        try {
            resources.getQuantityString(resId, quantity, *args)
        } catch (_: Exception) {
            null
        }

    private fun plainOrEmpty(resources: Resources, resId: Int): String =
        try {
            resources.getString(resId)
        } catch (_: Exception) {
            EMPTY
        }
}
