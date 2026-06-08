import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import type { User, UserPayload } from '../../types/user';
import { esRutValido } from '../../utils/rut';
import { ApiRequestError } from '../../services/http';
import { Modal } from '../ui/Modal';
import { Input } from '../ui/Input';
import { Button } from '../ui/Button';

interface UserFormModalProps {
  open: boolean;
  user: User | null;
  onClose: () => void;
  onSubmit: (payload: UserPayload) => Promise<void>;
}

interface FormState {
  nombres: string;
  apellidos: string;
  rut: string;
  dv: string;
  fechaNacimiento: string;
  correoElectronico: string;
  contrasena: string;
}

const EMPTY_FORM: FormState = {
  nombres: '',
  apellidos: '',
  rut: '',
  dv: '',
  fechaNacimiento: '',
  correoElectronico: '',
  contrasena: '',
};

const PASSWORD_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function UserFormModal({ open, user, onClose, onSubmit }: UserFormModalProps) {
  const isEdit = user !== null;
  const [form, setForm] = useState<FormState>(EMPTY_FORM);
  const [errors, setErrors] = useState<Partial<Record<keyof FormState, string>>>({});
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!open) return;
    setErrors({});
    setForm(
      user
        ? {
            nombres: user.nombres,
            apellidos: user.apellidos,
            rut: String(user.rut),
            dv: user.dv,
            fechaNacimiento: user.fechaNacimiento,
            correoElectronico: user.correoElectronico,
            contrasena: '',
          }
        : EMPTY_FORM,
    );
  }, [open, user]);

  const setField = (field: keyof FormState, value: string) => {
    setForm((prev) => ({ ...prev, [field]: value }));
    setErrors((prev) => ({ ...prev, [field]: undefined }));
  };

  const validate = (): boolean => {
    const next: Partial<Record<keyof FormState, string>> = {};
    const rutNumber = Number(form.rut);

    if (!form.nombres.trim()) next.nombres = 'Los nombres son obligatorios';
    if (!form.apellidos.trim()) next.apellidos = 'Los apellidos son obligatorios';

    if (!form.rut.trim()) {
      next.rut = 'El RUT es obligatorio';
    } else if (!Number.isInteger(rutNumber) || rutNumber <= 0) {
      next.rut = 'El RUT debe ser un número positivo, sin puntos ni DV';
    }

    if (!form.dv.trim()) {
      next.dv = 'El DV es obligatorio';
    } else if (!/^[0-9kK]$/.test(form.dv)) {
      next.dv = 'Debe ser un dígito o K';
    } else if (!next.rut && !esRutValido(rutNumber, form.dv)) {
      next.dv = 'El DV no corresponde al RUT';
    }

    if (!form.fechaNacimiento) {
      next.fechaNacimiento = 'La fecha de nacimiento es obligatoria';
    } else if (form.fechaNacimiento >= new Date().toISOString().slice(0, 10)) {
      next.fechaNacimiento = 'Debe ser anterior a hoy';
    }

    if (!form.correoElectronico.trim()) {
      next.correoElectronico = 'El correo es obligatorio';
    } else if (!EMAIL_PATTERN.test(form.correoElectronico)) {
      next.correoElectronico = 'El formato del correo no es válido';
    }

    if (!isEdit && !form.contrasena) {
      next.contrasena = 'La contraseña es obligatoria';
    } else if (form.contrasena && !PASSWORD_PATTERN.test(form.contrasena)) {
      next.contrasena = 'Mínimo 8 caracteres, una mayúscula, una minúscula y un número';
    }

    setErrors(next);
    return Object.values(next).every((v) => v === undefined);
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    if (!validate()) return;

    const payload: UserPayload = {
      nombres: form.nombres.trim(),
      apellidos: form.apellidos.trim(),
      rut: Number(form.rut),
      dv: form.dv.toUpperCase(),
      fechaNacimiento: form.fechaNacimiento,
      correoElectronico: form.correoElectronico.trim(),
      ...(form.contrasena ? { contrasena: form.contrasena } : {}),
    };

    setSubmitting(true);
    try {
      await onSubmit(payload);
      onClose();
    } catch (e) {
      if (e instanceof ApiRequestError && Object.keys(e.fieldErrors).length > 0) {
        setErrors(e.fieldErrors as Partial<Record<keyof FormState, string>>);
      } else {
        throw e;
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      open={open}
      title={isEdit ? 'Editar usuario' : 'Nuevo usuario'}
      description={
        isEdit
          ? 'Modifica los datos del usuario seleccionado.'
          : 'Completa los datos para registrar un nuevo usuario.'
      }
      onClose={onClose}
    >
      <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <Input
            label="Nombres"
            required
            value={form.nombres}
            onChange={(e) => setField('nombres', e.target.value)}
            error={errors.nombres}
            placeholder="María José"
          />
          <Input
            label="Apellidos"
            required
            value={form.apellidos}
            onChange={(e) => setField('apellidos', e.target.value)}
            error={errors.apellidos}
            placeholder="Pérez Soto"
          />
        </div>

        <div className="grid grid-cols-3 gap-4">
          <div className="col-span-2">
            <Input
              label="RUT (sin DV)"
              required
              inputMode="numeric"
              value={form.rut}
              onChange={(e) => setField('rut', e.target.value.replace(/\D/g, ''))}
              error={errors.rut}
              placeholder="12345678"
            />
          </div>
          <Input
            label="DV"
            required
            maxLength={1}
            value={form.dv}
            onChange={(e) => setField('dv', e.target.value)}
            error={errors.dv}
            placeholder="5"
          />
        </div>

        <Input
          label="Fecha de nacimiento"
          required
          type="date"
          value={form.fechaNacimiento}
          onChange={(e) => setField('fechaNacimiento', e.target.value)}
          error={errors.fechaNacimiento}
        />

        <Input
          label="Correo electrónico"
          required
          type="email"
          value={form.correoElectronico}
          onChange={(e) => setField('correoElectronico', e.target.value)}
          error={errors.correoElectronico}
          placeholder="maria.perez@correo.cl"
        />

        <Input
          label={isEdit ? 'Nueva contraseña (opcional)' : 'Contraseña'}
          required={!isEdit}
          type="password"
          value={form.contrasena}
          onChange={(e) => setField('contrasena', e.target.value)}
          error={errors.contrasena}
          hint={isEdit ? 'Déjala en blanco para mantener la actual' : 'Mínimo 8 caracteres, una mayúscula, una minúscula y un número'}
        />

        <footer className="-mx-6 -mb-6 mt-2 flex justify-end gap-3 border-t border-gray-100 bg-gray-50 px-6 py-4">
          <Button type="button" variant="secondary" onClick={onClose} disabled={submitting}>
            Cancelar
          </Button>
          <Button type="submit" loading={submitting}>
            {isEdit ? 'Guardar cambios' : 'Crear usuario'}
          </Button>
        </footer>
      </form>
    </Modal>
  );
}
