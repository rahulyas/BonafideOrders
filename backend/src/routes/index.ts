import { Router } from 'express';
import { authRoutes } from '../modules/auth/auth.routes';
import { bowlRoutes } from '../modules/bowls/bowl.routes';
import { jobRoutes } from '../modules/jobs/job.routes';
import { orderRoutes } from '../modules/orders/order.routes';
import { settingRoutes } from '../modules/settings/setting.routes';
import { syncRoutes } from '../modules/sync/sync.routes';
import { staffRoutes } from '../modules/users/staff.routes';

export const apiRouter = Router();

apiRouter.use('/auth', authRoutes);
apiRouter.use('/staff', staffRoutes);
apiRouter.use('/orders', orderRoutes);
apiRouter.use('/bowl-batches', bowlRoutes);
apiRouter.use('/sync', syncRoutes);
apiRouter.use('/settings', settingRoutes);
apiRouter.use('/jobs', jobRoutes);
