import { GoogleAuth } from 'google-auth-library';
import { env } from '../config/env';
import { logger } from '../lib/logger';

/**
 * Sends "new order" pushes to the admin phones (FCM topic "admin") through the FCM HTTP v1 API. FCM is free.
 * Without FIREBASE_SERVICE_ACCOUNT_BASE64 the server simply skips pushes.
 */
class PushService {
  private auth: GoogleAuth | null = null;
  private projectId = '';

  constructor() {
    if (!env.FIREBASE_SERVICE_ACCOUNT_BASE64) {
      logger.warn('FIREBASE_SERVICE_ACCOUNT_BASE64 not set: push notifications are disabled');
      return;
    }
    try {
      const credentials = JSON.parse(Buffer.from(env.FIREBASE_SERVICE_ACCOUNT_BASE64, 'base64').toString('utf8'));
      this.projectId = credentials.project_id;
      this.auth = new GoogleAuth({ credentials, scopes: ['https://www.googleapis.com/auth/firebase.messaging'] });
    } catch (err) {
      logger.error({ err }, 'Invalid FIREBASE_SERVICE_ACCOUNT_BASE64: push notifications are disabled');
    }
  }

  async notifyNewOrder(order: { id: string; orderNumber: number; createdByName: string; customerName: string; total: number }) {
    if (!this.auth) return;
    const parts = [order.createdByName || 'Staff', `₹${order.total}`];
    if (order.customerName) parts.push(order.customerName);
    try {
      const token = await this.auth.getAccessToken();
      const res = await fetch(`https://fcm.googleapis.com/v1/projects/${this.projectId}/messages:send`, {
        method: 'POST',
        headers: { authorization: `Bearer ${token}`, 'content-type': 'application/json' },
        body: JSON.stringify({
          message: {
            topic: 'admin',
            notification: { title: `New order #${order.orderNumber}`, body: parts.join(' • ') },
            data: { orderId: order.id, type: 'new_order' },
            android: { priority: 'HIGH', notification: { channel_id: 'orders' } },
          },
        }),
      });
      if (!res.ok) logger.error({ status: res.status, body: await res.text() }, 'FCM rejected the push');
    } catch (err) {
      logger.error({ err }, 'Failed to send new-order push');
    }
  }
}

export const pushService = new PushService();
