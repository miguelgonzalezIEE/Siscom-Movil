# QRControl API

Backend Node.js/Express para recibir escaneos de QRControl. La aplicación Android
nunca se conecta directamente a MySQL: llama a esta API mediante HTTPS.

## Desarrollo sin MySQL

1. Instala Node.js 20 o superior.
2. En esta carpeta ejecuta `npm install`.
3. Copia `.env.example` como `.env`.
4. Conserva `USE_MOCK_DATABASE=true`.
5. Ejecuta `npm run dev`.
6. Comprueba `GET http://localhost:3000/health`.

Con el almacén temporal, los datos se pierden al detener el proceso. Solo permite
probar el contrato antes de recibir la instancia institucional.

## Conectar MySQL

1. Un administrador ejecuta [sql/schema.sql](sql/schema.sql) en MySQL 8+.
2. Copia `.env.example` como `.env`.
3. Define `USE_MOCK_DATABASE=false` y las variables `MYSQL_*`.
4. Si el servidor exige TLS, establece `MYSQL_SSL=true`.
5. Inicia con `npm start`.

`.env` contiene secretos y está ignorado por Git.

## Contrato que usa Android

### Crear o sincronizar un escaneo

`POST /api/v1/scans`

El cuerpo JSON usa las propiedades camelCase:

```json
{
  "scanId": "UUID-generado-por-Android",
  "tipoActa": "2",
  "seccion": "124",
  "casilla": "B1",
  "tipoEleccion": "D",
  "folio": "00401",
  "distrito": "MR",
  "municipio": "Ejemplo",
  "scannedBy": "usuario",
  "scanDate": "08/12/2026",
  "scanTime": "12:30:00",
  "scannedAtMillis": 1796754600000,
  "latitude": null,
  "longitude": null,
  "address": null,
  "city": null,
  "state": null,
  "country": null
}
```

La API usa `scanId` como clave única. Reenviar un registro por una conexión
inestable no crea duplicados: responde 200 con `alreadyExists: true`.

## Antes de producción

- Publicar solamente con HTTPS.
- Agregar autenticación mediante tokens y autorización por rol.
- Restringir la red de MySQL para que acepte conexiones solo desde la API.
- Usar secretos del servicio de despliegue, nunca archivos incluidos en Git.
