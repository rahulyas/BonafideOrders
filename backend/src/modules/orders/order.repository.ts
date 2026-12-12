import { prisma } from '../../lib/prisma';
import { UpsertOrderInput } from './order.schemas';

export const orderRepository = {
  findById: (id: string) => prisma.order.findUnique({ where: { id }, include: { items: true } }),

  /** Replaces the order and its items atomically. */
  save: (id: string, input: UpsertOrderInput) =>
    prisma.$transaction(async (tx) => {
      const data = {
        orderNumber: input.orderNumber,
        customerName: input.customerName,
        status: input.status,
        createdBy: input.createdBy,
        createdByName: input.createdByName,
        createdAt: new Date(input.createdAt),
        updatedAt: new Date(input.updatedAt),
      };
      await tx.order.upsert({ where: { id }, create: { id, ...data }, update: data });
      await tx.orderItem.deleteMany({ where: { orderId: id } });
      await tx.orderItem.createMany({
        data: input.items.map((i) => ({
          orderId: id,
          menuItemId: i.menuItemId,
          name: i.name,
          unitPrice: i.unitPrice,
          quantity: i.quantity,
          bowlSize: i.bowlSize ?? null,
        })),
      });
      return tx.order.findUniqueOrThrow({ where: { id }, include: { items: true } });
    }),

  changedSince: (since: Date, limit: number) =>
    prisma.order.findMany({
      where: { syncedAt: { gte: since } },
      include: { items: true },
      orderBy: [{ syncedAt: 'asc' }, { id: 'asc' }],
      take: limit,
    }),
};
