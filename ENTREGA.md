# Entrega del examen: Control de Asistencia Lucas

## Enlaces de publicación

- Repositorio público de GitHub: https://github.com/Rodrigo-Lu/control-asistencia-lucas
- Swagger desplegado en Render: pendiente de publicar.

## Respuesta de investigación

La fecha y hora debe asignarlas el servidor porque el cliente podría modificar el
reloj de su dispositivo o enviar una hora falsa. Así todas las marcaciones usan
una referencia común y confiable. Como controles adicionales, agregaría
autenticación individual y vinculación de la cuenta a un dispositivo autorizado.
Para un control presencial también se puede verificar la ubicación dentro de la
empresa, respetando el consentimiento y la privacidad del empleado.

## Evidencias que exige la consigna

Capturar las respuestas de Swagger desplegado en Render, incluyendo el endpoint,
el código HTTP y el cuerpo de respuesta:

- Cada endpoint: una respuesta exitosa y una respuesta de error.
- Las pruebas de reglas de asistencia: doble entrada, salida sin entrada,
  doble salida y empleado inactivo.
- Las consultas de empleados, marcaciones por empleado, marcaciones por fecha,
  empleados presentes y horas trabajadas.
- Supabase Table Editor mostrando las tablas `empleados`, `marcaciones` y
  `departamentos` con datos.

## Datos mínimos requeridos en Render

- Al menos 2 departamentos.
- Al menos 5 empleados.
- Una jornada completa (entrada y salida) para 3 empleados.

## Datos de prueba sugeridos para Swagger

Crear los departamentos mediante `POST /api/departamentos`, una solicitud por vez:

```json
{"nombre":"Administracion"}
```

```json
{"nombre":"Ventas"}
```

Luego crear cinco empleados mediante `POST /api/empleados`. Usa los IDs reales que
devuelva la API para asociar el departamento:

```json
{"cedula":"4521367","nombre":"Laura","apellido":"Benitez","cargo":"Cajera","departamento":{"id":1}}
```

```json
{"cedula":"3890112","nombre":"Carlos","apellido":"Gaona","cargo":"Repositor","departamento":{"id":2}}
```

```json
{"cedula":"5102774","nombre":"Andrea","apellido":"Villalba","cargo":"Supervisora","departamento":{"id":1}}
```

```json
{"cedula":"4762153","nombre":"Mateo","apellido":"Gimenez","cargo":"Auxiliar","departamento":{"id":2}}
```

```json
{"cedula":"4982316","nombre":"Sofia","apellido":"Acosta","cargo":"Asistente","departamento":{"id":1}}
```

Para cada uno de los tres primeros empleados, enviar su ID real a
`POST /api/marcaciones/entrada` y luego a `POST /api/marcaciones/salida`.
Deja unos minutos entre ambas marcaciones si necesitas que el cálculo de horas
muestre una cantidad distinta de cero.

Antes de entregar, reemplazar los enlaces pendientes por las URLs reales y
adjuntar las capturas requeridas.
