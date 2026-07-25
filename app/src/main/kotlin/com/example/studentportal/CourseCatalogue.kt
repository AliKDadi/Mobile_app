package com.example.studentportal

import android.content.Context

/**
 * Single source of truth for the department course catalogue.
 *
 * The names and their detail lines live in res/values/arrays.xml as two
 * parallel string-array resources, keeping them with the other project
 * resources rather than hardcoded in Kotlin. This object reads them once
 * and caches the result.
 *
 * Declared as an `object` — Kotlin's singleton. There is exactly one instance,
 * created lazily on first use, which is why no constructor is needed.
 */
object CourseCatalogue {

    private var cachedNames: Array<String>? = null
    private var cachedDetails: Array<String>? = null

    /** Course names, loaded from resources on first call. */
    fun courses(context: Context): Array<String> {
        return cachedNames ?: context.resources
            .getStringArray(R.array.department_courses)
            .also { cachedNames = it }
    }

    /**
     * Detail lines, in the same order as [courses].
     * Index n in this array describes index n in the names array.
     */
    fun details(context: Context): Array<String> {
        return cachedDetails ?: context.resources
            .getStringArray(R.array.department_course_details)
            .also { cachedDetails = it }
    }
}
