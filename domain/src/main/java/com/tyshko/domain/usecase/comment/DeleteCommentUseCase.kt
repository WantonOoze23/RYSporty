package com.tyshko.domain.usecase.comment

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.repository.CommentRepository

class DeleteCommentUseCase(private val commentRepository: CommentRepository) {
    suspend operator fun invoke(eventId: Long, commentId: Long): AppResult<Unit> =
        commentRepository.deleteComment(eventId, commentId)
}
