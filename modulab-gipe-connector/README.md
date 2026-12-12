# Modulab GIPE Sender — conector de destino para OIE 4.7

Sustituye al **JavaScript Writer** del canal `Webservice_SALUD_GIPE_V2`. Hace la misma llamada:

```js
new HL7SALUDGipe().newRequest(aModulabApplicationActionInterface, aHost, $('mensaje'),
    Cinformacion, CinformacionNTE, prefijoNUMHOST, rejectContainerReason,
    reglasregistro, recibirmuestras, datecollection, idgrupousuarios, forcedCodes, NewDoctor);
responseMap.put("ACK_ORL_O22", hl7Message);
```

pero cada parámetro se configura en la pantalla del destino, tanto en el Administrator clásico (Swing) como en el web admin.

## Qué hay en la pantalla

| Sección | Campo | Parámetro original | Por defecto |
|---|---|---|---|
| Conexión Modulab | Modo | (nuevo) | Conexión del deploy script |
| | Clave interfaz / Clave host | `globalChannelMap.get(...)` | `aModulabApplicationActionInterface` / `aHost` |
| | Host, Puerto, Usuario, Contraseña, Aplicación, Centro | `new ModulabConnection(...)` del deploy script | `127.0.0.1`, `8888`, vacíos |
| Petición GIPE | Mensaje | `$('mensaje')` | `${mensaje}` |
| | Cinformacion | `Cinformacion` | `GIPEREQCOM` |
| | CinformacionNTE | `CinformacionNTE` | `GIPEOTHOBS` |
| | Prefijo NUMHOST | `prefijoNUMHOST` | `SGP` |
| | rejectContainerReason | `rejectContainerReason` | vacío |
| | idgrupousuarios | `idgrupousuarios` | `138` |
| | Check: Aplicar reglas de registro | `reglasregistro` | ✔ |
| | Check: Autorecibir muestras | `recibirmuestras` | ✘ |
| | Check: datecollection | `datecollection` | ✘ |
| | Check: NewDoctor | `NewDoctor` | ✔ |
| | forcedCodes (un código por línea o separados por comas) | `forcedCodes` (HashSet) | vacío |
| Respuesta | Variable respuesta | `responseMap.put("ACK_ORL_O22", …)` | `ACK_ORL_O22` |
| | Check: ERROR si no hay respuesta | (nuevo) | ✘ |

Todos los campos de texto admiten variables Velocity: `${mensaje}`, `${message.encodedData}` o claves de la **Configuration Map** (`${modulab_password}`).

### Modos de conexión

* **Conexión del deploy script (globalChannelMap)**: igual que hoy. El deploy y undeploy script siguen abriendo y cerrando la conexión, y el conector lee los objetos de `globalChannelMap`. No hace falta tocar nada más en el canal.
* **Conexión propia del conector**: el conector crea `new ModulabConnection(host, puerto, usuario, contraseña, aplicación, centro)` al **iniciar** el canal, llama a `connectToModulabHost()` y hace `disconnect()` al **parar** el canal. En ese caso puedes borrar el código de Modulab del deploy y undeploy script.
  * **Contraseña**: no la escribas en claro. Crea una entrada en *Settings → Configuration Map* (p. ej. `modulab_password`) y pon `${modulab_password}` en el campo. Así no aparece en el XML del canal ni en las exportaciones.
  * Los campos "Aplicación" y "Centro" son el 5º y 6º parámetro de `ModulabConnection` (en tu canal, `GIPEP` y `332`). Los he nombrado a ojo: cambia las etiquetas si significan otra cosa.

## Librería de Werfen (`com.werfen.mirth`)

El plugin **no necesita** el jar de Werfen para compilar. Carga `com.werfen.mirth.ModulabConnection` y `com.werfen.mirth.HL7SALUDGipe` **por reflexión** en tiempo de ejecución, desde el classloader de los **recursos del destino** (los mismos que usaba el JavaScript Writer, p. ej. el recurso `modulab`). Por eso:

