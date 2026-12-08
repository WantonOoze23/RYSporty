package com.tyshko.domain.usecase.user

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.UserRepository
import com.tyshko.domain.validation.ValidationRules

/** Queries shorter than 2 characters return an empty list without calling the server. */
class SearchUsersUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(query: String): AppResult<List<UserShort>> {
        val trimmed = query.trim()
        if (trimmed.length < ValidationRules.SEARCH_MIN) return AppResult.Success(emptyList())
        return userRepository.searchUsers(trimmed)
    }
}
