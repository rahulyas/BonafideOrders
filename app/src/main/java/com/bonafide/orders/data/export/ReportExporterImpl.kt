package com.bonafide.orders.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.bonafide.orders.domain.model.ExportFormat
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.SalesReport
import com.bonafide.orders.domain.repository.ReportExporter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exports are written to the app cache and shared through the Android share sheet
 * (save to Drive/Files, send on WhatsApp, attach in Gmail, print...).
 * Export files are always in English so they read the same on every device.
 */
@Singleton
class ReportExporterImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReportExporter {

    private val dir get() = File(context.cacheDir, "reports").apply { mkdirs() }
    private val time = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    private val zone get() = ZoneId.systemDefault()

    override suspend fun exportReport(report: SalesReport, format: ExportFormat): File = withContext(Dispatchers.IO) {
        val base = "Bonafide_${report.period.name.lowercase()}_${report.label.replace(Regex("[^A-Za-z0-9]+"), "_")}"
        when (format) {
            ExportFormat.EXCEL -> File(dir, "$base.xlsx").also { writeExcel(it, report) }
            ExportFormat.PDF -> File(dir, "$base.pdf").also { writePdf(it, report) }
            ExportFormat.IMAGE -> File(dir, "$base.png").also { writeImage(it, report) }
        }
    }

    override suspend fun exportSlip(order: Order): File = withContext(Dispatchers.IO) {
        File(dir, "Bonafide_order_${order.orderNumber}.pdf").also { writeSlip(it, order) }
    }

    private fun fmt(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone).format(time)

    // ------------------------------------------------------------------ Excel

    private fun writeExcel(file: File, r: SalesReport) {
        val summary = listOf(
            listOf("Bonafide - ${r.period.name.lowercase().replaceFirstChar { it.uppercase() }} Sales Report", null),
            listOf("Period", r.label),
            listOf("Orders (excluding cancelled)", r.validOrderCount),
            listOf("Revenue (Rs.)", r.totalRevenue),
            listOf("Average order (Rs.)", r.averageOrder),
            listOf("Items sold", r.totalItems),
            listOf("Top item", r.topItem?.let { "${it.name} (${it.quantity})" } ?: "-"),
            listOf("Lowest item", r.lowestItem?.let { "${it.name} (${it.quantity})" } ?: "-"),
            listOf("Big bowls sold", r.bigBowlsSold),
            listOf("Small bowls sold", r.smallBowlsSold),
            listOf("Big bowls remaining", r.bowlStock?.bigRemaining ?: "-"),
            listOf("Small bowls remaining", r.bowlStock?.smallRemaining ?: "-"),
        ) + OrderStatus.entries.map { listOf("Orders ${it.name.lowercase()}", r.statusCounts[it] ?: 0) }

        val items = listOf(listOf("Item", "Quantity", "Revenue (Rs.)")) +
            r.itemSales.map { listOf(it.name, it.quantity, it.revenue) }

        val orders = listOf(listOf("Order #", "Date & time", "Customer", "Taken by", "Status", "Items", "Total (Rs.)")) +
            r.orders.map { o ->
                listOf(
                    o.orderNumber, fmt(o.createdAt), o.customerName.ifBlank { "Walk-in" }, o.createdByName,
                    o.status.name, o.items.joinToString("; ") { "${it.quantity}x ${it.name}" }, o.total,
                )
            }

        val lines = listOf(listOf("Order #", "Date & time", "Item", "Quantity", "Unit price", "Line total", "Bowl")) +
            r.orders.flatMap { o ->
                o.items.map { listOf(o.orderNumber, fmt(o.createdAt), it.name, it.quantity, it.unitPrice, it.total, it.bowlSize?.name ?: "-") }
            }

        val breakdownTitle = when (r.period.name) { "DAILY" -> "Hour"; "MONTHLY" -> "Day"; else -> "Month" }
        val breakdown = listOf(listOf(breakdownTitle, "Orders", "Revenue (Rs.)")) +
            r.breakdown.map { listOf(it.label, it.orders, it.revenue) }

        XlsxWriter.write(
            file,
            listOf(
                XlsxWriter.Sheet("Summary", summary, setOf(0), listOf(34, 28)),
                XlsxWriter.Sheet("Items", items, setOf(0), listOf(32, 12, 16)),
                XlsxWriter.Sheet("Orders", orders, setOf(0), listOf(10, 22, 20, 18, 14, 60, 14)),
                XlsxWriter.Sheet("Order lines", lines, setOf(0), listOf(10, 22, 30, 10, 12, 12, 10)),
                XlsxWriter.Sheet("Breakdown", breakdown, setOf(0), listOf(18, 10, 16)),
            )
        )
    }

    // -------------------------------------------------------------------- PDF

    private class Pager(private val doc: PdfDocument) {
        val width = 595
        val height = 842
        val margin = 36f
        private var pageNo = 0
        private var page: PdfDocument.Page? = null
        lateinit var canvas: Canvas
        var y = 0f

