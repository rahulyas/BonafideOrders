import { bowlRepository } from './bowl.repository';
import { UpsertBatchInput } from './bowl.schemas';

export const bowlService = {
  async upsert(id: string, input: UpsertBatchInput): Promise<{ applied: boolean }> {
    const existing = await bowlRepository.findById(id);
    if (existing && existing.updatedAt.getTime() >= input.updatedAt) return { applied: false };
    await bowlRepository.save(id, input);
    return { applied: true };
  },
};
