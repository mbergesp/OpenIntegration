# SSL Manager

Gestión centralizada de certificados SSL/TLS (identidades y certificados de confianza) para Open Integration Engine, con selección por conector de certificado, confianza, autenticación de cliente y protocolos/cipher suites TLS en los conectores **HTTP**, **TCP** y **Web Service** (listener y sender).

- **Settings → SSL Manager**: importar/exportar identidades (`.p12`/`.pfx`) y certificados de confianza.
- **Pestaña SSL** en cada conector compatible: *Enable managed SSL for this connector*, certificado de identidad, modo de confianza (`JVM_DEFAULT`, `MANAGED_TRUSTSTORE`, `TRUST_ALL`), certificado de cliente requerido (solo listeners), protocolos y cipher suites.

Incluye cliente Swing y plugin para el administrador web.

Compatible con OIE **4.6.0** y **4.7.0**. Requiere reiniciar el motor tras instalar.

## Cambios

### 1.2.1
- Corregido: en el administrador web, al desmarcar *Enable managed SSL*, guardar y volver a abrir el canal, el check aparecía marcado de nuevo. La API devuelve los booleanos como texto (`"false"`) y el panel los convertía con `!!`, que da `true`. Ahora se usa `asBool()`.
- Corregido: la columna *Has private key* de Identities mostraba siempre "Yes" por el mismo motivo.
- `mirthVersion` = `4.6.0, 4.7.0` para que el motor 4.7.0 acepte la extensión.

### 1.2.0
- Versión inicial publicada.
