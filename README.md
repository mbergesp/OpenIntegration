# OpenIntegration

Extensiones para Open Integration Engine 4.7.

| Carpeta | Descripción |
|---|---|
| [`modulab-gipe-connector`](modulab-gipe-connector/) | Conector de destino **Modulab GIPE Sender**: sustituye al JavaScript Writer del canal Webservice_SALUD_GIPE con parámetros configurables (Swing + web admin). |
| [`ssl-manager`](ssl-manager/) | **SSL Manager**: gestión centralizada de certificados SSL/TLS y configuración SSL por conector (HTTP, TCP, Web Service). Swing + web admin. |
| [`astm-mode`](astm-mode/) | **Transmission Mode - ASTM E1381**: modo de transmisión ASTM (ENQ/ACK/NAK, tramas con checksum, EOT) para TCP Listener/Sender. Swing + web admin. |
| [`astm-datatype`](astm-datatype/) | **ASTM E1394 Data Type**: tipo de dato ASTM que convierte cada registro en un segmento XML, como HL7 v2.x. Swing + web admin. |
| [`channel-metrics`](channel-metrics/) | **Channel Metrics**: gráficas de volumen y tiempos de respuesta por canal, colas, errores y CSV. Solo web admin. |

## OIE Community Store

Este repo se puede añadir como fuente en la [OIE Community Store](https://github.com/gibson9583/oie-community-store) (`repo` → `mbergesp/OpenIntegration`). Las extensiones publicadas están en [`oie.json`](oie.json). Cómo añadir o actualizar una: [PUBLICAR.md](PUBLICAR.md).
