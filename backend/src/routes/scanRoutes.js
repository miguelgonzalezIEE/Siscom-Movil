import { Router } from "express";
import { createScanController } from "../controllers/scanController.js";

/**
 * Expone el contrato HTTP estable para sincronizar el historial de escaneos.
 */
export function createScanRouter(scanStore) {
  const router = Router();
  const controller = createScanController(scanStore);

  router.post("/", controller.createScan);
  router.get("/", controller.listRecentScans);

  return router;
}
