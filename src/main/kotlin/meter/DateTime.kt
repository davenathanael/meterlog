package com.github.davenathanael.meterlog.meter

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

val date8Format = LocalDate.Format {
    year()
    monthNumber()
    day()
}

val dateTime12Format = LocalDateTime.Format {
    year()
    monthNumber()
    day()
    hour()
    minute()
}

val dateTime14Format = LocalDateTime.Format {
    year()
    monthNumber()
    day()
    hour()
    minute()
    second()
}

/**
 * parseDate8 returns a valid LocalDate instance if input is formatted with Date(8) explained in 3.3.2. section of
 * METER DATA FILE FORMAT SPECIFICATION NEM12 & NEM13
 *
 * Date(8): YYYYMMDD, e.g. 20250508
 */
fun parseDate8(input: String): LocalDate {
    require(input.length == 8) { "length should be 8" }

    return date8Format.parse(input)
}

/**
 * parseDateTime12 returns a valid LocalDate instance if input is formatted with DateTime(12) explained in 3.3.2. section of
 * METER DATA FILE FORMAT SPECIFICATION NEM12 & NEM13
 *
 * Date(8): YYYYMMDDhhmm, e.g. 202505081213
 */
fun parseDateTime12(input: String): LocalDateTime {
    require(input.length == 12) { "length should be 12" }

    return dateTime12Format.parse(input)
}


/**
 * parseDateTime14 returns a valid LocalDate instance if input is formatted with DateTime(14) explained in 3.3.2. section of
 * METER DATA FILE FORMAT SPECIFICATION NEM12 & NEM13
 *
 * Date(8): YYYYMMDDhhmmss, e.g. 20250508121314
 */
fun parseDateTime14(input: String): LocalDateTime {
    require(input.length == 14) { "length should be 14" }

    return dateTime14Format.parse(input)
}