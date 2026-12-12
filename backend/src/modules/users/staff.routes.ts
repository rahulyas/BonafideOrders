import { Router } from 'express';
import { authenticate, requireAdmin } from '../../middleware/auth';
import { validate } from '../../middleware/validate';
import { staffController } from './staff.controller';
import { activeSchema, createStaffSchema, idParamSchema, permissionsSchema } from './user.schemas';

export const staffRoutes = Router();

staffRoutes.use(authenticate, requireAdmin);
staffRoutes.get('/', staffController.list);
staffRoutes.post('/', validate(createStaffSchema), staffController.create);
staffRoutes.patch(
  '/:id/permissions',
  validate(idParamSchema, 'params'),
  validate(permissionsSchema),
  staffController.updatePermissions,
);
staffRoutes.patch('/:id/active', validate(idParamSchema, 'params'), validate(activeSchema), staffController.setActive);
