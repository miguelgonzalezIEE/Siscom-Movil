/**
 * Campos de texto obligatorios para identificar de manera completa un escaneo.
 */
const REQUIRED_TEXT_FIELDS = [
  "scanId",
  "tipoActa",
  "seccion",
  "casilla",
  "tipoEleccion",
  "folio",
  "distrito",
  "scannedBy",
  "scanDate",
  "scanTime",
];

/**
 * Error que representa datos enviados por el cliente que no cumplen el contrato.
 */
export class ValidationError extends Error {
  constructor(message) {
    super(message);
    this.name = "ValidationError";
  }
}

/**
 * Normaliza texto sin eliminar códigos válidos que incluyen ceros a la izquierda.
 */
function requiredText(value, fieldName) {
  if (typeof value !== "string" || value.trim().length === 0) {
    throw new ValidationError(`El campo ${fieldName} es obligatorio.`);
  }

  return value.trim();
}

/**
 * Acepta números opcionales y rechaza valores no numéricos de forma explícita.
 */
function optionalNumber(value, fieldName) {
  if (value === null || value === undefined) return null;

  const number = Number(value);
  if (!Number.isFinite(number)) {
    throw new ValidationError(`El campo ${fieldName} debe ser numérico.`);
  }

  return number;
}

/**
 * Valida y devuelve un contrato estable para insertar un escaneo.
 *
 * Mantener esta forma desacoplada permite que Android conserve su modelo local
 * y que el backend adapte los nombres de las futuras tablas institucionales.
 */
export function validateScanPayload(payload) {
  if (!payload || typeof payload !== "object") {
    throw new ValidationError("El cuerpo de la solicitud debe contener un escaneo.");
  }

  for (const fieldName of REQUIRED_TEXT_FIELDS) {
    requiredText(payload[fieldName], fieldName);
  }

  const scannedAtMillis = Number(payload.scannedAtMillis);
  if (!Number.isSafeInteger(scannedAtMillis) || scannedAtMillis <= 0) {
    throw new ValidationError("El campo scannedAtMillis debe ser una fecha válida.");
  }

  const latitude = optionalNumber(payload.latitude, "latitude");
  const longitude = optionalNumber(payload.longitude, "longitude");
  if (latitude !== null && (latitude < -90 || latitude > 90)) {
    throw new ValidationError("La latitud debe estar entre -90 y 90.");
  }
  if (longitude !== null && (longitude < -180 || longitude > 180)) {
    throw new ValidationError("La longitud debe estar entre -180 y 180.");
  }

  return {
    scanId: requiredText(payload.scanId, "scanId"),
    tipoActa: requiredText(payload.tipoActa, "tipoActa"),
    seccion: requiredText(payload.seccion, "seccion"),
    casilla: requiredText(payload.casilla, "casilla"),
    tipoEleccion: requiredText(payload.tipoEleccion, "tipoEleccion"),
    folio: requiredText(payload.folio, "folio"),
    distrito: requiredText(payload.distrito, "distrito"),
    municipio: typeof payload.municipio === "string" ? payload.municipio.trim() || null : null,
    scannedBy: requiredText(payload.scannedBy, "scannedBy"),
    scanDate: requiredText(payload.scanDate, "scanDate"),
    scanTime: requiredText(payload.scanTime, "scanTime"),
    scannedAtMillis,
    latitude,
    longitude,
    address: typeof payload.address === "string" ? payload.address.trim() || null : null,
    city: typeof payload.city === "string" ? payload.city.trim() || null : null,
    state: typeof payload.state === "string" ? payload.state.trim() || null : null,
    country: typeof payload.country === "string" ? payload.country.trim() || null : null,
  };
}
