package meter

import com.github.davenathanael.meterlog.meter.buildTimestampFromInterval
import com.github.davenathanael.meterlog.meter.parseDate8
import com.github.davenathanael.meterlog.meter.parseDateTime12
import com.github.davenathanael.meterlog.meter.parseDateTime14
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test

class DateTimeTest {

    @Test
    fun `parse Date(8) correctly`() {
        assertEquals(LocalDate(2025, 5, 5), parseDate8("20250505"))

        assertThrows<IllegalArgumentException> { parseDate8("202505059") }
        assertThrows<IllegalArgumentException> { parseDate8("aaaabbbb") }
    }

    @Test
    fun `parse DateTime(12) correctly`() {
        assertEquals(LocalDateTime(2025, 5, 5, 2, 3), parseDateTime12("202505050203"))

        assertThrows<IllegalArgumentException> { parseDateTime12("202505050203999") }
        assertThrows<IllegalArgumentException> { parseDateTime12("aaaabbbbcccc") }
    }

    @Test
    fun `parse DateTime(14) correctly`() {
        assertEquals(LocalDateTime(2025, 5, 5, 2, 3, 4), parseDateTime14("20250505020304"))

        assertThrows<IllegalArgumentException> { parseDateTime14("20250505020304999") }
        assertThrows<IllegalArgumentException> { parseDateTime14("aaaabbbbccccdd") }
    }

    @Test
    fun `builds reading timestamp from interval correctly`() {
        // 2025-05-06 00:00 + (5*2) min = 2025-05-06 00:10
        assertEquals(LocalDateTime(2025, 5, 6, 0, 10, 0),
            buildTimestampFromInterval(LocalDate(2025, 5, 6), 5, 2))

        // 2025-05-06 00:00 + (5*13) min = 2025-05-06 01:05
        assertEquals(LocalDateTime(2025, 5, 6, 1, 5, 0),
            buildTimestampFromInterval(LocalDate(2025, 5, 6), 5, 13))

        // 2025-05-06 00:00 + (5*289) min = 2025-05-07 00:05
        assertEquals(LocalDateTime(2025, 5, 7, 0, 5, 0),
            buildTimestampFromInterval(LocalDate(2025, 5, 6), 5, 289))
    }
}