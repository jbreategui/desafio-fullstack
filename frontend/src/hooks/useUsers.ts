import { useCallback, useEffect, useState } from 'react';
import { userService } from '../services/userService';
import type { PageResponse, User, UserPayload } from '../types/user';

const PAGE_SIZE = 8;
const SEARCH_DEBOUNCE_MS = 350;

interface UseUsersResult {
  data: PageResponse<User> | null;
  loading: boolean;
  error: string | null;
  page: number;
  setPage: (page: number) => void;
  search: string;
  setSearch: (search: string) => void;
  refresh: () => Promise<void>;
  createUser: (payload: UserPayload) => Promise<User>;
  updateUser: (id: number, payload: UserPayload) => Promise<User>;
  deleteUser: (id: number) => Promise<void>;
}

export function useUsers(): UseUsersResult {
  const [data, setData] = useState<PageResponse<User> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedSearch(search.trim());
      setPage(0);
    }, SEARCH_DEBOUNCE_MS);
    return () => window.clearTimeout(timer);
  }, [search]);

  const fetchPage = useCallback(
    async (targetPage: number, term: string) => {
      setLoading(true);
      setError(null);
      try {
        const result = await userService.listar({ page: targetPage, size: PAGE_SIZE, search: term });
        setData(result);
      } catch (e) {
        setError(e instanceof Error ? e.message : 'Error al cargar los usuarios');
      } finally {
        setLoading(false);
      }
    },
    [],
  );

  useEffect(() => {
    void fetchPage(page, debouncedSearch);
  }, [fetchPage, page, debouncedSearch]);

  const refresh = useCallback(
    () => fetchPage(page, debouncedSearch),
    [fetchPage, page, debouncedSearch],
  );

  const createUser = useCallback(
    async (payload: UserPayload) => {
      const created = await userService.crear(payload);
      await refresh();
      return created;
    },
    [refresh],
  );

  const updateUser = useCallback(
    async (id: number, payload: UserPayload) => {
      const updated = await userService.actualizar(id, payload);
      await refresh();
      return updated;
    },
    [refresh],
  );

  const deleteUser = useCallback(
    async (id: number) => {
      await userService.eliminar(id);
      if (data && data.content.length === 1 && page > 0) {
        setPage(page - 1);
      } else {
        await refresh();
      }
    },
    [data, page, refresh],
  );

  return {
    data,
    loading,
    error,
    page,
    setPage,
    search,
    setSearch,
    refresh,
    createUser,
    updateUser,
    deleteUser,
  };
}
