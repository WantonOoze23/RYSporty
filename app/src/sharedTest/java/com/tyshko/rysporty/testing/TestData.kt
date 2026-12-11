package com.tyshko.rysporty.testing

import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.model.user.UserShort
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object TestData {
    val KYIV = GeoPoint(50.4501, 30.5234)

    fun inDays(days: Long): Instant = Instant.now().plus(days, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MINUTES)

    fun user(id: Long = 1, firstName: String = "Олена", lastName: String = "Тренерка", nickname: String = "olena") =
        UserShort(id = id, firstName = firstName, lastName = lastName, nickname = nickname, avatarUrl = null)

    fun profile(
        id: Long = 1,
        relation: RelationStatus = RelationStatus.SELF,
        friendshipId: Long? = null,
        nickname: String = "olena"
    ) = UserProfile(
        id = id,
        firstName = "Олена",
        lastName = "Тренерка",
        nickname = nickname,
        age = 25,
        birthDate = if (relation == RelationStatus.SELF) LocalDate.now().minusYears(25) else null,
        avatarUrl = null,
        email = if (relation == RelationStatus.SELF) "olena@test.com" else null,
        phone = null,
        registeredAt = Instant.parse("2026-11-01T10:00:00Z"),
        createdEventsCount = 3,
        participatedEventsCount = 5,
        friendsCount = 2,
        averageRating = 4.5,
        reviewsCount = 4,
        relation = relation,
        friendshipId = friendshipId
    )

    fun card(
        id: Long = 1,
        title: String = "Ранкова пробіжка",
        status: EventStatus = EventStatus.ACTIVE,
        isJoined: Boolean = false,
        isBookmarked: Boolean = false,
        startTime: Instant = inDays(2)
    ) = EventCard(
        id = id,
        title = title,
        shortDescription = "5 км легким темпом",
        sportType = SportType.RUNNING,
        environment = EventEnvironment.OUTDOOR,
        difficulty = DifficultyLevel.BEGINNER,
        startTime = startTime,
        durationMinutes = 60,
        address = "Майдан Незалежності",
        status = status,
        participantsCount = 3,
        maxParticipants = 10,
        distanceKm = 0.5,
        coverPhotoUrl = null,
        isJoined = isJoined,
        isBookmarked = isBookmarked
    )

    fun details(
        id: Long = 1,
        title: String = "Ранкова пробіжка",
        status: EventStatus = EventStatus.ACTIVE,
        isJoined: Boolean = false,
        isCreator: Boolean = false,
        canReview: Boolean = false,
        participantsCount: Int = 3,
        startTime: Instant = inDays(2)
    ) = EventDetails(
        id = id,
        title = title,
        description = "Легкий темп, 5 км. Збір біля фонтану.",
        sportType = SportType.RUNNING,
        environment = EventEnvironment.OUTDOOR,
        difficulty = DifficultyLevel.BEGINNER,
        startTime = startTime,
        durationMinutes = 60,
        location = GeoPoint(50.4547, 30.5238),
        address = "Майдан Незалежності",
        minAge = null,
        maxAge = null,
        maxParticipants = 10,
        status = status,
        participantsCount = participantsCount,
        photos = emptyList(),
        weather = null,
        creator = user(id = 10, firstName = "Богдан", nickname = "bohdan"),
        participants = listOf(user(id = 10, firstName = "Богдан", nickname = "bohdan")),
        commentsCount = 2,
        distanceKm = 0.5,
        isJoined = isJoined,
        isBookmarked = false,
        isCreator = isCreator,
        canReview = canReview,
        createdAt = Instant.parse("2026-12-01T10:00:00Z")
    )

    fun mapPoint(id: Long = 1) = EventMapPoint(
        id = id,
        title = "Ранкова пробіжка",
        sportType = SportType.RUNNING,
        status = EventStatus.ACTIVE,
        location = GeoPoint(50.4547, 30.5238),
        startTime = inDays(2)
    )

    fun comment(id: Long = 1, content: String = "Буду!", author: UserShort = user(id = 20, firstName = "Дарина")) =
        Comment(
            id = id,
            content = content,
            createdAt = Instant.parse("2026-12-05T10:00:00Z"),
            author = author,
            canDelete = true
        )
}
