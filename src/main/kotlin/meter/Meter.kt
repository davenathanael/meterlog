package com.github.davenathanael.meterlog.meter

import kotlinx.datetime.LocalDateTime

/**
 * NewMeterReading represents a meter consumption reading of a NMI for a given time.
 */
data class NewMeterReading(
    val nmi: String,
    val timestamp: LocalDateTime,
    val consumption: Double
)

/**
 * fromNEM12Records converts NEM12 records (200s, 300s) into a list of NewMeterReading.
 * This function takes into consideration the NMIs and timestamps for each meter reading.
 */
fun fromNEM12Records(records: List<NEM12Record>): List<NewMeterReading> {
    val result = mutableListOf<NewMeterReading>()

    var nmi = ""
    var intervalLength = 0
    for (record in records) {
        if (record is NEM12Record.NMI200Record) {
            nmi = record.nmi
            intervalLength = record.intervalLength
            continue
        }

        if (record is NEM12Record.IntervalData300Record) {
            for ((index, consumption) in record.intervalValues.withIndex()) {
                val timestamp = buildTimestampFromInterval(record.intervalDate, intervalLength, index)

                result.add(NewMeterReading(nmi = nmi, timestamp = timestamp, consumption = consumption))
            }
        }
    }

    return result
}

