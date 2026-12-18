package com.ruzhan.app.events

data class EventCategory(
    val id: String,
    val name: String,
    val colorArgb: Int,
    val isBuiltIn: Boolean,
    val sortOrder: Int,
)

enum class CategoryValidationError {
    EMPTY_NAME,
    NAME_TOO_LONG,
    DUPLICATE_NAME,
    BUILT_IN_PROTECTED,
    NOT_FOUND,
    INVALID_REASSIGNMENT,
}

sealed interface CategoryWriteResult {
    data class Saved(val category: EventCategory) : CategoryWriteResult
    data class Rejected(val error: CategoryValidationError) : CategoryWriteResult
}

object BuiltInCategories {
    const val PERSONAL_ID = "personal"
    const val WORK_ID = "work"
    const val FAMILY_ID = "family"
    const val MAX_NAME_LENGTH = 32
}
