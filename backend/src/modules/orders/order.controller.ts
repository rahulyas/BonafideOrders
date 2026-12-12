import { Request, Response } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { orderService } from './order.service';

export const orderController = {
  upsert: asyncHandler(async (req: Request, res: Response) => {
    res.json(await orderService.upsert(req.user!, req.params.id, req.body));
  }),
};
