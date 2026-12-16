# Requerimientos de QRControl

> Última actualización: 9 de diciembre de 2026  
> Estado: documento vivo; debe actualizarse cuando el Instituto defina reglas operativas.

## 1. Propósito

QRControl registra el movimiento de paquetes identificados por un código QR. Varios
operadores pueden escanear el mismo paquete en distintos lugares del proceso
logístico, incluso cuando no existe conexión a internet.

La aplicación conserva el historial localmente y, cuando exista la infraestructura
institucional, lo sincronizará con una API segura y una base de datos MySQL.

## 2. Requerimientos confirmados

### 2.1 Aplicación Android

| ID | Requerimiento | Estado |
|---|---|---|
| APP-01 | La aplicación se desarrolla para Android con Kotlin, Jetpack Compose y arquitectura MVVM. | Implementado |
| APP-02 | Debe incluir pantalla de inicio, inicio de sesión, escáner, historial y detalle de un escaneo. | Implementado |
| APP-03 | La interfaz usa el tema visual institucional SISCOM. | Implementado |
| APP-04 | Las pantallas reutilizan componentes visuales para mantener colores, bordes y espaciados consistentes. | Implementado |
| APP-05 | La aplicación debe funcionar sin internet para registrar escaneos. | Implementado localmente |

### 2.2 Formato y datos del QR

| ID | Requerimiento | Estado |
|---|---|---|
| QR-01 | El QR contiene seis campos separados por `\|`. | Implementado |
| QR-02 | Orden: `tipoActa\|seccion\|casilla\|tipoEleccion\|folio\|distrito`. | Implementado |
| QR-03 | Los campos se manejan como texto para conservar ceros a la izquierda. | Implementado |
| QR-04 | El `folio` identifica de forma única al paquete. | Confirmado |
| QR-05 | El QR no debe cambiar al agregar seguimiento; el estado se guardará externamente. | Confirmado |

Ejemplo de QR:

```text
2|124|B1|D|00401|MR
```

### 2.3 Escaneo e historial local

| ID | Requerimiento | Estado |
|---|---|---|
| SCAN-01 | Cada movimiento de escaneo genera un `scanId` UUID independiente. | Implementado |
| SCAN-02 | El mismo folio puede ser escaneado por operadores distintos y en ubicaciones distintas. | Implementado localmente |
| SCAN-03 | Se guarda fecha, hora, usuario, datos QR, coordenadas y dirección cuando están disponibles. | Implementado |
| SCAN-04 | Se conserva un historial local visible, con listado y pantalla de detalle. | Implementado |
| SCAN-05 | La aplicación alerta al operador si ya registró ese mismo folio en el dispositivo. | Implementado |
| SCAN-06 | Un folio duplicado para el mismo operador no debe crear un segundo registro local. | Implementado |
| SCAN-07 | La ubicación se solicita únicamente después de que el folio pasa la validación local. | Implementado |

> La regla actual de duplicidad es provisional: `folio + usuario`. Cuando se
> definan los estados de seguimiento, probablemente cambiará a
> `folio + usuario + estado`.

### 2.4 Catálogo de secciones

| ID | Requerimiento | Estado |
|---|---|---|
| CAT-01 | La aplicación consulta un archivo Excel incluido en assets. | Implementado |
| CAT-02 | La sección se obtiene de la columna G del Excel. | Implementado |
| CAT-03 | El distrito se obtiene de la columna E. | Implementado |
| CAT-04 | El municipio se obtiene de la columna D. | Implementado |
| CAT-05 | El catálogo completa distrito y municipio después de validar un QR. | Implementado |

### 2.5 Sincronización y backend

| ID | Requerimiento | Estado |
|---|---|---|
| SYNC-01 | Room es la fuente local de datos y permite trabajar sin red. | Implementado |
| SYNC-02 | Cada registro conserva estado de sincronización: `PENDING`, `SYNCED` o `ERROR`. | Implementado |
| SYNC-03 | WorkManager debe sincronizar registros pendientes cuando exista conexión. | Implementado, desactivado hasta configurar API |
| SYNC-04 | La app consume una API HTTPS; no se conecta directamente a MySQL. | Diseñado |
| SYNC-05 | El backend usa Node.js, Express y MySQL. | Estructura creada |
| SYNC-06 | El backend puede operar temporalmente con almacenamiento en memoria para desarrollo. | Implementado |
| SYNC-07 | `scanId` permite reintentos idempotentes sin duplicar el mismo evento. | Implementado |
| SYNC-08 | Las credenciales MySQL solo existen en variables de entorno del servidor. | Diseñado |

## 3. Modelo conceptual de seguimiento

Un paquete se identifica por su `folio`. Cada lectura crea un evento de
movimiento distinto.

