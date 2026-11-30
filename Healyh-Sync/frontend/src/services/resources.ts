import { api } from './api';
import type { ResourceEntity } from '../types';

export const resourceService = {
  list: <T>(endpoint: string) => api.get<T[]>(endpoint),
  get: <T>(endpoint: string, id: string | number) => api.get<T>(`${endpoint}/${id}`),
  create: <T>(endpoint: string, payload: Record<string, unknown>) => api.post<T>(endpoint, payload),
  update: <T>(endpoint: string, id: string | number, payload: Record<string, unknown>) =>
    api.patch<T>(`${endpoint}/${id}`, payload),
  remove: <T>(endpoint: string, id: string | number) => api.delete<T>(`${endpoint}/${id}`)
};

export function toPayload<T extends ResourceEntity>(values: Partial<T>): Record<string, unknown> {
  const payload: Record<string, unknown> = {};
  Object.entries(values).forEach(([key, value]) => {
    if (value !== undefined && key !== 'id') {
      payload[key] = value;
    }
  });
  return payload;
}
