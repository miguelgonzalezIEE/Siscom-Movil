import { createApp } from "./app.js";
import { createScanStore } from "./data/createScanStore.js";
import { environment, validateEnvironment } from "./config/environment.js";

/**
 * Arranca el servidor HTTP después de validar configuración y fuente de datos.
 */
async function startServer() {
  validateEnvironment();

  const scanStore = createScanStore(environment);
  const databaseStatus = await scanStore.healthCheck();
  const app = createApp(scanStore);

  const server = app.listen(environment.port, () => {
    console.log(
      `QRControl API en http://localhost:${environment.port} usando ${databaseStatus.database}.`,
    );
  });

  /**
   * Cierra conexiones de red y MySQL para no interrumpir escrituras en curso.
   */
  const shutdown = async () => {
    console.log("Deteniendo QRControl API…");
    server.close(async () => {
      await scanStore.close();
      process.exit(0);
    });
  };

  process.once("SIGINT", shutdown);
  process.once("SIGTERM", shutdown);
}

startServer().catch((error) => {
  console.error("No fue posible iniciar QRControl API:", error.message);
  process.exit(1);
});
