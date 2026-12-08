package com.tyshko.domain.model.review

data class ReviewDraft(
    /** 1..5 */
    val rating: Int,
    val comment: String? = null
)
