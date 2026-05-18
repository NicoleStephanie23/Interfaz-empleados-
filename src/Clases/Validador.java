package Clases;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Validador {

    // ─── Colores para resaltar errores ────────────────────────────────────────
    private static final Color COLOR_ERROR  = new Color(255, 180, 180);
    private static final Color COLOR_OK     = Color.WHITE;
    private static final Border BORDE_ERROR = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 53, 69), 2),
            BorderFactory.createEmptyBorder(4, 10, 4, 10));

    // ─── Validaciones de tipo ─────────────────────────────────────────────────

    public static boolean esAlfabetico(String texto) {
        return texto != null && texto.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+");
    }

    public static boolean esNumerico(String texto) {
        return texto != null && texto.matches("[0-9]+");
    }

    public static boolean esAlfanumerico(String texto) {
        return texto != null
                && texto.matches("[A-Za-z0-9ÁÉÍÓÚáéíóúÑñ #.,\\-\\/]+")
                && !texto.trim().isEmpty();
    }

    // ─── Conversión de salario (acepta puntos de miles) ───────────────────────
    public static double convertirSalario(String texto) {
        try {
            return Double.parseDouble(texto.replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ─── Normalización ────────────────────────────────────────────────────────

    /** Convierte a formato título y elimina espacios dobles. */
    public static String formatearNombreApellido(String texto) {
        if (texto == null) return "";
        String limpio = texto.trim().replaceAll(" {2,}", " ");
        StringBuilder sb = new StringBuilder();
        boolean siguiente = true;
        for (char c : limpio.toCharArray()) {
            if (c == ' ') { siguiente = true; sb.append(c); }
            else if (siguiente) { sb.append(Character.toUpperCase(c)); siguiente = false; }
            else { sb.append(c); }
        }
        return sb.toString();
    }

    /** Salario con puntos de miles sin decimales. */
    public static String formatearSalario(double salario) {
        long val = (long) salario;
        String s = String.valueOf(val);
        StringBuilder sb = new StringBuilder();
        int inicio = s.length() % 3;
        if (inicio > 0) sb.append(s, 0, inicio);
        for (int i = inicio; i < s.length(); i += 3) {
            if (sb.length() > 0) sb.append('.');
            sb.append(s, i, i + 3);
        }
        return sb.toString();
    }

    // ─── Validación de campo obligatorio ──────────────────────────────────────
    public static boolean validarCampoObligatorio(JTextField campo, String nombreCampo) {
        if (campo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "El campo " + nombreCampo + " es obligatorio.", "Campo requerido",
                    JOptionPane.WARNING_MESSAGE);
            marcarError(campo);
            campo.requestFocus();
            return false;
        }
        limpiarError(campo);
        return true;
    }

    // ─── Marcadores visuales de error ─────────────────────────────────────────
    public static void marcarError(JTextField campo) {
        campo.setBackground(COLOR_ERROR);
    }

    public static void limpiarError(JTextField campo) {
        campo.setBackground(COLOR_OK);
    }

    // ─── VALIDACIONES INDIVIDUALES ────────────────────────────────────────────

    /**
     * Valida cédula colombiana:
     * - Solo dígitos, entre 6 y 10 dígitos
     * - No puede ser todo ceros
     * - No puede empezar por cero
     */
    public static String validarCedula(String cedula) {
        cedula = cedula.trim();
        if (cedula.isEmpty())           return "La cédula es obligatoria.";
        if (!cedula.matches("[0-9]+"))  return "La cédula solo puede contener dígitos.";
        if (cedula.length() < 6)        return "La cédula debe tener al menos 6 dígitos.";
        if (cedula.length() > 10)       return "La cédula no puede tener más de 10 dígitos.";
        if (cedula.startsWith("0"))     return "La cédula no puede empezar por cero.";
        if (cedula.matches("0+"))       return "La cédula no puede ser todo ceros.";
        return null;
    }

    /**
     * Valida nombres:
     * - Mínimo 2 caracteres reales
     * - Solo letras y espacios simples
     * - No empieza ni termina con espacio
     * - No doble espacio
     */
    public static String validarNombres(String nombres) {
        if (nombres == null || nombres.trim().isEmpty())
            return "El campo Nombres es obligatorio.";
        if (nombres.startsWith(" ") || nombres.endsWith(" "))
            return "Los nombres no pueden empezar ni terminar con espacio.";
        if (nombres.contains("  "))
            return "Los nombres no pueden tener espacios dobles.";
        if (nombres.trim().length() < 2)
            return "Los nombres deben tener al menos 2 caracteres.";
        if (!nombres.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+"))
            return "Los nombres solo permiten letras y espacios.";
        return null;
    }

    /**
     * Valida apellidos con las mismas reglas que nombres.
     */
    public static String validarApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty())
            return "El campo Apellidos es obligatorio.";
        if (apellidos.startsWith(" ") || apellidos.endsWith(" "))
            return "Los apellidos no pueden empezar ni terminar con espacio.";
        if (apellidos.contains("  "))
            return "Los apellidos no pueden tener espacios dobles.";
        if (apellidos.trim().length() < 2)
            return "Los apellidos deben tener al menos 2 caracteres.";
        if (!apellidos.matches("[A-Za-zÁÉÍÓÚáéíóúÑñ ]+"))
            return "Los apellidos solo permiten letras y espacios.";
        return null;
    }

    /**
     * Valida celular colombiano:
     * - Exactamente 10 dígitos
     * - Debe empezar por 3
     * - No puede ser todo el mismo dígito
     */
    public static String validarCelular(String celular) {
        celular = celular.trim();
        if (celular.isEmpty())              return "El campo Celular es obligatorio.";
        if (!celular.matches("[0-9]+"))     return "El celular solo puede contener dígitos.";
        if (celular.length() != 10)         return "El celular debe tener exactamente 10 dígitos.";
        if (!celular.startsWith("3"))       return "El celular debe empezar por 3 (número colombiano).";
        if (celular.matches("(.)\\1{9}"))   return "El celular no puede ser un número repetido (ej. 3333333333).";
        return null;
    }

    /**
     * Valida teléfono fijo:
     * - Puede ser vacío (opcional)
     * - Si se ingresa: entre 7 y 10 dígitos
     * - No puede ser todo ceros
     */
    public static String validarTelefonoFijo(String telefono) {
        telefono = telefono.trim();
        if (telefono.isEmpty()) return null; // opcional
        if (!telefono.matches("[0-9]+"))    return "El teléfono fijo solo puede contener dígitos.";
        if (telefono.length() < 7)          return "El teléfono fijo debe tener al menos 7 dígitos.";
        if (telefono.length() > 10)         return "El teléfono fijo no puede tener más de 10 dígitos.";
        if (telefono.matches("0+"))         return "El teléfono fijo no puede ser todo ceros.";
        return null;
    }

    /**
     * Valida que celular y teléfono fijo no sean iguales.
     */
    public static String validarCelularDistintoFijo(String celular, String telefono) {
        if (!telefono.trim().isEmpty() && celular.trim().equals(telefono.trim()))
            return "El celular y el teléfono fijo no pueden ser iguales.";
        return null;
    }

    /**
     * Valida dirección:
     * - Mínimo 5 caracteres
     * - No puede empezar con símbolo especial
     * - Permite letras, números, espacios y: # - . , /
     * - No puede ser solo números ni solo letras si se desea realismo
     * - Normaliza espacios dobles
     */
    public static String validarDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty())
            return "El campo Dirección es obligatorio.";
        String d = direccion.trim();
        if (d.length() < 5)
            return "La dirección debe tener al menos 5 caracteres.";
        if (!d.matches("[A-Za-z0-9ÁÉÍÓÚáéíóúÑñ #.,\\-\\/]+"))
            return "La dirección contiene caracteres no permitidos. Solo se permiten letras, números, #, -, ., , y /.";
        if (String.valueOf(d.charAt(0)).matches("[#.,\\-\\/]"))
            return "La dirección no puede empezar con un símbolo.";
        if (d.matches("[0-9 ]+"))
            return "La dirección no puede ser solo números.";
        return null;
    }

    /**
     * Valida salario:
     * - Mayor que 0
     * - No mayor a 100.000.000
     * Devuelve mensaje de error o null si es válido.
     */
    public static String validarSalarioBasico(double salario) {
        if (salario <= 0)           return "El salario base debe ser mayor que cero.";
        if (salario > 100_000_000)  return "El salario ingresado es demasiado alto (máximo $100.000.000).";
        return null;
    }

    /**
     * Valida salario según departamento con mensajes específicos.
     */
    public static boolean validarReglasSalarioDepartamento(double salario, String departamento) {
        if (salario <= 0) {
            JOptionPane.showMessageDialog(null,
                    "El salario base debe ser mayor que cero.", "Error de salario",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (salario > 100_000_000) {
            JOptionPane.showMessageDialog(null,
                    "El salario ingresado ($" + formatearSalario(salario) +
                    ") es demasiado alto. El máximo permitido es $100.000.000.",
                    "Salario inválido", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        switch (departamento) {
            case "Gerencia":
                if (salario < 15_000_000) {
                    JOptionPane.showMessageDialog(null,
                            "Gerencia requiere salario ≥ $15.000.000.\n" +
                            "Salario ingresado: $" + formatearSalario(salario),
                            "Salario insuficiente para Gerencia", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                break;
            case "Administrativo":
                if (salario < 2_100_000) {
                    JOptionPane.showMessageDialog(null,
                            "Administrativo requiere salario ≥ $2.100.000.\n" +
                            "Salario ingresado: $" + formatearSalario(salario),
                            "Salario insuficiente para Administrativo", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                if (salario >= 15_000_000) {
                    JOptionPane.showMessageDialog(null,
                            "Administrativo requiere salario < $15.000.000.\n" +
                            "Para salarios mayores, use el departamento Gerencia.",
                            "Salario excede el límite para Administrativo", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                break;
            case "Planta":
                if (salario != 2_000_000) {
                    JOptionPane.showMessageDialog(null,
                            "Planta debe tener salario base de exactamente $2.000.000.\n" +
                            "Salario ingresado: $" + formatearSalario(salario),
                            "Salario incorrecto para Planta", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                break;
        }
        return true;
    }

    /**
     * Valida todos los campos del formulario de una vez y devuelve lista de errores.
     * Retorna lista vacía si todo es válido.
     */
    public static List<String> validarFormularioCompleto(
            String cedula, String nombres, String apellidos,
            String celular, String direccion, String telefono,
            String salarioTexto, String departamento) {

        List<String> errores = new ArrayList<>();

        // Cédula
        String errCedula = validarCedula(cedula);
        if (errCedula != null) errores.add("• Cédula: " + errCedula);

        // Nombres
        String errNombres = validarNombres(nombres);
        if (errNombres != null) errores.add("• Nombres: " + errNombres);

        // Apellidos
        String errApellidos = validarApellidos(apellidos);
        if (errApellidos != null) errores.add("• Apellidos: " + errApellidos);

        // Celular
        String errCelular = validarCelular(celular);
        if (errCelular != null) errores.add("• Celular: " + errCelular);

        // Dirección
        String errDir = validarDireccion(direccion);
        if (errDir != null) errores.add("• Dirección: " + errDir);

        // Teléfono fijo (opcional)
        String errTel = validarTelefonoFijo(telefono);
        if (errTel != null) errores.add("• Teléfono fijo: " + errTel);

        // Celular vs Fijo
        if (errCelular == null && errTel == null) {
            String errDup = validarCelularDistintoFijo(celular, telefono);
            if (errDup != null) errores.add("• " + errDup);
        }

        // Salario
        if (salarioTexto == null || salarioTexto.trim().isEmpty()) {
            errores.add("• Salario base: El campo Salario base es obligatorio.");
        } else {
            double salario = convertirSalario(salarioTexto.trim());
            if (salario < 0) {
                errores.add("• Salario base: Formato inválido. Use solo dígitos (ej: 2500000).");
            } else {
                String errSal = validarSalarioBasico(salario);
                if (errSal != null) errores.add("• Salario base: " + errSal);
            }
        }

        // Departamento
        if (departamento == null || departamento.equals("Seleccione un departamento")) {
            errores.add("• Departamento: Debe seleccionar un departamento válido.");
        }

        return errores;
    }
}