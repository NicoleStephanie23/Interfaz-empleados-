package Clases;

public abstract class Empleado {
    private String cedula;
    private String nombres;
    private String apellidos;
    private String celular;
    private String direccion;
    private String telefonoFijo;
    private double salarioBase;

    public Empleado(String cedula, String nombres, String apellidos, String celular,
                    String direccion, String telefonoFijo, double salarioBase) {
        this.cedula = cedula;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.celular = celular;
        this.direccion = direccion;
        this.telefonoFijo = telefonoFijo;
        this.salarioBase = salarioBase;
    }

    public abstract String getDepartamento();

    public double calcularSubsidioTransporte() {
        // Polimorfismo: cada subclase puede cambiar la regla si se requiere.
        if ((getDepartamento().equals("Administrativo") || getDepartamento().equals("Planta"))
                && salarioBase >= 2000000 && salarioBase <= 4000000) {
            return 162000; // Valor editable. Cambiar si el profesor exige otro valor.
        }
        return 0;
    }

    public Object[] toFila() {
        return new Object[]{
            cedula, nombres, apellidos, celular, direccion, telefonoFijo,
            salarioBase, getDepartamento(), calcularSubsidioTransporte()
        };
    }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefonoFijo() { return telefonoFijo; }
    public void setTelefonoFijo(String telefonoFijo) { this.telefonoFijo = telefonoFijo; }
    public double getSalarioBase() { return salarioBase; }
    public void setSalarioBase(double salarioBase) { this.salarioBase = salarioBase; }
}
