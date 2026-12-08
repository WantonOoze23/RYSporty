package com.tyshko.domain.usecase.comment

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.repository.CommentRepository

class GetCommentsUseCase(private val commentRepository: CommentRepository) {
    suspend operator fun invoke(eventId: Long, page: Int = 0, pageSize: Int = DEFAULT_PAGE_SIZE): AppResult<Page<Comment>> =
        commentRepository.getComments(eventId, page.coerceAtLeast(0), pageSize.coerceIn(1, MAX_PAGE_SIZE))

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
        const val MAX_PAGE_SIZE = 50
    }
}