```text
Paquete: folio 00401
├── Evento 1: Miguel registra entrada en origen.
├── Evento 2: Arturo recibe en punto intermedio.
└── Evento 3: Rogelio recibe en destino final.
```

Datos esperados por evento:

| Campo | Descripción |
|---|---|
| `folio` | Identificador único y fijo del paquete. |
| `scanId` | UUID único para el evento individual. |
| `userId` | Identificador estable del operador autenticado. |
| `trackingStatus` | Estado o etapa logística. Pendiente de definir. |
| `scannedAt` | Fecha y hora del movimiento. |
| `location` | Punto, coordenadas y dirección disponibles. |
| `syncStatus` | Estado del envío a la API. |

## 4. Decisiones pendientes

### 4.1 Usuarios y autenticación

| ID | Pregunta pendiente | Impacto |
|---|---|---|
| AUTH-01 | ¿Existen cuentas institucionales en Microsoft, Google Workspace, Active Directory u otro proveedor? | Define si se usará OAuth/OpenID Connect o usuarios propios. |
| AUTH-02 | Si no existen cuentas institucionales, ¿quién administrará el alta, baja y cambio de contraseña de los usuarios? | Define tablas, roles y endpoints de usuarios. |
| AUTH-03 | ¿Cuál es el identificador estable de cada operador: número de empleado, correo institucional o clave interna? | Sustituye el nombre visible usado provisionalmente. |
| AUTH-04 | ¿Qué roles existen: operador, supervisor, administrador u otros? | Define permisos de lectura, edición y consulta. |
| AUTH-05 | ¿Se permitirá seguir escaneando con una sesión válida pero sin conexión? | Define la política offline de sesión. |

> Las credenciales de demostración actuales no son seguridad real y solo deben
> existir durante desarrollo. En producción, las contraseñas se validan en el
> servidor y nunca se incluyen dentro del APK.

### 4.2 Seguimiento de paquetes

| ID | Pregunta pendiente | Impacto |
|---|---|---|
| TRACK-01 | ¿Cuáles son los estados oficiales del seguimiento? | Define `trackingStatus`. |
| TRACK-02 | ¿Qué transiciones se permiten entre estados? | Evita movimientos inválidos. |
| TRACK-03 | ¿Un mismo usuario puede registrar el mismo folio en estados distintos? | Ajusta la regla de duplicidad. |
| TRACK-04 | ¿Un supervisor puede corregir, cancelar o repetir un movimiento? | Define auditoría y permisos especiales. |
| TRACK-05 | ¿Qué debe ocurrir cuando dos usuarios registran el mismo paquete casi al mismo tiempo? | Define validación del servidor y resolución de conflictos. |
| TRACK-06 | ¿La ubicación es obligatoria, opcional o depende del estado? | Define permisos y validación de GPS. |

### 4.3 MySQL, API y despliegue

| ID | Pregunta pendiente | Impacto |
|---|---|---|
| API-01 | ¿Cuál es el host, puerto y versión de MySQL institucional? | Configuración del backend. |
| API-02 | ¿Qué tablas existentes deben utilizarse o podemos crear tablas nuevas? | Adaptación del esquema SQL. |
| API-03 | ¿Dónde se hospedará la API Node.js? | URL final y configuración de red. |
| API-04 | ¿La API tendrá certificado HTTPS y dominio institucional? | Requisito para producción segura. |
| API-05 | ¿Qué política de respaldo, retención y auditoría exige el Instituto? | Diseño de base de datos y registros. |
| API-06 | ¿Qué debe hacer la app ante conflictos entre el historial local y el servidor? | Estrategia de sincronización. |

## 5. Seguridad mínima para producción

- No incluir usuarios, contraseñas, tokens, claves API o credenciales MySQL en el APK.
- Usar HTTPS para toda comunicación fuera del entorno de desarrollo.
- Autenticar usuarios en la API y derivar el `userId` del token recibido.
- Guardar contraseñas solo como hashes adaptativos en el servidor.
- Restringir MySQL para que acepte conexiones solamente desde el backend.
- Registrar auditoría de movimientos, correcciones y acciones administrativas.
- Validar las reglas de duplicidad también en el servidor, porque Room solo ve
  los datos del dispositivo actual.

## 6. Próximo orden recomendado

1. Definir estados y transiciones del seguimiento.
2. Definir fuente de usuarios y roles institucionales.
3. Recibir acceso o especificación de MySQL.
4. Configurar autenticación real en el backend.
5. Sustituir el usuario visible por `userId` autenticado.
6. Aplicar reglas de seguimiento y duplicidad en MySQL.
7. Habilitar sincronización HTTPS en la aplicación.
8. Probar flujos simultáneos con varios dispositivos.
