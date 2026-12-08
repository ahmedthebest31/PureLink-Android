package com.ahmedsamy.purelink.utils

import java.net.URI

/**
 * Turns a cloud share link into a direct download link by rewriting the URL itself.
 *
 * Only patterns that can be pointed at a source are implemented:
 *  - Dropbox: the dl=1 query parameter, documented at help.dropbox.com/share/force-download.
 *  - OneDrive (personal and work/school) and SharePoint: the download=1 query parameter on a
 *    share link, which is the behaviour Microsoft support answers describe for these links.
 *  - Google Drive: the /uc?export=download&id=... form the Go core already produces.
 *
 * Nothing here touches the network, and a link that is not a supported share link is left alone.
 */
object CloudBoost {

    private val driveFileId = Regex("/file/d/([^/?#]+)")

    /** Returns the rewritten URL, or null when the link is not a supported share link. */
    fun boost(url: String): String? {
        val host = hostOf(url) ?: return null
        val boosted = when {
            host.contains("dropbox.com") -> setQueryParam(url, "dl", "1")
            host == "drive.google.com" -> boostDrive(url)
            host == "1drv.ms" || host.endsWith(".1drv.ms") -> setQueryParam(url, "download", "1")
            host == "onedrive.live.com" || host.endsWith(".onedrive.live.com") -> setQueryParam(url, "download", "1")
            host.contains(".sharepoint.com") -> setQueryParam(url, "download", "1")
            else -> null
        }
        return if (boosted != null && boosted != url) boosted else null
    }

    private fun hostOf(url: String): String? = try {
        URI(url).host?.lowercase()
    } catch (_: Exception) {
        null
    }

    /**
     * drive.google.com/file/d/<id>/view becomes drive.google.com/uc?export=download&id=<id>,
     * the same shape the Go core builds.
     */
    private fun boostDrive(url: String): String? {
        val match = driveFileId.find(url) ?: return null
        val id = match.groupValues[1]
        if (id.isEmpty()) return null
        val root = url.substringBefore("/file/")
        if (root.isEmpty()) return null
        return "$root/uc?export=download&id=$id"
    }

    /**
     * Sets one query parameter without re-encoding the rest of the URL, so signed links such as
     * Dropbox's rlkey or OneDrive's authkey keep working exactly as they were.
     */
    private fun setQueryParam(url: String, key: String, value: String): String {
        val fragmentIndex = url.indexOf('#')
        val withoutFragment = if (fragmentIndex >= 0) url.substring(0, fragmentIndex) else url
        val fragment = if (fragmentIndex >= 0) url.substring(fragmentIndex) else ""
        val queryIndex = withoutFragment.indexOf('?')
        val path = if (queryIndex >= 0) withoutFragment.substring(0, queryIndex) else withoutFragment
        val query = if (queryIndex >= 0) withoutFragment.substring(queryIndex + 1) else ""
        val pairs = if (query.isEmpty()) mutableListOf() else query.split('&').toMutableList()
        var replaced = false
        for (i in pairs.indices) {
            val name = pairs[i].substringBefore('=')
            if (name.equals(key, ignoreCase = true)) {
                pairs[i] = "$key=$value"
                replaced = true
            }
        }
        if (!replaced) pairs.add("$key=$value")
        return path + "?" + pairs.joinToString("&") + fragment
    }
}
