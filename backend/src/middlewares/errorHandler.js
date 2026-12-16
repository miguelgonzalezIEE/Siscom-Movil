import { ValidationError } from "../domain/scanValidation.js";

/**
 * Convierte errores internos a respuestas seguras sin filtrar contraseñas,
 * consultas SQL ni detalles del servidor a los dispositivos clientes.
 */
export function errorHandler(error, request, response, next) {
  if (response.headersSent) {
    return next(error);
  }

  if (error instanceof ValidationError) {
    return response.status(400).json({
      error: {
        code: "INVALID_SCAN",
        message: error.message,
      },
    });
  }

  console.error("Error no controlado:", error);
  return response.status(500).json({
    error: {
      code: "INTERNAL_ERROR",
      message: "No fue posible procesar la solicitud.",
    },
  });
}

/**
 * Responde de forma explícita cuando se consulta una ruta inexistente.
 */
export function notFoundHandler(request, response) {
  response.status(404).json({
    error: {
      code: "NOT_FOUND",
      message: "La ruta solicitada no existe.",
    },
  });
}
