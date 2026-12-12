package com.example.cl.duoc.smartfit.modelo;

public class Validador {

    public static void validarNoVacio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
    }

    public static void validarRango(int valor, int min, int max, String nombreCampo) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe estar entre " + min + " y " + max + ".");
        }
    }

    public static void validarRango(int valor, int min, String nombreCampo) {
        if (valor <= min) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser mayor a " + min + ".");
        }
    }

    public static void validarCodigoMembresia(String codigo) {
        validarNoVacio(codigo, "Codigo");
        if (codigo.length() != 8 || !codigo.startsWith("MEM-")) {
            throw new IllegalArgumentException("El codigo debe tener el formato MEM-0000 (ej: MEM-1024).");
        }
        for (int i = 4; i < codigo.length(); i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                throw new IllegalArgumentException("Los ultimos 4 caracteres del codigo deben ser numeros.");
            }
        }
    }

    public static void validarRut(String rut) {
        validarNoVacio(rut, "RUT");
        if (!rut.contains("-")) {
            throw new IllegalArgumentException("El RUT debe llevar guion y no tener puntos (ej: 12345678-9).");
        }

        String[] partes = rut.split("-");
        if (partes.length != 2 || partes[0].length() < 7 || partes[0].length() > 8 || partes[1].length() != 1) {
            throw new IllegalArgumentException("El formato del RUT no es valido (ej: 12345678-9).");
        }

        int numero;
        try {
            numero = Integer.parseInt(partes[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La parte numerica del RUT solo debe tener numeros.");
        }

        char dvIngresado = Character.toUpperCase(partes[1].charAt(0));

        int suma = 0;
        int multiplicador = 2;
        int aux = numero;

        while (aux > 0) {
            int digito = aux % 10;
            suma = suma + (digito * multiplicador);
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
            aux = aux / 10;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado;
        if (resto == 11) {
            dvCalculado = '0';
        } else if (resto == 10) {
            dvCalculado = 'K';
        } else {
            dvCalculado = (char) (resto + '0');
        }

        if (dvIngresado != dvCalculado) {
            throw new IllegalArgumentException("El digito verificador del RUT no es valido.");
        }
    }

    public static void validarEmail(String email) {
        validarNoVacio(email, "Correo electronico");
        int arroba = email.indexOf("@");
        int punto = email.indexOf(".", arroba);
        if (arroba <= 0 || punto <= arroba + 1 || punto == email.length() - 1) {
            throw new IllegalArgumentException("El correo electronico no es valido.");
        }
    }

    public static void validarTelefono(String telefono) {
        validarNoVacio(telefono, "Telefono");
        if (telefono.length() != 9) {
            throw new IllegalArgumentException("El telefono debe tener 9 digitos.");
        }
        for (int i = 0; i < telefono.length(); i++) {
            if (!Character.isDigit(telefono.charAt(i))) {
                throw new IllegalArgumentException("El telefono solo debe contener numeros.");
            }
        }
    }

    public static void validarSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("Debe seleccionar o registrar un socio.");
        }
        validarRut(socio.getRut());
        validarNoVacio(socio.getNombreCompleto(), "Nombre completo");
        validarEmail(socio.getEmail());
        validarTelefono(socio.getTelefono());
    }

    public static void validarMembresia(Membresia membresia) {
        if (membresia == null) {
            throw new IllegalArgumentException("Los datos de la membresia son obligatorios.");
        }
        validarCodigoMembresia(membresia.getCodigo());
        validarNoVacio(membresia.getNombrePlan(), "Nombre del plan");
        if (membresia.getFechaInicio() == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria.");
        }
        validarRango(membresia.getDuracionMeses(), 1, 24, "Duracion en meses");
        validarRango(membresia.getTarifaBase(), 0, "Tarifa base");
        validarEstado(membresia.getEstado());
        validarSocio(membresia.getSocio());

        if (membresia instanceof PlanEstandar) {
            PlanEstandar estandar = (PlanEstandar) membresia;
            validarRango(estandar.getSesionesSemanales(), 1, 7, "Sesiones semanales");
            validarModalidad(estandar.getModalidad());
        } else if (membresia instanceof PlanGuiado) {
            PlanGuiado guiado = (PlanGuiado) membresia;
            validarRango(guiado.getHorasAsesoria(), 1, 40, "Horas de asesoria");
            validarEnfoque(guiado.getEnfoque());
        }
    }

    public static void validarEstado(String estado) {
        validarNoVacio(estado, "Estado");
        if (!estado.equals("Registrado") && !estado.equals("Activo")
                && !estado.equals("Vencido") && !estado.equals("Finalizado")) {
            throw new IllegalArgumentException("El estado debe ser Registrado, Activo, Vencido o Finalizado.");
        }
    }

    public static void validarModalidad(String modalidad) {
        validarNoVacio(modalidad, "Modalidad");
        if (!modalidad.equals("Presencial") && !modalidad.equals("Hibrida")
                && !modalidad.equals("FinDeSemana")) {
            throw new IllegalArgumentException("La modalidad debe ser Presencial, Hibrida o FinDeSemana.");
        }
    }

    public static void validarEnfoque(String enfoque) {
        validarNoVacio(enfoque, "Enfoque");
        if (!enfoque.equals("Fuerza") && !enfoque.equals("Cardio")
                && !enfoque.equals("Funcional")) {
            throw new IllegalArgumentException("El enfoque debe ser Fuerza, Cardio o Funcional.");
        }
    }
}