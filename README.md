# Proyecto Empleados POO - Java NetBeans/Swing

Este proyecto cumple con la estructura solicitada:

- `Principal`: contiene `Main.java`.
- `Clases`: contiene clases con constructor, métodos, encapsulamiento, herencia y polimorfismo.
- `Interfaz`: contiene el `JFrame` principal.
- `Fondos_Imagenes`: paquete reservado para imágenes/fondos.

## Opción usada

Se usa `ArrayList`, no base de datos.

## Validaciones implementadas

- Cédula alfanumérica, sin signo negativo.
- Nombres y apellidos solo permiten letras y espacios mientras se escribe.
- Celular y teléfono solo permiten números mientras se escribe.
- Salario solo permite números mientras se escribe.
- Campos obligatorios.
- No permite cédula repetida.
- No permite números negativos.
- Valida salarios según departamento:
  - Gerencia: salario >= 15.000.000
  - Administrativo: salario >= 2.100.000 y < 15.000.000
  - Planta: salario igual a 2.000.000
- Subsidio de transporte para Administrativo y Planta con salario entre 2.000.000 y 4.000.000.

## Cómo abrir en NetBeans

1. Abrir NetBeans.
2. Ir a **File > Open Project**.
3. Seleccionar la carpeta `ProyectoEmpleadosPOO`.
4. Ejecutar `Principal.Main`.

También puedes crear un proyecto Java Application nuevo y copiar la carpeta `src` dentro del proyecto.
