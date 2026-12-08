package com.tyshko.domain.usecase.comment

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.repository.CommentRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ifValid

class AddCommentUseCase(
    private val commentRepository: CommentRepository,
    private val validator: EventValidator
) {
    suspend operator fun invoke(eventId: Long, content: String): AppResult<Comment> {
        val text = content.trim()
        return validator.validateComment(text).ifValid { commentRepository.addComment(eventId, text) }
    }
}
