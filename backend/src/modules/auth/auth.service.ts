import bcrypt from 'bcryptjs';
import { forbidden, unauthorized } from '../../lib/errors';
import { signToken } from '../../middleware/auth';
import { userRepository } from '../users/user.repository';
import { toUserDto } from '../users/user.mapper';

// Compared against when the email is unknown so that response time does not reveal which emails exist.
const DUMMY_HASH = bcrypt.hashSync('not-a-real-password', 10);

export const authService = {
  async login(email: string, password: string) {
    const user = await userRepository.findByEmail(email);
    const ok = await bcrypt.compare(password, user?.passwordHash ?? DUMMY_HASH);
    if (!user || !ok) throw unauthorized('Wrong email or password', 'INVALID_CREDENTIALS');
    if (!user.active) throw forbidden('This account is disabled', 'ACCOUNT_DISABLED');
    return { token: signToken(user.id), user: toUserDto(user) };
  },
};
