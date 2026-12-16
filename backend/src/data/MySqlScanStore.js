import mysql from "mysql2/promise";

/**
 * Implementación de persistencia para la tabla scans de MySQL.
 *
 * El pool se crea una sola vez y utiliza sentencias preparadas para que los
 * valores recibidos desde la API nunca formen parte del texto SQL.
 */
export class MySqlScanStore {
  constructor(mysqlConfig) {
    this.pool = mysql.createPool({
      host: mysqlConfig.host,
      port: mysqlConfig.port,
      database: mysqlConfig.database,
      user: mysqlConfig.user,
      password: mysqlConfig.password,
      ssl: mysqlConfig.ssl ? { rejectUnauthorized: true } : undefined,
      waitForConnections: true,
      connectionLimit: 10,
      queueLimit: 0,
    });
  }

  /**
   * Inserta un escaneo o actualiza sus metadatos al reintentar el mismo scan_id.
   */
  async createOrGet(scan) {
    const values = [
      scan.scanId,
      scan.tipoActa,
      scan.seccion,
      scan.casilla,
      scan.tipoEleccion,
      scan.folio,
      scan.distrito,
      scan.municipio,
      scan.scannedBy,
      scan.scanDate,
      scan.scanTime,
      scan.scannedAtMillis,
      scan.latitude,
      scan.longitude,
      scan.address,
      scan.city,
      scan.state,
      scan.country,
    ];

    const [result] = await this.pool.execute(
      `INSERT INTO scans (
          scan_id, tipo_acta, seccion, casilla, tipo_eleccion, folio, distrito,
          municipio, scanned_by, scan_date, scan_time, scanned_at_millis,
          latitude, longitude, address, city, state, country
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE
          tipo_acta = VALUES(tipo_acta),
          seccion = VALUES(seccion),
          casilla = VALUES(casilla),
          tipo_eleccion = VALUES(tipo_eleccion),
          folio = VALUES(folio),
          distrito = VALUES(distrito),
          municipio = VALUES(municipio),
          scanned_by = VALUES(scanned_by),
          scan_date = VALUES(scan_date),
          scan_time = VALUES(scan_time),
          scanned_at_millis = VALUES(scanned_at_millis),
          latitude = VALUES(latitude),
          longitude = VALUES(longitude),
          address = VALUES(address),
          city = VALUES(city),
          state = VALUES(state),
          country = VALUES(country),
          updated_at = CURRENT_TIMESTAMP`,
      values,
    );

    const [rows] = await this.pool.execute(
      "SELECT * FROM scans WHERE scan_id = ? LIMIT 1",
      [scan.scanId],
    );

    return {
      scan: rows[0],
      created: result.affectedRows === 1,
    };
  }

  /**
   * Devuelve los registros recientes usando un límite validado por el controlador.
   */
  async listRecent(limit) {
    const [rows] = await this.pool.execute(
      "SELECT * FROM scans ORDER BY scanned_at_millis DESC LIMIT ?",
      [limit],
    );
    return rows;
  }

  /**
   * Verifica la conexión al iniciar el servidor sin modificar datos.
   */
  async healthCheck() {
    await this.pool.query("SELECT 1");
    return { database: "mysql" };
  }

  /**
   * Cierra el pool durante una detención ordenada del proceso.
   */
  async close() {
    await this.pool.end();
  }
}
