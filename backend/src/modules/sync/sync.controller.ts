import { Request, Response } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { syncService } from './sync.service';

export const syncController = {
  pull: asyncHandler(async (req: Request, res: Response) => {
    const { since, limit } = req.query as unknown as { since: number; limit: number };
    res.json(await syncService.pull(since, limit));
  }),
};
