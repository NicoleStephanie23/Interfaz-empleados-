package Clases;

public class EmpleadoGerencia extends Empleado {
    public EmpleadoGerencia(String cedula, String nombres, String apellidos, String celular,
                            String direccion, String telefonoFijo, double salarioBase) {
        super(cedula, nombres, apellidos, celular, direccion, telefonoFijo, salarioBase);
    }

    @Override
    public String getDepartamento() {
        return "Gerencia";
    }

    @Override
    public double calcularSubsidioTransporte() {
        return 0;
    }
}
