# ASTM E1394 Data Type

Tipo de dato **ASTM E1394** para Open Integration Engine. Cada registro ASTM se convierte en su propio segmento XML con nombre (`H`, `P`, `O`, `C`, `R`, `M`, `L`...), con los campos como hijos `Segmento.N` y estructura anidada de repeticiones y componentes, siguiendo la misma convención que el tipo de dato HL7 v2.x de Mirth.

- Detecta automáticamente si el mensaje usa CR, CRLF o LF como delimitador de registro.
- Propiedades de serialización: *Strip ASTM E1381 Characters*, *Parse Field Repetitions*, *Convert Line Breaks* y delimitadores de campo, repetición, componente y segmento.
- Propiedades de deserialización: delimitadores.

Se combina bien con [Transmission Mode - ASTM E1381](../astm-mode/) para recibir y enviar ASTM por TCP.

Incluye cliente Swing y plugin para el administrador web.

Compatible con OIE **4.6.0** y **4.7.0**. Requiere reiniciar el motor tras instalar.

## Cambios

### 1.0.1
- `mirthVersion` = `4.6.0, 4.7.0` para que el motor 4.7.0 acepte la extensión.

### 1.0.0
- Versión inicial publicada.
