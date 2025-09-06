package com.github.davenathanael.meterlog.meter

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVRecord
import java.io.Reader

/**
 * NEM12Record contains possible record values as described by NEM12 specification and an UnknownRecord.
 */
sealed class NEM12Record {
    data class Header100Record(
        val versionHeader: String,
        val dateTime: LocalDateTime,
        val fromParticipant: String,
        val toParticipant: String
    ) : NEM12Record()

    data class NMI200Record(
        val nmi: String,
        val nmiConfig: String,
        val registerId: String?,
        val nmiSuffix: String,
        val mdmDataStreamIdentifier: String?,
        val meterSerialNumber: String?,
        val uom: String,
        val intervalLength: Int,
        val nextScheduledReadDate: LocalDate?
    ) : NEM12Record()

    data class IntervalData300Record(
        val intervalDate: LocalDate,
        val intervalValues: List<Double>,
        val qualityMethod: String,
        val reasonCode: Int?,
        val reasonDescription: String?,
        val updateDateTime: LocalDateTime?,
        val msatsLoadDateTime: LocalDateTime?
    ) : NEM12Record()

    data class IntervalEvent400Record(
        val startInterval: Int,
        val endInterval: Int,
        val qualityMethod: String,
        val reasonCode: Int?,
        val reasonDescription: String?
    ) : NEM12Record()

    data class B2BDetails500Record(
        val transCode: String,
        val retServiceOrder: String?,
        val readDateTime: LocalDateTime?,
        val indexRead: String?
    ) : NEM12Record()

    data object End900Record : NEM12Record()
    data class UnknownRecord(val content: String) : NEM12Record()
}

/**
 * parseCSV receives an io.Reader instance expected to contain data in CSV format to be parsed into a list of NEM12 records.
 * Throws exceptions when there is any invalid data.
 */
fun parseCSV(input: Reader): Result<List<NEM12Record>> {
    return runCatching {
        val document = CSVParser(input, CSVFormat.DEFAULT.withIgnoreEmptyLines())
        val parsedRecords = document.asIterable()
            .map(::parseRecord)
            .toList()

        validateRecords(parsedRecords)

        parsedRecords
    }
}

fun validateRecords(records: List<NEM12Record>) {
    require(records.size > 2) { "must have more than 2 records" }
    require(records[0] is NEM12Record.Header100Record) { "first record have to be a 100 record" }
    require(records[records.size - 1] is NEM12Record.End900Record) { "last record have to be a 900 record" }

    // TODO: further validations, i.e. 200 records have to be followed by 300 records
}

/**
 * parseRecord reads a single CSVRecord line and parse it to its corresponding NEM12 record type based on the header record.
 * Each record type parsers will parse and validate the input against the specification.
 */
fun parseRecord(record: CSVRecord): NEM12Record {
    val recordType = record.get(0)

    return when (recordType) {
        "100" -> parse100Record(record)
        "200" -> parse200Record(record)
        "300" -> parse300Record(record)
        "400" -> parse400Record(record)
        "500" -> parse500Record(record)
        "900" -> parse900Record(record)
        else -> NEM12Record.UnknownRecord(record.toString())
    }
}

// TODO: add further validations and checks on each parse*00Record functions, e.g. M/R/N fields, allowed enum values (quality flags, those specified in the appendix), etc.

fun parse100Record(record: CSVRecord): NEM12Record.Header100Record {
    require(record.size() == 5) { "invalid record 100: expected length of 5, got ${record.size()} instead" }
    require(record.get(1) == "NEM12") { "VersionHeader have to be NEM12" }
    val versionHeader = record.get(1)
    val dateTime = parseDateTime12(record.get(2))
    val fromParticipant = record.get(3)
    val toParticipant = record.get(4)

    return NEM12Record.Header100Record(
        versionHeader = versionHeader,
        dateTime = dateTime,
        fromParticipant = fromParticipant,
        toParticipant = toParticipant
    )
}

