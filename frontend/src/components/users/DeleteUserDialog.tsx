import { useState } from 'react';
import { TriangleAlert } from 'lucide-react';
import type { User } from '../../types/user';
import { formatearRut } from '../../utils/rut';
import { Modal } from '../ui/Modal';
import { Button } from '../ui/Button';

interface DeleteUserDialogProps {
  user: User | null;
  onClose: () => void;
  onConfirm: (user: User) => Promise<void>;
}

export function DeleteUserDialog({ user, onClose, onConfirm }: DeleteUserDialogProps) {
  const [deleting, setDeleting] = useState(false);

  const handleConfirm = async () => {
    if (!user) return;
    setDeleting(true);
    try {
      await onConfirm(user);
      onClose();
    } finally {
      setDeleting(false);
    }
  };

  return (
    <Modal open={user !== null} title="Eliminar usuario" onClose={onClose}>
      {user && (
        <div className="flex flex-col gap-5">
          <div className="flex items-start gap-4">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-red-50 ring-8 ring-red-50/50">
              <TriangleAlert className="h-5 w-5 text-red-600" />
            </div>
            <p className="pt-1 text-sm leading-relaxed text-gray-600">
              ¿Está seguro de que desea eliminar a{' '}
              <strong className="font-semibold text-gray-900">
                {user.nombres} {user.apellidos}
              </strong>{' '}
              (RUT {formatearRut(user.rut, user.dv)})?
              <br />
              Esta acción no se puede deshacer.
            </p>
          </div>
          <footer className="-mx-6 -mb-6 flex justify-end gap-3 border-t border-gray-100 bg-gray-50 px-6 py-4">
            <Button variant="secondary" onClick={onClose} disabled={deleting}>
              Cancelar
            </Button>
            <Button variant="danger" onClick={handleConfirm} loading={deleting}>
              Sí, eliminar
            </Button>
          </footer>
        </div>
      )}
    </Modal>
  );
}
