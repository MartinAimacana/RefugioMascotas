# RefugioMascotas — Progreso 2
Sistema de adopción responsable de perros, Programación III (ISWZ2102), UDLA.
Integrantes: Martin Aimacaña, Mateo Suarez, Mathias Freire y Marco Cueva. Docente: Ms. Byron Rodriguez.

## Ejecución
Java SE 17 o superior. Windows: doble clic en `ejecutar.cmd` (JDK en PATH), o `java -jar RefugioMascotas.jar`. IntelliJ: abrir la carpeta, marcar `src` como Sources Root, seleccionar JDK 17+ y ejecutar `Main.java`. No hay dependencias externas.

Usuarios de demostración: `admin`, `veterinario`, `conducta`, `evaluador`, `maria`, todos con contraseña `clave123*`. Son datos de prueba, no credenciales de producción. El sistema trabaja en memoria y recarga sus ejemplos al reiniciar; cerrar sesión conserva la sesión de datos en ejecución.

## Demostración
1. Admin: Gestión de perros; registrar Milo (edad 0 produce error; edad 2 permite registrar). Veterinario y conducta: controles e historial.
2. Evaluador: seleccionar Nala / Maria Lopez en solicitudes; Evaluar solicitud seleccionada; 100/100. Seleccionar evaluación Nala, clic en puntaje para desglose, registrar decisión Aprobado. Nala queda retirada.
3. `java -cp bin Verificacion` si se compilaron también las pruebas. Para compilar pruebas en Windows, después de ejecutar el script de compilación: `javac -encoding UTF-8 -cp bin -d bin pruebas/Verificacion.java` y `java -cp bin Verificacion`.

## Organización
- `src/modelo`: entidades y roles.
- `src/negocio`: gestores, validaciones, datos de demostración.
- `src/estructuras`: lista enlazada, búsqueda binaria, Quicksort e inserción.
- `src/interfaz`: Swing.
- `src/excepciones`: excepciones de negocio.
- `pruebas`: verificaciones ejecutables y captura de interfaz bajo escritorio virtual.
- `evidencias`: salidas reales de pruebas, capturas y UML.

## Cambios de revisión
Se impide aprobar con datos actuales no elegibles, solicitud inexistente o puntaje actual inferior a 80; se protege la eliminación de perros con solicitudes/historial; se conserva preferencia al repetir solicitud. Se mantienen pesos académicos y decisiones humanas. Persistencia, seguimiento, seguridad de producción y criterios avanzados de empate pendientes.

## Repositorio
Repositorio: https://github.com/MartinAimacana/RefugioMascotas (publicación no verificada). El ZIP original no incluye .git. Integrar los cambios al repositorio existente conservando historial; cada integrante debe registrar sus aportes reales, no fabricar commits.
