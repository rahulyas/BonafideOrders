import type { User } from '@prisma/client';
import { forbidden } from '../../lib/errors';
import { pushService } from '../../services/push.service';
import { OrderWithItems, orderTotal } from './order.mapper';
import { orderRepository } from './order.repository';
import { UpsertOrderInput } from './order.schemas';

const signature = (items: { menuItemId: number; quantity: number; unitPrice: number }[]) =>
  items
    .map((i) => `${i.menuItemId}x${i.quantity}@${i.unitPrice}`)
    .sort()
    .join('|');

/** Admins can do everything; staff are limited by the switches the admin set for them. */
function assertCanWrite(user: User, existing: OrderWithItems | null, input: UpsertOrderInput) {
  if (user.role === 'ADMIN') return;
  if (!existing) {
    if (!user.createOrders) throw forbidden('You cannot create orders', 'PERMISSION_DENIED');
    return;
  }
  if (input.status !== existing.status) {
    if (input.status === 'CANCELLED') {
      if (!user.cancelOrders) throw forbidden('You cannot cancel orders', 'PERMISSION_DENIED');
    } else if (!user.changeStatus) {
      throw forbidden('You cannot change order status', 'PERMISSION_DENIED');
    }
  }
  if (signature(input.items) !== signature(existing.items) && !user.editOrders) {
    throw forbidden('You cannot edit orders', 'PERMISSION_DENIED');
  }
}

export const orderService = {
  /**
   * Idempotent upsert used by the phones' sync. Last write wins by the phone's `updatedAt`;
   * an older copy is ignored (applied=false) and the phone later receives the newer one on pull.
   */
  async upsert(user: User, id: string, input: UpsertOrderInput): Promise<{ applied: boolean }> {
    const existing = await orderRepository.findById(id);
    if (existing && existing.updatedAt.getTime() >= input.updatedAt) return { applied: false };

    assertCanWrite(user, existing, input);
    await orderRepository.save(id, input);

    if (!existing) {
      void pushService.notifyNewOrder({
        id,
        orderNumber: input.orderNumber,
        createdByName: input.createdByName,
        customerName: input.customerName,
        total: orderTotal(input.items),
      });
    }
    return { applied: true };
  },
};
