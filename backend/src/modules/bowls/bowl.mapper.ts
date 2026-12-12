import type { BowlBatch } from '@prisma/client';

export const toBatchDto = (b: BowlBatch) => ({
  id: b.id,
  bigTotal: b.bigTotal,
  smallTotal: b.smallTotal,
  createdAt: b.createdAt.getTime(),
  closedAt: b.closedAt ? b.closedAt.getTime() : null,
  createdBy: b.createdBy,
  updatedAt: b.updatedAt.getTime(),
});
