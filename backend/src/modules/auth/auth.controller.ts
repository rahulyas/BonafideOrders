import { Request, Response } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { toUserDto } from '../users/user.mapper';
import { authService } from './auth.service';

export const authController = {
  login: asyncHandler(async (req: Request, res: Response) => {
    res.json(await authService.login(req.body.email, req.body.password));
  }),

  me: asyncHandler(async (req: Request, res: Response) => {
    res.json({ user: toUserDto(req.user!) });
  }),
};