fun parse200Record(record: CSVRecord): NEM12Record.NMI200Record {
    require(record.size() == 10) { "invalid record 200: expected length of 10, got ${record.size()} instead" }
    val nmi = record.get(1)
    val nmiConfig = record.get(2)
    val registerId = record.get(3).ifEmpty { null }
    val nmiSuffix = record.get(4)
    val mdmDataStreamIdentifier = record.get(5).ifEmpty { null }
    val meterSerialNumber = record.get(6).ifEmpty { null }
    val uom = record.get(7)
    val intervalLength = record.get(8).toInt()
    val nextScheduledReadDate = record.get(9).let { if (it.isNotEmpty()) parseDate8(it) else null }

    return NEM12Record.NMI200Record(
        nmi = nmi,
        nmiConfig = nmiConfig,
        registerId = registerId,
        nmiSuffix = nmiSuffix,
        mdmDataStreamIdentifier = mdmDataStreamIdentifier,
        meterSerialNumber = meterSerialNumber,
        uom = uom,
        intervalLength = intervalLength,
        nextScheduledReadDate = nextScheduledReadDate
    )
}

fun parse300Record(record: CSVRecord): NEM12Record.IntervalData300Record {
    val length = record.size()
    require(length > 7) { "invalid record 100: expected length of more than 7, got ${record.size()} instead" }
    val intervalDate = parseDate8(record.get(1))
    val qualityMethod = record.get(length - 5)
    val reasonCode = record.get(length - 4).toIntOrNull()
    val reasonDescription = record.get(length - 3).ifEmpty { null }
    val updateDateTime = record.get(length - 2).let { if (it.isNotEmpty()) parseDateTime14(it) else null }
    val msatsLoadDateTime = record.get(length - 1).let { if (it.isNotEmpty()) parseDateTime14(it) else null }

    val intervalValues = mutableListOf<Double>()
    for (i in 2..length - 6) {
        intervalValues.add(record.get(i).toDouble())
    }

    return NEM12Record.IntervalData300Record(
        intervalDate = intervalDate,
        intervalValues = intervalValues,
        qualityMethod = qualityMethod,
        reasonCode = reasonCode,
        reasonDescription = reasonDescription,
        updateDateTime = updateDateTime,
        msatsLoadDateTime = msatsLoadDateTime
    )
}

fun parse400Record(record: CSVRecord): NEM12Record.IntervalEvent400Record {
    require(record.size() == 6) { "invalid record 400: expected length of 6, got ${record.size()} instead" }
    val startInterval = record.get(1).toInt()
    val endInterval = record.get(2).toInt()
    val qualityMethod = record.get(3)
    val reasonCode = record.get(4).toIntOrNull()
    val reasonDescription = record.get(5).ifEmpty { null }

    return NEM12Record.IntervalEvent400Record(
        startInterval = startInterval,
        endInterval = endInterval,
        qualityMethod = qualityMethod,
        reasonCode = reasonCode,
        reasonDescription = reasonDescription
    )
}

fun parse500Record(record: CSVRecord): NEM12Record.B2BDetails500Record {
    require(record.size() == 5) { "invalid record 500: expected length of 5, got ${record.size()} instead" }
    val transCode = record.get(1)
    val retServiceOrder = record.get(2).ifEmpty { null }
    val readDateTime = record.get(3).let { if (it.isNotEmpty()) parseDateTime14(it) else null }
    val indexRead = record.get(4)

    return NEM12Record.B2BDetails500Record(
        transCode = transCode,
        retServiceOrder = retServiceOrder,
        readDateTime = readDateTime,
        indexRead = indexRead
    )
}

fun parse900Record(record: CSVRecord): NEM12Record.End900Record {
    require(record.size() == 1) { "invalid record 900: expected length of 1, got ${record.size()} instead" }

    return NEM12Record.End900Record
}
