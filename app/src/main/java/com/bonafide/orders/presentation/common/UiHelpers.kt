package com.bonafide.orders.presentation.common

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.bonafide.orders.R
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.ExportFormat
import com.bonafide.orders.domain.model.OrderStatus
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Screens each own their top bar; the app shell handles the bottom navigation inset. */
val NoInsets = WindowInsets(0, 0, 0, 0)

@StringRes
fun OrderStatus.labelRes(): Int = when (this) {
    OrderStatus.PENDING -> R.string.status_pending
    OrderStatus.PROCESSING -> R.string.status_processing
    OrderStatus.COMPLETED -> R.string.status_completed
    OrderStatus.CANCELLED -> R.string.status_cancelled
}

fun OrderStatus.color(): Color = when (this) {
    OrderStatus.PENDING -> Color(0xFFD97706)
    OrderStatus.PROCESSING -> Color(0xFF2563EB)
    OrderStatus.COMPLETED -> Color(0xFF16A34A)
    OrderStatus.CANCELLED -> Color(0xFFDC2626)
}

@Composable
fun StatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    val c = status.color()
    Surface(shape = RoundedCornerShape(50), color = c.copy(alpha = 0.15f), modifier = modifier) {
        Text(
            stringResource(status.labelRes()),
            color = c,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

fun AppError.toText(ctx: Context): String = when (this) {
    is AppError.BowlShortage -> ctx.getString(
        if (size == BowlSize.BIG) R.string.bowl_shortage_big else R.string.bowl_shortage_small,
        available,
    )
    AppError.InvalidCredentials -> ctx.getString(R.string.invalid_credentials)
    AppError.AccountDisabled -> ctx.getString(R.string.error_account_disabled)
    AppError.Network -> ctx.getString(R.string.error_network)
    AppError.EmptyOrder -> ctx.getString(R.string.cart_empty)
    is AppError.Unknown ->
        if (message == "EMAIL_IN_USE") ctx.getString(R.string.error_email_in_use) else ctx.getString(R.string.error_generic)
}

fun money(amount: Int): String = "₹$amount"

private val dateTimeFmt get() = DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.getDefault())
private val timeFmt get() = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())

fun formatDateTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateTimeFmt)

fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFmt)

fun startOfToday(): Long =
    java.time.LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun mimeFor(format: ExportFormat): String = when (format) {
    ExportFormat.EXCEL -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    ExportFormat.PDF -> "application/pdf"
    ExportFormat.IMAGE -> "image/png"
}

/** Opens the Android share sheet for a generated file (optionally pre-filled for e-mail). */
fun shareFile(
    ctx: Context,
    file: File,
    mime: String,
    subject: String? = null,
    body: String? = null,
    emails: List<String> = emptyList(),
) {
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
        body?.let { putExtra(Intent.EXTRA_TEXT, it) }
        if (emails.isNotEmpty()) putExtra(Intent.EXTRA_EMAIL, emails.toTypedArray())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(intent, null))
}

@Composable
fun screenPadding(inner: PaddingValues, horizontal: Int = 16): PaddingValues = PaddingValues(
    start = horizontal.dp,
    end = horizontal.dp,
    top = inner.calculateTopPadding() + 8.dp,
    bottom = inner.calculateBottomPadding() + 24.dp,
)
