import { NextFunction, Request, RequestHandler, Response } from 'express';

/** Lets controllers be async without try/catch: rejected promises go to the error middleware. */
export const asyncHandler =
  (fn: (req: Request, res: Response, next: NextFunction) => Promise<unknown>): RequestHandler =>
  (req, res, next) => {
    fn(req, res, next).catch(next);
  };
