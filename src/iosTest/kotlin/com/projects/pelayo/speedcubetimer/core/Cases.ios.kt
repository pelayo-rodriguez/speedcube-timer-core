package com.projects.pelayo.speedcubetimer.core

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
actual fun readCases(name: String): String {
    val dir = getenv("CASES_DIR")?.toKString() ?: error("missing 'CASES_DIR' property")
    return NSString.stringWithContentsOfFile("$dir/$name", NSUTF8StringEncoding, null) ?: error("Can't read $dir/$name")
}
