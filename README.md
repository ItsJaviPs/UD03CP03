# UD03CP03 - Servidor UDP de métricas de sistema y tiempo

Programación de comunicaciones en red. Servidor y cliente UDP en Java.

## Archivos

- `ServidorMetricasUDP.java`: escucha datagramas en el puerto **7070** y responde a cada comando.
- `ClienteMetricasUDP.java`: lee comandos por teclado, los envía al servidor y muestra la respuesta.

## Cómo ejecutarlo

1. Ejecutar primero `ServidorMetricasUDP`.
2. Ejecutar después `ClienteMetricasUDP` y escribir comandos (`SALIR` para terminar).

## Protocolo

El comando viaja como texto (UTF-8) en el payload del datagrama. El servidor no distingue mayúsculas de minúsculas (`Time` equivale a `TIME`).

| Comando | Respuesta |
|---------|-----------|
| `TIME`  | Fecha y hora actual en formato ISO-8601 con zona horaria. Ejemplo: `2026-11-17T09:43:30.651773+01:00` |
| `RAM`   | Memoria libre, instalada y máxima de la JVM, con `Runtime.getRuntime()`. |
| `PING`  | `PONG` |
| Otro    | `ERROR: COMANDO_DESCONOCIDO` |

### Formato exacto de la respuesta a `RAM`

```
RAM libre=<n> MB (<bytes> bytes); instalada=<n> MB (<bytes> bytes); maxima=<n> MB (<bytes> bytes)
```

- Los tres campos se separan con **punto y coma y un espacio** (`; `).
- Cada campo es `nombre=<MB> MB (<bytes> bytes)`.
- `libre` = `freeMemory()`, `instalada` = `totalMemory()`, `maxima` = `maxMemory()`.
- Los MB son la división entera de los bytes entre 1024 x 1024.

Ejemplo: `RAM libre=26 MB (27580200 bytes); instalada=30 MB (31457280 bytes); maxima=4096 MB (4294967296 bytes)`

### Comando no reconocido

Si el comando no es `TIME`, `RAM` ni `PING`, el servidor responde con el texto `ERROR: COMANDO_DESCONOCIDO`. El servidor sigue funcionando con normalidad.

## Timeout del cliente

El cliente usa `DatagramSocket.setSoTimeout(3000)`. Si no recibe respuesta en 3 segundos, muestra:

```
Error: Paquete UDP perdido o servidor inalcanzable
```

## Cierre de sockets

Ambos programas crean el `DatagramSocket` dentro de un `try-with-resources`, así que se cierra automáticamente.
