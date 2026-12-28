package com.mahimmazidul.tiringbiring.core.data.local.mapper

import com.mahimmazidul.tiringbiring.core.data.local.entity.PersonEntity
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import java.time.Instant
import java.time.MonthDay

fun PersonEntity.toDomain(): Person = Person(
    id = id,
    name = name,
    relationship = relationship,
    birthday = toMonthDay(birthdayMonth, birthdayDay),
    birthYear = birthYear,
    anniversary = monthDayOf(anniversaryMonth, anniversaryDay),
    anniversaryYear = anniversaryYear,
    anniversaryLabel = anniversaryLabel,
    lastContactedAt = lastContactedAt?.let(Instant::ofEpochMilli),
    contactCadenceDays = contactCadenceDays,
    accent = PersonAccent.valueOf(accent),
    photoPath = photoPath,
    notes = notes,
    isArchived = isArchived,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
)

fun Person.toEntity(): PersonEntity = PersonEntity(
    id = id,
    name = name,
    relationship = relationship,
    birthdayMonth = birthday?.monthValue,
    birthdayDay = birthday?.dayOfMonth,
    birthYear = birthYear,
    anniversaryMonth = anniversary?.monthValue,
    anniversaryDay = anniversary?.dayOfMonth,
    anniversaryYear = anniversaryYear,
    anniversaryLabel = anniversaryLabel,
    lastContactedAt = lastContactedAt?.toEpochMilli(),
    contactCadenceDays = contactCadenceDays,
    accent = accent.name,
    photoPath = photoPath,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
)

private fun toMonthDay(month: Int?, day: Int?): MonthDay? {
    if (month == null || day == null) return null
    return runCatching { MonthDay.of(month, day) }.getOrNull()
}

/** Two nullable columns, one nullable date — invalid halves are simply not a date. */
private fun monthDayOf(month: Int?, day: Int?): MonthDay? {
    if (month == null || day == null) return null
    return runCatching { MonthDay.of(month, day) }.getOrNull()
}
