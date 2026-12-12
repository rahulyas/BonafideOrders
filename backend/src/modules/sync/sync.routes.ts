import { Router } from 'express';
import { authenticate } from '../../middleware/auth';
import { validate } from '../../middleware/validate';
import { syncController } from './sync.controller';
import { pullQuerySchema } from './sync.schemas';

export const syncRoutes = Router();

syncRoutes.get('/pull', authenticate, validate(pullQuerySchema, 'query'), syncController.pull);
