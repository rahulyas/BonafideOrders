
import { createApp } from './app';
import { env } from './config/env';
import { logger } from './lib/logger';
import { prisma } from './lib/prisma';
import { startScheduler } from './modules/jobs/scheduler';
import { userService } from './modules/users/user.service';

async function main() {
  await prisma.$connect();

  const adminResult = await userService.ensureAdmin({
    name: env.ADMIN_NAME,
    email: env.ADMIN_EMAIL,
    password: env.ADMIN_PASSWORD,
  });

  if (adminResult === 'created') {
    logger.info(`First admin created: ${env.ADMIN_EMAIL}`);
  }

  if (adminResult === 'skipped') {
    logger.warn('No admin exists. Set ADMIN_EMAIL and ADMIN_PASSWORD and restart.');
  }

  const server = createApp().listen(
    env.PORT,
    '0.0.0.0',
    () => logger.info(`Bonafide API listening on :${env.PORT}`)
  );

  startScheduler();

  const shutdown = async () => {
    server.close();
    await prisma.$disconnect();
    process.exit(0);
  };

  process.on('SIGTERM', shutdown);
  process.on('SIGINT', shutdown);
}

main().catch((err) => {
  logger.error({ err }, 'Failed to start');
  process.exit(1);
});