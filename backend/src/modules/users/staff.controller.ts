import { Request, Response } from 'express';
import { asyncHandler } from '../../lib/asyncHandler';
import { toUserDto } from './user.mapper';
import { userService } from './user.service';

export const staffController = {
  list: asyncHandler(async (_req: Request, res: Response) => {
    const staff = await userService.listStaff();
    res.json({ staff: staff.map(toUserDto) });
  }),

  create: asyncHandler(async (req: Request, res: Response) => {
    const user = await userService.createStaff(req.body);
    res.status(201).json({ user: toUserDto(user) });
  }),

  updatePermissions: asyncHandler(async (req: Request, res: Response) => {
    const user = await userService.updatePermissions(req.params.id, req.body);
    res.json({ user: toUserDto(user) });
  }),

  setActive: asyncHandler(async (req: Request, res: Response) => {
    const user = await userService.setActive(req.params.id, req.body.active);
    res.json({ user: toUserDto(user) });
  }),
};
