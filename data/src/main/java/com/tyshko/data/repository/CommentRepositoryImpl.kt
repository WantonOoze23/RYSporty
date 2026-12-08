package com.tyshko.data.repository

import com.tyshko.data.mapper.toDomain
import com.tyshko.data.mapper.toPage
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.api.CommentApi
import com.tyshko.data.remote.dto.CreateCommentRequest
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.repository.CommentRepository

class CommentRepositoryImpl(
    private val commentApi: CommentApi,
    private val urls: ImageUrlResolver
) : CommentRepository {

    override suspend fun getComments(eventId: Long, page: Int, pageSize: Int): AppResult<Page<Comment>> =
        safeApiCall { commentApi.getComments(eventId, page, pageSize).toPage { it.toDomain(urls) } }

    override suspend fun addComment(eventId: Long, content: String): AppResult<Comment> =
        safeApiCall { commentApi.addComment(eventId, CreateCommentRequest(content)).toDomain(urls) }

    override suspend fun deleteComment(eventId: Long, commentId: Long): AppResult<Unit> =
        safeApiCall {
            commentApi.deleteComment(eventId, commentId)
            Unit
        }
}
