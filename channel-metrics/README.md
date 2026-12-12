# Channel Metrics

Gráficas por canal de volumen de mensajes y tiempos de respuesta (P50/P95/P99) con intervalos adaptativos, calculadas al vuelo desde el propio almacén de mensajes de cada canal:

- Rangos de 1 h, 6 h, 24 h, 7 días y 30 días.
- Comparación de varios canales y desglose por destino.
- Resaltado de anomalías, profundidad de colas en vivo y principales motivos de error.
- Exportación a CSV y enlace directo a *Messages*.

Sin recolector en segundo plano y sin depender de otras extensiones de monitorización.

Solo administrador web (no tiene cliente Swing). Expone una API REST en `/api/extensions/channelmetrics`.

Compatible con OIE **4.6.0** y **4.7.0**. Requiere reiniciar el motor tras instalar.

## Cambios

### 1.1.1
- `mirthVersion` = `4.6.0, 4.7.0` para que el motor 4.7.0 acepte la extensión.
- Robustez: los valores numéricos que devuelve la API (contadores, tiempos, `bucketStart`, colas) se convierten a número al recibirlos. Si llegan como texto, la suma de colas concatenaba cadenas y las fechas podían salir como *Invalid Date*.

### 1.1.0
- Versión inicial publicada.
