export function calcularDv(rut: number): string {
  let suma = 0;
  let factor = 2;
  let resto = rut;

  while (resto > 0) {
    suma += (resto % 10) * factor;
    resto = Math.floor(resto / 10);
    factor = factor === 7 ? 2 : factor + 1;
  }

  const dv = 11 - (suma % 11);
  if (dv === 11) return '0';
  if (dv === 10) return 'K';
  return String(dv);
}

export function esRutValido(rut: number, dv: string): boolean {
  if (!Number.isInteger(rut) || rut <= 0) return false;
  return calcularDv(rut) === dv.toUpperCase();
}

export function formatearRut(rut: number, dv: string): string {
  return `${rut}-${dv.toUpperCase()}`;
}
