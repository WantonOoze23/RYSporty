package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.CommentDto
import com.tyshko.domain.model.comment.Comment

internal fun CommentDto.toDomain(urls: ImageUrlResolver) = Comment(
    id = id,
    content = content,
    createdAt = createdAt.toInstant(),
    author = author.toDomain(urls),
    canDelete = canDelete
)
