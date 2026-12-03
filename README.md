# Sistema de control de asistencia Lucas

Proyecto del examen final de Java Web: API REST con Java 21, Spring Boot, PostgreSQL, JPA y Swagger UI.

## 1. Requisitos

- JDK 21
- Maven 3.9 o superior (o usar Maven Wrapper si se agrega)
- Base de datos PostgreSQL, por ejemplo Supabase

## 2. Variables de entorno

Si no se cargan variables de base de datos, la aplicación inicia con una base H2 temporal
en memoria. Los datos se borran al detener la aplicación. Esta opción sirve únicamente
para pruebas locales; el examen requiere configurar Supabase en Render.

La aplicación requiere estas tres variables:

- `DB_URL`: URL JDBC de PostgreSQL
- `DB_USERNAME`: usuario de PostgreSQL
- `DB_PASSWORD`: contraseña de PostgreSQL

Ejemplo PowerShell (reemplazar los valores por los datos reales de Supabase):

```powershell
$env:DB_URL="jdbc:postgresql://HOST-POOLER:5432/postgres?sslmode=require"
$env:DB_USERNAME="postgres.ID_DEL_PROYECTO"
$env:DB_PASSWORD="TU_CONTRASENA"
mvn spring-boot:run
```

No subas contraseñas a GitHub.

Para probar sin PostgreSQL en este equipo:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn spring-boot:run
```

Si el puerto 8080 está ocupado por otro programa, inicie en el puerto 8081:

```powershell
$env:PORT="8081"
mvn spring-boot:run
```

## 3. Swagger

Con la aplicación iniciada:

`http://localhost:8080/swagger-ui.html` (o el puerto configurado en `PORT`).

## 4. Endpoints principales

### Empleados

- `GET /api/empleados`
- `GET /api/empleados/activos`
- `GET /api/empleados/presentes`
- `GET /api/empleados/{id}`
- `POST /api/empleados`
- `PUT /api/empleados/{id}`
- `PATCH /api/empleados/{id}/desactivar`

Ejemplo de empleado:

```json
{
  "cedula": "4521367",
  "nombre": "Laura",
  "apellido": "Benitez",
  "cargo": "Cajera",
  "departamento": {"id": 1}
}
```

El campo `departamento` puede omitirse o enviarse como `null` si el empleado todavía no tiene departamento.

### Departamentos

- `GET /api/departamentos`
- `GET /api/departamentos/{id}`
- `POST /api/departamentos`
- `PUT /api/departamentos/{id}`
- `DELETE /api/departamentos/{id}` (solo si no tiene empleados)

Ejemplo:

```json
{
  "nombre": "Administracion"
}
```

### Marcaciones

- `GET /api/marcaciones`
- `GET /api/marcaciones/empleado/{empleadoId}`
- `GET /api/marcaciones/fecha?fecha=2026-12-01`
- `GET /api/marcaciones/empleado/{empleadoId}/horas?fecha=2026-12-01`
- `POST /api/marcaciones/entrada`
- `POST /api/marcaciones/salida`

Cuerpo para entrada o salida:

```json
{
  "empleadoId": 1,
  "observacion": "Turno mañana"
}
```

La fecha y hora se generan en el servidor usando `America/Asuncion`. No se acepta fecha/hora enviada por el cliente.

## 5. Orden recomendado para probar en Swagger

1. Crear dos departamentos (por ejemplo Administración y Ventas).
2. Crear cinco empleados, asociando el departamento con `{"id": 1}` o `{"id": 2}`.
3. Registrar entrada y salida de tres empleados con `POST /api/marcaciones/entrada` y `POST /api/marcaciones/salida`.
4. Consultar `GET /api/empleados/presentes`.
5. Consultar las horas de un empleado con `GET /api/marcaciones/empleado/1/horas?fecha=AAAA-MM-DD`.
6. Probar reglas: doble entrada, salida sin entrada, empleado inactivo.

Los IDs reales son los que devuelva Swagger al crear cada registro. No asumas que siempre serán 1, 2 y 3 si ya existen datos en la base.

## 6. Despliegue en Render

El Dockerfile está en la raíz. Crear un Web Service desde el repositorio GitHub con entorno Docker y cargar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en Environment Variables. Health Check Path: `/actuator/health`.

## 7. Lógica del examen

- Una nueva ENTRADA se permite si no hay marcaciones previas o la última es SALIDA.
- Una nueva SALIDA se permite únicamente si la última marcación es ENTRADA.
- Los empleados inactivos no pueden marcar.
- Horas trabajadas suma cada par ENTRADA-SALIDA completo de la fecha y redondea a dos decimales.
- Empleados presentes son los activos cuya última marcación es ENTRADA.

## 8. Entrega del examen

Consulta [ENTREGA.md](./ENTREGA.md) para la respuesta de investigación y la lista
de evidencias que pide la consigna. La entrega requiere publicar este proyecto
en un repositorio público de GitHub, conectarlo a Supabase y desplegarlo en Render;
la base H2 local no sustituye esos pasos.