        init { newPage() }

        private fun newPage() {
            page?.let { doc.finishPage(it) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(width, height, pageNo).create())
            canvas = page!!.canvas
            y = margin + 10
        }

        fun space(h: Float) { y += h }

        fun ensure(h: Float) { if (y + h > height - margin) newPage() }

        fun finish() { page?.let { doc.finishPage(it) }; page = null }
    }

    private fun writePdf(file: File, r: SalesReport) {
        val doc = PdfDocument()
        val p = Pager(doc)
        val title = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(30, 111, 217) }
        val h2 = Paint().apply { textSize = 13f; typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK }
        val body = Paint().apply { textSize = 10.5f; color = Color.DKGRAY }
        val bodyBold = Paint(body).apply { typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK }
        val right = Paint(body).apply { textAlign = Paint.Align.RIGHT }
        val rightBold = Paint(bodyBold).apply { textAlign = Paint.Align.RIGHT }
        val line = Paint().apply { color = Color.LTGRAY; strokeWidth = 0.7f }
        val xRight = p.width - p.margin

        fun heading(text: String) {
            p.ensure(40f); p.space(10f)
            p.canvas.drawText(text, p.margin, p.y, h2); p.space(6f)
            p.canvas.drawLine(p.margin, p.y, xRight, p.y, line); p.space(14f)
        }

        fun row(left: String, mid: String? = null, end: String? = null, bold: Boolean = false) {
            p.ensure(16f)
            p.canvas.drawText(left.take(48), p.margin, p.y, if (bold) bodyBold else body)
            mid?.let { p.canvas.drawText(it, xRight - 110, p.y, if (bold) rightBold else right) }
            end?.let { p.canvas.drawText(it, xRight, p.y, if (bold) rightBold else right) }
            p.space(15f)
        }

        p.canvas.drawText("Bonafide", p.margin, p.y, title); p.space(20f)
        p.canvas.drawText(
            "${r.period.name.lowercase().replaceFirstChar { it.uppercase() }} sales report  -  ${r.label}", p.margin, p.y, bodyBold
        ); p.space(8f)

        heading("Summary")
        row("Orders (excluding cancelled)", end = "${r.validOrderCount}")
        row("Revenue", end = "Rs. ${r.totalRevenue}")
        row("Average order", end = "Rs. ${r.averageOrder}")
        row("Items sold", end = "${r.totalItems}")
        row("Top item", end = r.topItem?.let { "${it.name} (${it.quantity})" } ?: "-")
        row("Lowest item", end = r.lowestItem?.let { "${it.name} (${it.quantity})" } ?: "-")
        OrderStatus.entries.forEach { row("Orders ${it.name.lowercase()}", end = "${r.statusCounts[it] ?: 0}") }

        heading("Bowls")
        row("Big bowls sold", end = "${r.bigBowlsSold}")
        row("Small bowls sold", end = "${r.smallBowlsSold}")
        row("Big bowls remaining", end = r.bowlStock?.bigRemaining?.toString() ?: "-")
        row("Small bowls remaining", end = r.bowlStock?.smallRemaining?.toString() ?: "-")

        heading("Item sales (most sold first)")
        row("Item", "Qty", "Revenue", bold = true)
        r.itemSales.forEach { row(it.name, "${it.quantity}", "Rs. ${it.revenue}") }

        if (r.breakdown.isNotEmpty()) {
            heading(when (r.period.name) { "DAILY" -> "By hour"; "MONTHLY" -> "By day"; else -> "By month" })
            row("", "Orders", "Revenue", bold = true)
            r.breakdown.forEach { row(it.label, "${it.orders}", "Rs. ${it.revenue}") }
        }

        heading("Orders")
        if (r.orders.isEmpty()) row("No orders in this period")
        r.orders.forEach { o ->
            val st = if (o.status == OrderStatus.CANCELLED) "  [cancelled]" else ""
            row("#${o.orderNumber}  ${fmt(o.createdAt)}  ${o.customerName.ifBlank { "Walk-in" }}$st", end = "Rs. ${o.total}", bold = true)
            row("    " + o.items.joinToString(", ") { "${it.quantity}x ${it.name}" })
        }

