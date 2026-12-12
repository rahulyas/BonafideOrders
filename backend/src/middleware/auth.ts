import jwt from 'jsonwebtoken';
import { RequestHandler } from 'express';
import { env } from '../config/env';
import { asyncHandler } from '../lib/asyncHandler';
import { forbidden, unauthorized } from '../lib/errors';
import { prisma } from '../lib/prisma';

export const signToken = (userId: string): string =>
  jwt.sign({}, env.JWT_SECRET, { subject: userId, expiresIn: env.JWT_EXPIRES_IN as jwt.SignOptions['expiresIn'] });

/** Verifies the Bearer token and loads the *current* user, so permission changes and deactivation apply immediately. */
export const authenticate: RequestHandler = asyncHandler(async (req, _res, next) => {
  const header = req.headers.authorization;
  if (!header?.startsWith('Bearer ')) throw unauthorized();

  let userId: string;
  try {
    const payload = jwt.verify(header.slice(7), env.JWT_SECRET);
    if (typeof payload === 'string' || !payload.sub) throw new Error('bad token');
    userId = payload.sub;
  } catch {
    throw unauthorized();
  }

  const user = await prisma.user.findUnique({ where: { id: userId } });
  if (!user) throw unauthorized();
  if (!user.active) throw forbidden('This account is disabled', 'ACCOUNT_DISABLED');

  req.user = user;
  next();
});

export const requireAdmin: RequestHandler = (req, _res, next) => {
  if (req.user?.role !== 'ADMIN') return next(forbidden('Admin only', 'ADMIN_ONLY'));
  next();
};
