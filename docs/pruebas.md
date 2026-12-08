# Pruebas realizadas

| Prueba | Resultado esperado | Resultado |
|---|---|---|
| Alta, modificacion, consulta y baja de departamento | Se guarda en la BD | OK |
| Alta de departamento con ID existente | "ID ya existe" | OK |
| Baja de departamento con profesores | "Departamento con profesores" | OK |
| Alta, modificacion, consulta y baja de profesor | Se guarda en la BD | OK |
| Profesor con departamento inexistente | "Departamento no existe" | OK |
| Baja de profesor con reservas | "Profesor con reservas" | OK |
| Alta, modificacion y cambio de disponibilidad de espacio | Se guarda en la BD | OK |
| Profesores del departamento 1 | Ana Martinez y Luis Garcia | OK |
| Reservas del profesor 1 / espacio 1 | 2 reservas | OK |
| Reserva solapada en el mismo espacio | "Espacio ocupado en ese horario" | OK |
| Reserva simultanea del mismo profesor | "Profesor ocupado en ese horario" | OK |
| Asistentes por encima de la capacidad | "Supera la capacidad" | OK |
| Reserva de espacio no disponible | "Espacio no disponible" | OK |
| Hora fin anterior a hora inicio | "Hora fin anterior a inicio" | OK |
| Crear, confirmar y cancelar reserva | Cambia el estado en la BD | OK |
| `fn_contar_reservas_profesor` (CallableStatement) | Profesor 1 -> 2, profesor 9 -> 0, baja a 0 tras cancelar | OK |
| BD parada | "Sin conexion con la BD" | OK |
