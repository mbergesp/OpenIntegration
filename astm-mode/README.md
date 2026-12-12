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

### 1.0.2
- `mirthVersion` = `4.6.0, 4.7.0` para que el motor 4.7.0 acepte la extensión.
- Corregido: en el administrador web, las casillas *Validate Frame Number*, *Ignore Server Side Cancel*, *Use Checksum*, *Use Strict Validation*, *Bidirectional* y *Escape Special Characters* se mostraban marcadas al reabrir el canal aunque estuvieran desactivadas. La API devuelve los booleanos como texto (`"false"`) y el panel los convertía con `!!`, que da `true`. Ahora se usa `asBool()`.

### 1.0.1
- Versión inicial publicada.