        p.finish()
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
    }

    // ------------------------------------------------------------------ Image

    private fun writeImage(file: File, r: SalesReport) {
        val w = 1080
        val pad = 56f
        val topItems = r.itemSales.filter { it.quantity > 0 }.take(10)
        val h = (560 + topItems.size * 62 + 140).coerceAtLeast(900)

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.rgb(255, 248, 236))

        val blue = Color.rgb(30, 111, 217)
        val band = Paint().apply { color = blue }
        c.drawRect(0f, 0f, w.toFloat(), 190f, band)
        val white = Paint().apply { color = Color.WHITE; textSize = 60f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        c.drawText("Bonafide", pad, 88f, white)
        white.textSize = 34f; white.typeface = Typeface.DEFAULT
        c.drawText("${r.period.name.lowercase().replaceFirstChar { it.uppercase() }} sales report  -  ${r.label}", pad, 142f, white)

        val card = Paint().apply { color = Color.WHITE; isAntiAlias = true }
        val big = Paint().apply { color = blue; textSize = 54f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        val small = Paint().apply { color = Color.DKGRAY; textSize = 28f; isAntiAlias = true }
        val stats = listOf(
            "Orders" to "${r.validOrderCount}",
            "Revenue" to "Rs. ${r.totalRevenue}",
            "Items sold" to "${r.totalItems}",
            "Avg order" to "Rs. ${r.averageOrder}",
        )
        val cw = (w - pad * 2 - 24) / 2
        stats.forEachIndexed { i, (label, value) ->
            val x = pad + (i % 2) * (cw + 24)
            val y = 230f + (i / 2) * 150f
            c.drawRoundRect(x, y, x + cw, y + 126f, 24f, 24f, card)
            c.drawText(value, x + 28, y + 66f, big)
            c.drawText(label, x + 28, y + 106f, small)
        }

        var y = 560f
        val h2 = Paint().apply { color = Color.BLACK; textSize = 36f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        val txt = Paint().apply { color = Color.BLACK; textSize = 30f; isAntiAlias = true }
        val txtRight = Paint(txt).apply { textAlign = Paint.Align.RIGHT; typeface = Typeface.DEFAULT_BOLD }

        c.drawText("Bowls", pad, y, h2); y += 46
        c.drawText(
            "Sold: ${r.bigBowlsSold} big, ${r.smallBowlsSold} small" +
                (r.bowlStock?.let { "   |   Left: ${it.bigRemaining} big, ${it.smallRemaining} small" } ?: ""),
            pad, y, txt
        )
        y += 70
        c.drawText("Top selling items", pad, y, h2); y += 20
        val maxQty = (topItems.firstOrNull()?.quantity ?: 1).coerceAtLeast(1)
        val bar = Paint().apply { color = Color.rgb(255, 197, 61); isAntiAlias = true }
        topItems.forEach {
            y += 50
            val barW = (w - pad * 2 - 140) * it.quantity / maxQty
            c.drawRoundRect(pad, y - 34, pad + barW, y + 10, 10f, 10f, bar)
            c.drawText(it.name.take(30), pad + 12, y, txt)
            c.drawText("${it.quantity}", w - pad, y, txtRight)
            y += 12
        }
        if (topItems.isEmpty()) { y += 50; c.drawText("No sales in this period", pad, y, txt) }

        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
    }

    // ------------------------------------------------------------------- Slip

    /** 80 mm-wide slip: Customer copy on top, Shop copy below. */
    private fun writeSlip(file: File, order: Order) {
        val w = 226
        val lineH = 14f
        val perCopy = 120f + order.items.size * lineH * 1.15f
        val h = (perCopy * 2 + 40).toInt()
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(w, h, 1).create())
        val c = page.canvas

        val title = Paint().apply { textSize = 15f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val txt = Paint().apply { textSize = 9.5f }
        val bold = Paint(txt).apply { typeface = Typeface.DEFAULT_BOLD }
        val right = Paint(txt).apply { textAlign = Paint.Align.RIGHT }
        val rightBold = Paint(bold).apply { textAlign = Paint.Align.RIGHT }
        val center = Paint(txt).apply { textAlign = Paint.Align.CENTER }
        val dash = Paint().apply { color = Color.GRAY; strokeWidth = 0.8f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 3f), 0f) }
        val m = 10f

        var y = 22f
        for (copy in listOf("CUSTOMER COPY", "SHOP COPY")) {
            c.drawText("Bonafide", w / 2f, y, title); y += lineH
            c.drawText(copy, w / 2f, y, center); y += lineH + 4
            c.drawText("Order #${order.orderNumber}", m, y, bold); y += lineH
            c.drawText(fmt(order.createdAt), m, y, txt); y += lineH
            c.drawText("Customer: ${order.customerName.ifBlank { "Walk-in" }}", m, y, txt); y += lineH
            c.drawText("Taken by: ${order.createdByName}", m, y, txt); y += lineH - 2
            c.drawLine(m, y, w - m, y, dash); y += lineH
            order.items.forEach {
                c.drawText("${it.quantity} x ${it.name}".take(28), m, y, txt)
                c.drawText("${it.total}", w - m, y, right); y += lineH
            }
            c.drawLine(m, y - 4, w - m, y - 4, dash); y += 6
            c.drawText("TOTAL", m, y, bold); c.drawText("Rs. ${order.total}", w - m, y, rightBold); y += lineH + 4
            c.drawText("Thank you!", w / 2f, y, center); y += lineH + 10
            c.drawLine(m, y, w - m, y, dash); y += 24
        }
        doc.finishPage(page)
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
    }
}
