# SmartFit puerto el Llano - gestión de membresías

Proyecto para el examen transversal de Desarrollo Orientado a Objetos (Duoc UC). Es una aplicacion de escritorio hecha en JavaFX y conectada a MySQL para administrar socios y membresías de un gimnasio.

## Que hace el sistema
* Permite crear, editar, eliminar y listar membresías (planes estándar y guiados).
* Valida los datos antes de guardar (RUT chileno, código MEM-0000 y campos obligatorios).
* Calcula el costo total según el tipo de plan elegido.
* Filtra por tipo de plan y busca por código, RUT o nombre del socio.
* Cambia el color de cada fila de la tabla según el estado de la membresía.

## Requisitos para ejecutarlo
* Java 21
* MySQL
* Maven

## Pasos para correr el proyecto
1. Ejecutar el archivo `documentacion/smartfit.sql` en MySQL para crear la base de datos y las tablas.
2. Revisar el usuario y contraseña de MySQL en la clase `Conexion.java`.
3. Abrir el proyecto en IntelliJ IDEA y ejecutar la clase `Launcher.java`.