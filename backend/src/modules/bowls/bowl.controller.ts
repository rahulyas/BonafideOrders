import { Request, Response } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { bowlService } from './bowl.service';

export const bowlController = {
  upsert: asyncHandler(async (req: Request, res: Response) => {
    res.json(await bowlService.upsert(req.params.id, req.body));
  }),
};
