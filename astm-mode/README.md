# Transmission Mode - ASTM E1381

Modo de transmisión **ASTM E1381** (protocolo de bajo nivel de ASTM E1394) para los conectores **TCP Listener** y **TCP Sender** de Open Integration Engine:

- Establecimiento ENQ/ACK/NAK y terminación con EOT.
- Transferencia de tramas numeradas y con checksum (Add Mod 256, XOR o ninguno), troceado por longitud máxima de trama (ETB/ETX).
- Modo *single record* (ASTM/Elecsys) o *concatenated records*.
- Validación de número de trama, validación estricta, modo bidireccional, timeouts configurables y codificación de caracteres especiales.

En el conector TCP: **Transmission Mode → ASTM E1381 → Settings**.

Incluye cliente Swing y plugin para el administrador web.

Compatible con OIE **4.6.0** y **4.7.0**. Requiere reiniciar el motor tras instalar.

## Cambios

### 1.0.3
- Terminador de trama tolerante: si el terminador configurado es de CR/LF (por defecto `0D 0A`), se acepta cualquier combinación que mande el analizador: CR LF, solo CR, solo LF o LF CR. Antes, un analizador que mandaba solo LF (o LF CR) daba `Malformed frame terminator`, y uno que mandaba solo CR se quedaba esperando hasta el *Frame Timeout*.
- Se ignoran los CR/LF sueltos entre tramas.
- Errores más claros: el mensaje incluye los bytes esperados, los recibidos y la trama completa, y avisa si parece que *Use Checksum* no coincide con lo que manda el analizador (checksum presente con la opción desmarcada, o ausente con la opción marcada).
- Los jars ya no van firmados (se ha recompilado `AstmProtocolEngine`; ver [`src/`](src/)). Las clases del cliente Swing y del servidor no cambian.

### 1.0.2
- `mirthVersion` = `4.6.0, 4.7.0` para que el motor 4.7.0 acepte la extensión.
- Corregido: en el administrador web, las casillas *Validate Frame Number*, *Ignore Server Side Cancel*, *Use Checksum*, *Use Strict Validation*, *Bidirectional* y *Escape Special Characters* se mostraban marcadas al reabrir el canal aunque estuvieran desactivadas. La API devuelve los booleanos como texto (`"false"`) y el panel los convertía con `!!`, que da `true`. Ahora se usa `asBool()`.

### 1.0.1
- Versión inicial publicada.
