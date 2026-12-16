/**
 * Almacenamiento temporal para desarrollar sin credenciales ni servidor MySQL.
 *
 * Sus datos viven únicamente mientras el proceso de Node está encendido. No debe
 * utilizarse en producción; sirve para probar el contrato HTTP desde Android.
 */
export class InMemoryScanStore {
  #scansById = new Map();
  #nextId = 1;

  /**
   * Inserta un escaneo o devuelve el ya existente para hacer POST idempotente.
   */
  async createOrGet(scan) {
    const existing = this.#scansById.get(scan.scanId);
    if (existing) {
      return { scan: existing, created: false };
    }

    const savedScan = {
      id: this.#nextId++,
      ...scan,
      createdAt: new Date().toISOString(),
    };
    this.#scansById.set(scan.scanId, savedScan);
    return { scan: savedScan, created: true };
  }

  /**
   * Devuelve los escaneos más recientes, limitado para no cargar listas enormes.
   */
  async listRecent(limit) {
    return [...this.#scansById.values()]
      .sort((first, second) => second.scannedAtMillis - first.scannedAtMillis)
      .slice(0, limit);
  }

  /**
   * Mantiene el mismo contrato de verificación que el almacén de MySQL.
   */
  async healthCheck() {
    return { database: "mock" };
  }

  /**
   * No hay conexiones que cerrar en el almacenamiento temporal.
   */
  async close() {}
}
