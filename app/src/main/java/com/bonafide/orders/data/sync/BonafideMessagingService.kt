package com.bonafide.orders.data.sync

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Shows the "new order" push (sent to the `admin` topic by the backend) when the app is open. */
class BonafideMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        val orderId = message.data[Notifier.EXTRA_ORDER_ID]
        Notifier.show(
            context = this,
            id = (orderId ?: title).hashCode(),
            channel = Notifier.CHANNEL_ORDERS,
            title = title,
            body = body,
            extras = if (orderId != null) mapOf(Notifier.EXTRA_ORDER_ID to orderId) else emptyMap(),
        )
    }
}
