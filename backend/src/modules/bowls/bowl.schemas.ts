import { z } from 'zod';

export const upsertBatchSchema = z.object({
  bigTotal: z.number().int().min(0).max(100000),
  smallTotal: z.number().int().min(0).max(100000),
  createdAt: z.number().int().positive(),
  closedAt: z.number().int().positive().nullable().optional(),
  createdBy: z.string().max(64).default(''),
  updatedAt: z.number().int().positive(),
});

export type UpsertBatchInput = z.infer<typeof upsertBatchSchema>;
