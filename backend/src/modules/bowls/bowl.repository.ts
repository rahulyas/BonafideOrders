import { BowlSize, OrderStatus } from '@prisma/client';
import { prisma } from '../../lib/prisma';
import { UpsertBatchInput } from './bowl.schemas';

export const bowlRepository = {
  findById: (id: string) => prisma.bowlBatch.findUnique({ where: { id } }),

  save: (id: string, input: UpsertBatchInput) => {
    const data = {
      bigTotal: input.bigTotal,
      smallTotal: input.smallTotal,
      createdAt: new Date(input.createdAt),
      closedAt: input.closedAt ? new Date(input.closedAt) : null,
      createdBy: input.createdBy,
      updatedAt: new Date(input.updatedAt),
    };
    return prisma.bowlBatch.upsert({ where: { id }, create: { id, ...data }, update: data });
  },

  changedSince: (since: Date) =>
    prisma.bowlBatch.findMany({ where: { syncedAt: { gte: since } }, orderBy: [{ syncedAt: 'asc' }, { id: 'asc' }] }),

  activeBatch: () => prisma.bowlBatch.findFirst({ where: { closedAt: null }, orderBy: { createdAt: 'desc' } }),

  /** Bowls used by non-cancelled orders created inside the batch window. */
  async usage(batch: { createdAt: Date; closedAt: Date | null }): Promise<{ big: number; small: number }> {
    const rows = await prisma.orderItem.groupBy({
      by: ['bowlSize'],
      where: {
        bowlSize: { not: null },
        order: {
          status: { not: OrderStatus.CANCELLED },
          createdAt: { gte: batch.createdAt, ...(batch.closedAt ? { lt: batch.closedAt } : {}) },
        },
      },
      _sum: { quantity: true },
    });
    const sum = (size: BowlSize) => rows.find((r) => r.bowlSize === size)?._sum.quantity ?? 0;
    return { big: sum(BowlSize.BIG), small: sum(BowlSize.SMALL) };
  },
};
