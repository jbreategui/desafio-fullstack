import { Pencil, Trash2 } from 'lucide-react';
import type { User } from '../../types/user';
import { formatearRut } from '../../utils/rut';
import { formatearFecha, calcularEdad } from '../../utils/date';
import { IconButton } from '../ui/IconButton';

interface UserTableProps {
  users: User[];
  onEdit: (user: User) => void;
  onDelete: (user: User) => void;
}

export function UserTable({ users, onEdit, onDelete }: UserTableProps) {
  return (
    <div className="animate-fade-up overflow-x-auto">
      <table className="min-w-full text-sm">
        <thead>
          <tr className="border-y border-gray-200 bg-gray-50">
            <th scope="col" className="px-6 py-3 text-left text-xs font-semibold tracking-wider text-gray-500 uppercase">
              Usuario
            </th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-semibold tracking-wider text-gray-500 uppercase">
              RUT
            </th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-semibold tracking-wider text-gray-500 uppercase">
              Fecha de nacimiento
            </th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-semibold tracking-wider text-gray-500 uppercase">
              Correo electrónico
            </th>
            <th scope="col" className="px-6 py-3 text-right text-xs font-semibold tracking-wider text-gray-500 uppercase">
              Acciones
            </th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-100">
          {users.map((user) => (
            <tr key={user.id} className="transition-colors hover:bg-gray-50/70">
              <td className="px-6 py-3.5">
                <div className="flex items-center gap-3">
                  <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-primary-100 to-primary-200 text-xs font-semibold text-primary-800">
                    {user.nombres.charAt(0)}
                    {user.apellidos.charAt(0)}
                  </span>
                  <div className="leading-tight">
                    <p className="font-medium text-gray-900">
                      {user.nombres} {user.apellidos}
                    </p>
                    <p className="text-xs text-gray-400">ID {user.id}</p>
                  </div>
                </div>
              </td>
              <td className="px-6 py-3.5 whitespace-nowrap text-gray-600 tabular-nums">
                {formatearRut(user.rut, user.dv)}
              </td>
              <td className="px-6 py-3.5 whitespace-nowrap text-gray-600">
                {formatearFecha(user.fechaNacimiento)}
                <span className="ml-1.5 text-xs text-gray-400">· {calcularEdad(user.fechaNacimiento)} años</span>
              </td>
              <td className="px-6 py-3.5 text-gray-600">{user.correoElectronico}</td>
              <td className="px-6 py-3.5">
                <div className="flex justify-end gap-1">
                  <IconButton label={`Editar a ${user.nombres} ${user.apellidos}`} onClick={() => onEdit(user)}>
                    <Pencil className="h-4 w-4" />
                  </IconButton>
                  <IconButton
                    label={`Eliminar a ${user.nombres} ${user.apellidos}`}
                    tone="danger"
                    onClick={() => onDelete(user)}
                  >
                    <Trash2 className="h-4 w-4" />
                  </IconButton>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
