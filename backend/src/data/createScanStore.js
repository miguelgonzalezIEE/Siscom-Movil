import { InMemoryScanStore } from "./InMemoryScanStore.js";
import { MySqlScanStore } from "./MySqlScanStore.js";

/**
 * Selecciona la fuente de datos sin exponer ese detalle a rutas ni controladores.
 */
export function createScanStore(environment) {
  return environment.useMockDatabase
    ? new InMemoryScanStore()
    : new MySqlScanStore(environment.mysql);
}
