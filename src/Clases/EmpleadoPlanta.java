package Clases;

public class EmpleadoPlanta extends Empleado {
    public EmpleadoPlanta(String cedula, String nombres, String apellidos, String celular,
                          String direccion, String telefonoFijo, double salarioBase) {
        super(cedula, nombres, apellidos, celular, direccion, telefonoFijo, salarioBase);
    }

    @Override
    public String getDepartamento() {
        return "Planta";
    }
}
