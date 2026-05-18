package Clases;

import java.util.ArrayList;
import java.util.List;

public class RepositorioEmpleados {
    private final ArrayList<Empleado> empleados = new ArrayList<>();

    public boolean existeCedula(String cedula) {
        return buscarPorCedula(cedula) != null;
    }

    /** Devuelve el empleado con ese celular, o null si no existe. Ignora al empleado con cedulaExcluir. */
    public Empleado buscarPorCelular(String celular, String cedulaExcluir) {
        for (Empleado e : empleados) {
            if (e.getCelular().equals(celular.trim())
                    && !e.getCedula().equalsIgnoreCase(cedulaExcluir)) {
                return e;
            }
        }
        return null;
    }

    /** Devuelve el empleado con ese teléfono fijo, o null si no existe. */
    public Empleado buscarPorTelefonoFijo(String telefono, String cedulaExcluir) {
        if (telefono == null || telefono.trim().isEmpty()) return null;
        for (Empleado e : empleados) {
            if (!e.getTelefonoFijo().trim().isEmpty()
                    && e.getTelefonoFijo().equals(telefono.trim())
                    && !e.getCedula().equalsIgnoreCase(cedulaExcluir)) {
                return e;
            }
        }
        return null;
    }

    /** Busca empleados con los mismos nombres y apellidos (case-insensitive). */
    public List<Empleado> buscarPorNombreCompleto(String nombres, String apellidos, String cedulaExcluir) {
        List<Empleado> resultado = new ArrayList<>();
        for (Empleado e : empleados) {
            if (e.getNombres().equalsIgnoreCase(nombres.trim())
                    && e.getApellidos().equalsIgnoreCase(apellidos.trim())
                    && !e.getCedula().equalsIgnoreCase(cedulaExcluir)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public boolean agregar(Empleado empleado) {
        if (existeCedula(empleado.getCedula())) return false;
        empleados.add(empleado);
        return true;
    }

    public boolean modificar(String cedulaOriginal, Empleado nuevo) {
        for (int i = 0; i < empleados.size(); i++) {
            if (empleados.get(i).getCedula().equalsIgnoreCase(cedulaOriginal)) {
                if (!cedulaOriginal.equalsIgnoreCase(nuevo.getCedula())
                        && existeCedula(nuevo.getCedula())) {
                    return false;
                }
                empleados.set(i, nuevo);
                return true;
            }
        }
        return false;
    }

    /** Elimina por cédula. Retorna true si encontró y eliminó. */
    public boolean eliminar(String cedula) {
        return empleados.removeIf(e -> e.getCedula().equalsIgnoreCase(cedula));
    }

    public Empleado buscarPorCedula(String cedula) {
        for (Empleado e : empleados) {
            if (e.getCedula().equalsIgnoreCase(cedula)) return e;
        }
        return null;
    }

    public List<Empleado> listarTodos() {
        return new ArrayList<>(empleados);
    }

    public List<Empleado> buscarPorNombreApellido(String texto) {
        List<Empleado> resultado = new ArrayList<>();
        String filtro = texto.toLowerCase();
        for (Empleado e : empleados) {
            if (e.getNombres().toLowerCase().contains(filtro)
                    || e.getApellidos().toLowerCase().contains(filtro)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Empleado> buscarPorDepartamento(String departamento) {
        List<Empleado> resultado = new ArrayList<>();
        for (Empleado e : empleados) {
            if (e.getDepartamento().equalsIgnoreCase(departamento)) resultado.add(e);
        }
        return resultado;
    }

    public List<Empleado> listarConSubsidio() {
        List<Empleado> resultado = new ArrayList<>();
        for (Empleado e : empleados) {
            if (e.calcularSubsidioTransporte() > 0) resultado.add(e);
        }
        return resultado;
    }
}