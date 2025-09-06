package com.github.davenathanael.meterlog

import com.github.davenathanael.meterlog.meter.NewMeterReading
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.statements.buildStatement
import org.jetbrains.exposed.v1.datetime.timestamp
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.ExperimentalTime

object DbSettings {
    val db by lazy {
        Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver")
    }
}

@OptIn(ExperimentalTime::class)
object MeterReadingsTable : Table(name = "meter_readings") {
    val id = uuid("id").autoGenerate()
    val nmi = varchar("nmi", 10)
    val timestamp = timestamp("timestamp")
    val consumption = decimal(
        "consumption",
        5,
        4
    ) // TODO: find a way to represent PostgreSQL's "unconstrained numeric" data type, without specifying precision and scale. read: https://www.postgresql.org/docs/current/datatype-numeric.html
    override val primaryKey = PrimaryKey(id, name = "meter_readings_pk")

    init {
        uniqueIndex("meter_readings_unique_consumption", nmi, timestamp)
    }
}

@OptIn(ExperimentalTime::class)
fun generateInsertStatements(db: Database, readings: List<NewMeterReading>): List<String> {
    val insertBatchSize = 30
    return readings.chunked(insertBatchSize).flatMap { chunk ->
        transaction(db = db) {
            // TODO: find out how to include/print the start transaction; commit; statements for each chunk
            chunk.map { toInsert ->
                val insertReadings = buildStatement {
                    // shouldReturnGeneratedValues = false -> read: https://www.jetbrains.com/help/exposed/dsl-crud-operations.html#batch-insert
                    MeterReadingsTable.insert {
                        it[MeterReadingsTable.nmi] = toInsert.nmi
                        it[MeterReadingsTable.timestamp] = toInsert.timestamp.toInstant(TimeZone.UTC)
                        it[MeterReadingsTable.consumption] = toInsert.consumption.toBigDecimal()
                    }
                }

                insertReadings.prepareSQL(this, prepared = false)
            }

        }

    }
        .toList()
}

// TODO: make batched/bulk insert work with PostgreSQL
//@OptIn(ExperimentalTime::class)
//fun generateBatchedInsertStatements(db: Database, readings: List<NewMeterReading>): List<String> {
//    val insertBatchSize = 30
//    return readings.chunked(insertBatchSize).map { toInsert ->
//        val insertReadings = buildStatement {
//            // shouldReturnGeneratedValues = false -> read: https://www.jetbrains.com/help/exposed/dsl-crud-operations.html#batch-insert
//            MeterReadingsTable.batchInsert(
//                toInsert,
//                shouldReturnGeneratedValues = false
//            ) { (nmi, timestamp, consumption) ->
//                it[MeterReadingsTable.nmi] = nmi
//                it[MeterReadingsTable.timestamp] = timestamp.toInstant(TimeZone.UTC)
//                it[MeterReadingsTable.consumption] = consumption.toBigDecimal()
//            }
//        }
//
//        insertReadings.prepareSQL(DbSettings.db, prepared = false)
//    }
//        .toList()
//}

