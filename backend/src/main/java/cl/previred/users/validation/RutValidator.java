package cl.previred.users.validation;

import cl.previred.users.dto.RutHolder;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutValidator implements ConstraintValidator<ValidRut, RutHolder> {

    @Override
    public boolean isValid(RutHolder value, ConstraintValidatorContext context) {
        if (value == null || value.rut() == null || value.dv() == null || value.dv().isBlank()) {
            return true;
        }

        String dvCalculado = calcularDv(value.rut());
        boolean valido = dvCalculado.equalsIgnoreCase(value.dv());

        if (!valido) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("dv")
                    .addConstraintViolation();
        }
        return valido;
    }

    public static String calcularDv(long rut) {
        int suma = 0;
        int factor = 2;
        long resto = rut;

        while (resto > 0) {
            suma += (int) (resto % 10) * factor;
            resto /= 10;
            factor = factor == 7 ? 2 : factor + 1;
        }

        int dv = 11 - (suma % 11);
        if (dv == 11) {
            return "0";
        }
        if (dv == 10) {
            return "K";
        }
        return String.valueOf(dv);
    }
}
