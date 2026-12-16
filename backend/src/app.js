import express from "express";
import { errorHandler, notFoundHandler } from "./middlewares/errorHandler.js";
import { createScanRouter } from "./routes/scanRoutes.js";

/**
 * Crea la aplicación HTTP sin iniciar el puerto; facilita pruebas y reutilización.
 */
export function createApp(scanStore) {
  const app = express();

  app.disable("x-powered-by");
  app.use(express.json({ limit: "64kb" }));

  /**
   * No requiere autenticación durante el desarrollo local. Antes de publicar
   * el servidor, debe agregarse autenticación con tokens y autorización por rol.
   */
  app.get("/health", async (request, response, next) => {
    try {
      const status = await scanStore.healthCheck();
      response.json({ status: "ok", ...status });
    } catch (error) {
      next(error);
    }
  });

  app.use("/api/v1/scans", createScanRouter(scanStore));
  app.use(notFoundHandler);
  app.use(errorHandler);

  return app;
}
