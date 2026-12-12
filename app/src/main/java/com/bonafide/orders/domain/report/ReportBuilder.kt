package com.bonafide.orders.domain.report

import com.bonafide.orders.domain.model.BatchSummary
import com.bonafide.orders.domain.model.BreakdownRow
import com.bonafide.orders.domain.model.ItemSale
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.ReportPeriod
import com.bonafide.orders.domain.model.SalesReport
import com.bonafide.orders.domain.model.BowlSize
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

object ReportRange {
    /** [from, to) in epoch millis for the day / month / year containing [date]. */
    fun of(period: ReportPeriod, date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val start = startDate(period, date)
        val end = when (period) {
            ReportPeriod.DAILY -> start.plusDays(1)
            ReportPeriod.MONTHLY -> start.plusMonths(1)
            ReportPeriod.YEARLY -> start.plusYears(1)
        }
        return start.atStartOfDay(zone).toInstant().toEpochMilli() to end.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun startDate(period: ReportPeriod, date: LocalDate): LocalDate = when (period) {
        ReportPeriod.DAILY -> date
        ReportPeriod.MONTHLY -> date.withDayOfMonth(1)
        ReportPeriod.YEARLY -> date.withDayOfYear(1)
    }

    fun shift(period: ReportPeriod, date: LocalDate, steps: Long): LocalDate = when (period) {
        ReportPeriod.DAILY -> date.plusDays(steps)
        ReportPeriod.MONTHLY -> date.plusMonths(steps)
        ReportPeriod.YEARLY -> date.plusYears(steps)
    }

    fun label(period: ReportPeriod, date: LocalDate): String {
        val pattern = when (period) {
            ReportPeriod.DAILY -> "dd MMM yyyy"
            ReportPeriod.MONTHLY -> "MMMM yyyy"
            ReportPeriod.YEARLY -> "yyyy"
        }
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
}

/** Pure function of orders + menu: no Android, no database. */
class BuildSalesReportUseCase @Inject constructor() {
    operator fun invoke(
        period: ReportPeriod,
        date: LocalDate,
        orders: List<Order>,
        menu: List<MenuItem>,
        stock: BatchSummary?,
        zone: ZoneId = ZoneId.systemDefault(),
    ): SalesReport {
        val (from, to) = ReportRange.of(period, date, zone)
        val valid = orders.filter { it.status != OrderStatus.CANCELLED }
        val lines = valid.flatMap { it.items }

        val sold = lines.groupBy { it.name }.mapValues { (name, v) ->
            ItemSale(name, v.sumOf { it.quantity }, v.sumOf { it.total })
        }
        val itemSales = (menu.map { it.name } + sold.keys).distinct()
            .map { sold[it] ?: ItemSale(it, 0, 0) }
            .sortedWith(compareByDescending<ItemSale> { it.quantity }.thenBy { it.name })

        val startDate = ReportRange.startDate(period, date)
        val breakdown = valid
            .groupBy { bucket(period, it.createdAt, zone) }
            .toSortedMap()
            .map { (key, list) ->
                val label = when (period) {
                    ReportPeriod.DAILY -> "%02d:00".format(key)
                    ReportPeriod.MONTHLY -> startDate.withDayOfMonth(key)
                        .format(DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault()))
                    ReportPeriod.YEARLY -> Month.of(key).getDisplayName(TextStyle.FULL, Locale.getDefault())
                }
                BreakdownRow(label, list.size, list.sumOf { it.total })
            }

        return SalesReport(
            period = period,
            label = ReportRange.label(period, date),
            from = from,
            to = to,
            orders = orders.sortedBy { it.createdAt },
            validOrderCount = valid.size,
            totalRevenue = valid.sumOf { it.total },
            totalItems = lines.sumOf { it.quantity },
            itemSales = itemSales,
            topItem = itemSales.firstOrNull()?.takeIf { it.quantity > 0 },
            lowestItem = itemSales.lastOrNull(),
            bigBowlsSold = lines.filter { it.bowlSize == BowlSize.BIG }.sumOf { it.quantity },
            smallBowlsSold = lines.filter { it.bowlSize == BowlSize.SMALL }.sumOf { it.quantity },
            statusCounts = OrderStatus.entries.associateWith { s -> orders.count { it.status == s } },
            breakdown = breakdown,
            bowlStock = stock,
        )
    }

    private fun bucket(period: ReportPeriod, millis: Long, zone: ZoneId): Int {
        val z = Instant.ofEpochMilli(millis).atZone(zone)
        return when (period) {
            ReportPeriod.DAILY -> z.hour
            ReportPeriod.MONTHLY -> z.dayOfMonth
            ReportPeriod.YEARLY -> z.monthValue
        }
    }
}
