import { z } from 'zod';

export const permissionsSchema = z.object({
  createOrders: z.boolean(),
  editOrders: z.boolean(),
  changeStatus: z.boolean(),
  cancelOrders: z.boolean(),
  viewBowlStock: z.boolean(),
  viewReports: z.boolean(),
});

export const createStaffSchema = z.object({
  name: z.string().trim().min(1).max(80),
  email: z.string().trim().toLowerCase().email().max(120),
  password: z.string().min(6).max(100),
  permissions: permissionsSchema,
});

export const idParamSchema = z.object({ id: z.string().min(1).max(64) });
export const activeSchema = z.object({ active: z.boolean() });
