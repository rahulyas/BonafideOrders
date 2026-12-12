import { BowlSize, OrderStatus } from '@prisma/client';
import { z } from 'zod';

export const clientIdParamSchema = z.object({
  id: z.string().min(8).max(64).regex(/^[A-Za-z0-9_-]+$/, 'invalid id'),
});

const itemSchema = z.object({
  menuItemId: z.number().int(),
  name: z.string().min(1).max(100),
  unitPrice: z.number().int().min(0).max(100000),
  quantity: z.number().int().min(1).max(1000),
  bowlSize: z.nativeEnum(BowlSize).nullable().optional(),
});

export const upsertOrderSchema = z.object({
  orderNumber: z.number().int().min(1),
  customerName: z.string().max(100).default(''),
  status: z.nativeEnum(OrderStatus),
  createdBy: z.string().max(64),
  createdByName: z.string().max(100).default(''),
  createdAt: z.number().int().positive(),
  updatedAt: z.number().int().positive(),
  items: z.array(itemSchema).max(200),
});

export type UpsertOrderInput = z.infer<typeof upsertOrderSchema>;
