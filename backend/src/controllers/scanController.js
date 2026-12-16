import { validateScanPayload } from "../domain/scanValidation.js";

/**
 * Crea controladores ligados a una fuente de datos concreta.
 *
 * Esta inyección permite usar memoria durante desarrollo y MySQL al tener
 * credenciales, sin alterar los endpoints que consumirá Android.
 */
export function createScanController(scanStore) {
  return {
    /**
     * Guarda un escaneo de manera idempotente usando scanId como clave externa.
     */
    async createScan(request, response, next) {
      try {
        const scan = validateScanPayload(request.body);
        const result = await scanStore.createOrGet(scan);

        response.status(result.created ? 201 : 200).json({
          data: {
            remoteId: String(result.scan.id),
            scanId: result.scan.scanId ?? result.scan.scan_id,
            alreadyExists: !result.created,
          },
        });
      } catch (error) {
        next(error);
      }
    },

    /**
     * Lista escaneos para una futura pantalla administrativa o de respaldo.
     */
    async listRecentScans(request, response, next) {
      try {
        const requestedLimit = Number.parseInt(request.query.limit ?? "50", 10);
        const limit = Number.isInteger(requestedLimit)
          ? Math.min(Math.max(requestedLimit, 1), 100)
          : 50;

        const scans = await scanStore.listRecent(limit);
        response.json({ data: scans });
      } catch (error) {
        next(error);
      }
    },
  };
}
