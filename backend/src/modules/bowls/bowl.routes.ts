import { Router } from 'express';
import { authenticate, requireAdmin } from '../../middleware/auth';
import { validate } from '../../middleware/validate';
import { clientIdParamSchema } from '../orders/order.schemas';
import { bowlController } from './bowl.controller';
import { upsertBatchSchema } from './bowl.schemas';

export const bowlRoutes = Router();

// Only the admin enters bowl counts.
bowlRoutes.put(
  '/:id',
  authenticate,
  requireAdmin,
  validate(clientIdParamSchema, 'params'),
  validate(upsertBatchSchema),
  bowlController.upsert,
);
