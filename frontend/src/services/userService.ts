import { http } from './http';
import type { PageResponse, User, UserListParams, UserPayload } from '../types/user';

const RESOURCE = '/v1/users';

function buildQuery(params: UserListParams): string {
  const query = new URLSearchParams();
  if (params.page !== undefined) query.set('page', String(params.page));
  if (params.size !== undefined) query.set('size', String(params.size));
  if (params.search) query.set('search', params.search);
  if (params.sort) query.set('sort', params.sort);
  const qs = query.toString();
  return qs ? `?${qs}` : '';
}

export const userService = {
  listar: (params: UserListParams = {}) =>
    http.get<PageResponse<User>>(`${RESOURCE}${buildQuery(params)}`),

  buscarPorId: (id: number) => http.get<User>(`${RESOURCE}/${id}`),

  crear: (payload: UserPayload) => http.post<User>(RESOURCE, payload),

  actualizar: (id: number, payload: UserPayload) => http.put<User>(`${RESOURCE}/${id}`, payload),

  eliminar: (id: number) => http.delete<void>(`${RESOURCE}/${id}`),
};
