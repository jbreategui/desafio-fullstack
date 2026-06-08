import { useState } from 'react';
import { Plus, Search } from 'lucide-react';
import { useUsers } from '../hooks/useUsers';
import { useToast } from '../context/ToastContext';
import type { User, UserPayload } from '../types/user';
import { ApiRequestError } from '../services/http';
import { UserTable } from '../components/users/UserTable';
import { UserFormModal } from '../components/users/UserFormModal';
import { DeleteUserDialog } from '../components/users/DeleteUserDialog';
import { Button } from '../components/ui/Button';
import { Spinner } from '../components/ui/Spinner';
import { EmptyState } from '../components/ui/EmptyState';
import { Pagination } from '../components/ui/Pagination';

export function UsersPage() {
  const {
    data,
    loading,
    error,
    setPage,
    search,
    setSearch,
    refresh,
    createUser,
    updateUser,
    deleteUser,
  } = useUsers();
  const { showToast } = useToast();

  const [formOpen, setFormOpen] = useState(false);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [userToDelete, setUserToDelete] = useState<User | null>(null);

  const users = data?.content ?? [];

  const openCreate = () => {
    setSelectedUser(null);
    setFormOpen(true);
  };

  const openEdit = (user: User) => {
    setSelectedUser(user);
    setFormOpen(true);
  };

  const handleSubmit = async (payload: UserPayload) => {
    if (selectedUser) {
      await updateUser(selectedUser.id, payload);
      showToast('success', 'Usuario actualizado correctamente');
    } else {
      await createUser(payload);
      showToast('success', 'Usuario creado correctamente');
    }
  };

  const handleDelete = async (user: User) => {
    try {
      await deleteUser(user.id);
      showToast('success', `Se eliminó a ${user.nombres} ${user.apellidos}`);
    } catch (e) {
      showToast('error', e instanceof ApiRequestError ? e.message : 'No se pudo eliminar el usuario');
    }
  };

  return (
    <main className="mx-auto max-w-6xl px-4 py-8 sm:px-6">
      <div className="mb-6 flex flex-col gap-1">
        <h1 className="text-2xl font-bold tracking-tight text-gray-900">Usuarios</h1>
        <p className="text-sm text-gray-500">
          Administra los usuarios del sistema: crea, edita o elimina registros.
        </p>
      </div>

      <section className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
        <div className="flex flex-col gap-3 px-6 py-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-2.5">
            <h2 className="text-sm font-semibold text-gray-900">Usuarios registrados</h2>
            {!loading && data && (
              <span className="rounded-full bg-primary-50 px-2.5 py-0.5 text-xs font-medium text-primary-700">
                {data.totalElements}
              </span>
            )}
          </div>
          <div className="flex gap-3">
            <div className="relative w-full sm:w-72">
              <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-gray-400" />
              <input
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Buscar por nombre, RUT o correo…"
                aria-label="Buscar usuarios"
                className="h-10 w-full rounded-lg border border-gray-300 bg-white pr-3 pl-9 text-sm shadow-sm transition-colors placeholder:text-gray-400 focus:border-primary-500 focus:ring-2 focus:ring-primary-100 focus:outline-none"
              />
            </div>
            <Button onClick={openCreate}>
              <Plus className="h-4 w-4" />
              Nuevo usuario
            </Button>
          </div>
        </div>

        {loading && <Spinner label="Cargando usuarios…" />}

        {!loading && error && (
          <div className="border-t border-gray-200 px-6 py-16 text-center">
            <p className="mb-4 text-sm text-red-600">{error}</p>
            <Button variant="secondary" onClick={() => void refresh()}>
              Reintentar
            </Button>
          </div>
        )}

        {!loading && !error && users.length === 0 && (
          <div className="border-t border-gray-200">
            <EmptyState
              title={search ? 'Sin resultados' : 'Aún no hay usuarios'}
              description={
                search
                  ? `No se encontraron usuarios para "${search}".`
                  : 'Crea el primer usuario para comenzar a administrar el sistema.'
              }
              action={
                !search && (
                  <Button onClick={openCreate}>
                    <Plus className="h-4 w-4" />
                    Crear usuario
                  </Button>
                )
              }
            />
          </div>
        )}

        {!loading && !error && users.length > 0 && (
          <>
            <UserTable users={users} onEdit={openEdit} onDelete={setUserToDelete} />
            {data && <Pagination data={data} onPageChange={setPage} />}
          </>
        )}
      </section>

      <UserFormModal
        open={formOpen}
        user={selectedUser}
        onClose={() => setFormOpen(false)}
        onSubmit={handleSubmit}
      />
      <DeleteUserDialog
        user={userToDelete}
        onClose={() => setUserToDelete(null)}
        onConfirm={handleDelete}
      />
    </main>
  );
}
