import "dotenv/config";

/**
 * Convierte un puerto de entorno a un número seguro para el servidor HTTP.
 */
function readPort(value) {
  const port = Number.parseInt(value ?? "3000", 10);
  return Number.isInteger(port) && port > 0 ? port : 3000;
}

/**
 * Agrupa la configuración que puede cambiar entre desarrollo y producción.
 *
 * Las credenciales se leen exclusivamente desde .env o variables del servidor;
 * nunca deben copiarse a la aplicación Android ni confirmarse en Git.
 */
export const environment = Object.freeze({
  port: readPort(process.env.PORT),
  useMockDatabase: process.env.USE_MOCK_DATABASE !== "false",
  mysql: {
    host: process.env.MYSQL_HOST,
    port: readPort(process.env.MYSQL_PORT ?? "3306"),
    database: process.env.MYSQL_DATABASE,
    user: process.env.MYSQL_USER,
    password: process.env.MYSQL_PASSWORD,
    ssl: process.env.MYSQL_SSL === "true",
  },
});

/**
 * Verifica que la configuración de MySQL esté completa antes de abrir conexiones.
 */
export function validateEnvironment() {
  if (environment.useMockDatabase) return;

  const requiredValues = [
    environment.mysql.host,
    environment.mysql.database,
    environment.mysql.user,
    environment.mysql.password,
  ];

  if (requiredValues.some((value) => !value)) {
    throw new Error(
      "Falta configurar MYSQL_HOST, MYSQL_DATABASE, MYSQL_USER o MYSQL_PASSWORD.",
    );
  }
}
