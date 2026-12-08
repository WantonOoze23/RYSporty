package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.comment.Comment

interface CommentRepository {
    suspend fun getComments(eventId: Long, page: Int, pageSize: Int): AppResult<Page<Comment>>
    suspend fun addComment(eventId: Long, content: String): AppResult<Comment>
    suspend fun deleteComment(eventId: Long, commentId: Long): AppResult<Unit>
}
