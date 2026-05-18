package Clases;

public class EmpleadoFactory {
    public static Empleado crear(String departamento, String cedula, String nombres, String apellidos,
                                 String celular, String direccion, String telefonoFijo, double salarioBase) {
        if (departamento.equals("Gerencia")) {
            return new EmpleadoGerencia(cedula, nombres, apellidos, celular, direccion, telefonoFijo, salarioBase);
        }
        if (departamento.equals("Administrativo")) {
            return new EmpleadoAdministrativo(cedula, nombres, apellidos, celular, direccion, telefonoFijo, salarioBase);
        }
        return new EmpleadoPlanta(cedula, nombres, apellidos, celular, direccion, telefonoFijo, salarioBase);
    }
}
