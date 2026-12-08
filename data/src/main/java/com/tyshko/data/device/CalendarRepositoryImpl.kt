package com.tyshko.data.device

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.event.CalendarEntry
import com.tyshko.domain.repository.CalendarRepository

/** Opens the system calendar with a prefilled event, so no calendar permission is required. */
class CalendarRepositoryImpl(context: Context) : CalendarRepository {

    private val appContext = context.applicationContext

    override suspend fun addToCalendar(entry: CalendarEntry): AppResult<Unit> {
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, entry.title)
            .putExtra(CalendarContract.Events.DESCRIPTION, entry.description)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, entry.location)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, entry.startTime.toEpochMilli())
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, entry.endTime.toEpochMilli())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (intent.resolveActivity(appContext.packageManager) == null) {
            return AppResult.Failure(DomainError.Unknown(ActivityNotFoundException("No calendar app found")))
        }
        return try {
            appContext.startActivity(intent)
            AppResult.Success(Unit)
        } catch (e: ActivityNotFoundException) {
            AppResult.Failure(DomainError.Unknown(e))
        }
    }
}
