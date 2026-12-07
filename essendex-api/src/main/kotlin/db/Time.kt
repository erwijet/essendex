package dev.holewinski.essendex.db

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

fun Instant.toUtc(): OffsetDateTime = atOffset(ZoneOffset.UTC)
