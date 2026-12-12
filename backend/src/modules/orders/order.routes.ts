import { Router } from 'express';
import { authenticate } from '../../middleware/auth';
import { validate } from '../../middleware/validate';
import { orderController } from './order.controller';
import { clientIdParamSchema, upsertOrderSchema } from './order.schemas';

export const orderRoutes = Router();

orderRoutes.use(authenticate);
orderRoutes.put('/:id', validate(clientIdParamSchema, 'params'), validate(upsertOrderSchema), orderController.upsert);
