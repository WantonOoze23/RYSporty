package com.tyshko.data.mapper

import com.tyshko.data.remote.dto.PagedResponse
import com.tyshko.domain.common.Page
import java.time.Instant

internal fun <T, R> PagedResponse<T>.toPage(transform: (T) -> R): Page<R> =
    Page(
        items = items.map(transform),
        page = page,
        size = size,
        total = total,
        hasNext = hasNext
    )

internal fun String.toInstant(): Instant = Instant.parse(this)