* El destino debe tener marcados los recursos donde está la librería (en *Set Dependencies / Library Resources*), igual que ahora.
* Se toleran diferencias de tipos como hacía Rhino: `String`→`int` (p. ej. el puerto), `Set`→`HashSet`, etc.
* Si la firma de `newRequest` cambia (otro número de parámetros), el envío falla con un error claro en el log del mensaje.

## Compilar

Requisitos: JDK 17 o superior y una instalación de OIE 4.7 (para los jars del motor, que **no** se empaquetan).

```bat
gradlew.bat dist -PoieHome="C:\Program Files\Open Integration Engine"
```

o con la variable de entorno `OIE_HOME`. Genera `build\dist\modulabgipe-1.0.0.zip`:

```
modulabgipe/
├── destination.xml            descriptor del conector (transport name "Modulab GIPE Sender")
├── modulabgipe-shared.jar     ModulabGipeDispatcherProperties
├── modulabgipe-server.jar     ModulabGipeDispatcher + WerfenBridge
├── modulabgipe-client.jar     ModulabGipeWriter (panel Swing)
└── webadmin/
    ├── plugin.json
    └── web/plugin.js          panel del web admin (ya compilado)
```

`webadmin/web/plugin.js` ya va compilado. Solo hay que regenerarlo si cambias `plugin.tsx`:

```bat
cd webadmin
npm install
npm run build
```

> Si tu Administrator exige jars de cliente firmados (fírmalos igual que hiciste con SSL Manager), incluye `modulabgipe-client.jar` y `modulabgipe-shared.jar` antes de instalar.

## Instalar y probar

1. *Extensions → Install Extension* y selecciona `modulabgipe-1.0.0.zip` (desde el Administrator o desde el web admin).
2. Reinicia el motor.
3. Abre el canal y, en el destino, cambia *Connector Type* de *JavaScript Writer* a **Modulab GIPE Sender**. Comprueba que los recursos (`modulab`, `salud`) siguen marcados.
4. Deja el modo "Conexión del deploy script" para la primera prueba: así el comportamiento es idéntico al actual.

En `examples/Webservice_SALUD_GIPE_V3_conector.xml` está tu canal ya convertido (nombre e id distintos para que puedas importarlo al lado del V2). Ojo: escucha en el **mismo puerto 3000**, así que no despliegues los dos a la vez. En el ejemplo, el deploy script lee host, puerto, usuario y contraseña de la Configuration Map (`modulab_host`, `modulab_port`, `modulab_user`, `modulab_password`) en lugar de llevarlos escritos, y se han quitado las plantillas de mensajes de prueba.

## Estructura del código

| Fichero | Lado | Qué hace |
|---|---|---|
| `ModulabGipeDispatcherProperties.java` | shared | Propiedades (lo que se guarda en el XML del canal) |
| `ModulabGipeDispatcher.java` | server | Abre o reutiliza la conexión, sustituye `${variables}`, llama a `newRequest` y deja la respuesta en el `responseMap` |
| `WerfenBridge.java` | server | Llamadas por reflexión a `com.werfen.mirth` |
| `ModulabGipeWriter.java` | client | Panel Swing del Administrator |
| `webadmin/web/plugin.tsx` | web | Panel del web admin (`registerConnectorPanel`) |

El paquete es `com.mirth.connect.connectors.modulabgipe` a propósito: el serializador XStream del motor admite por defecto las clases de `com.mirth.**` al leer los canales.

## Qué se ha probado y qué no

* Compila contra el código fuente de OIE 4.7.0 (repositorio `OpenIntegrationEngine/engine`).
* La llamada por reflexión se probó con clases falsas `ModulabConnection` y `HL7SALUDGipe` que imitan las firmas del canal (puerto como `int`, `forcedCodes` como `HashSet`).
* El panel Swing se probó renderizándolo y comprobando que guarda y recupera todas las propiedades.
* **Sin probar**: en un motor real, con la librería real de Werfen y contra Modulab. Tampoco se ha probado en el web admin real (solo se compiló el `plugin.js`).
