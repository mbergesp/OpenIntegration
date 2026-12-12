# Publicar extensiones en OIE Community Store

Este repositorio es una **colección**: un único `oie.json` en la raíz lista todas las
extensiones. La [OIE Community Store](https://github.com/gibson9583/oie-community-store)
lo lee directamente de GitHub (rama `main`, porque el repo no tiene releases), descarga
el zip de cada extensión desde `dist/`, comprueba su sha256 y lo instala con el
instalador de extensiones del motor.

## Ver las extensiones en una store

En el web admin de OIE: **Community Store → Settings → Sources → añadir fuente**

| Campo | Valor |
|---|---|
| Kind | `repo` |
| Repo | `mbergesp/OpenIntegration` |

Guarda y pulsa *Refresh/Sync*. Aparecerán **Modulab GIPE Sender**, **SSL Manager**, **Transmission Mode - ASTM E1381**, **ASTM E1394 Data Type** y **Channel Metrics** en *Discover*.

Alternativa: fuente `org` con `mbergesp` y topic `oie-plugin`, que recoge cualquier repo tuyo con ese topic (añádelo en GitHub:
*About → ⚙ → Topics*).

> La fuente es local a cada motor. Para que salgan a todos los usuarios de la store
> sin configurar nada hay que entrar en el
> [community catalog](https://github.com/gibson9583/oie-community-catalog) (PR con un
> manifiesto por extensión) o pedir que añadan el repo a `sources.json` de la store.

## Añadir o actualizar una extensión

1. Compila el zip. Requisitos de la store:
   - una sola carpeta raíz dentro del zip, igual al `path` del descriptor
     (`plugin.xml`, `source.xml` o `destination.xml`);
   - `<pluginVersion>` del descriptor igual a la `version` del item en `oie.json`.
   - `<mirthVersion>` debe incluir la versión exacta del motor (p. ej. `4.6.0, 4.7.0`): OIE no carga la extensión si no coincide.
2. Cópialo a `<carpeta-extensión>/dist/<id>-<versión>.zip` (no borres los anteriores).
3. Ejecuta `scripts/checksums.sh` para generar el `.sha256`.
4. En `oie.json`, añade o edita el item:
   - `id` = `path` del descriptor;
   - `version` = nueva versión;
   - `artifact` = ruta del zip (admite `{version}`);
   - `checksumUrl` = URL *raw* del `.sha256` de esa versión
     (`https://raw.githubusercontent.com/mbergesp/OpenIntegration/main/...`);
   - `storeDocs` = markdown que se muestra en la ficha (el README de la carpeta).
5. Commit y push a `main`. Las stores lo verán en su siguiente sincronización
   (raw.githubusercontent.com puede tardar unos minutos en servir el fichero nuevo).

Plantilla de item para una extensión tipo plugin:

```json
{
    "id": "sslmanager",
    "type": "plugin",
    "name": "SSL Manager",
    "description": "...",
    "version": "1.2.0",
    "minEngineVersion": "4.7.0",
    "maxEngineVersion": null,
    "restartRequired": true,
    "artifact": "ssl-manager/dist/sslmanager-{version}.zip",
    "checksumUrl": "https://raw.githubusercontent.com/mbergesp/OpenIntegration/main/ssl-manager/dist/sslmanager-1.2.0.zip.sha256",
    "storeDocs": "ssl-manager/README.md"
}
```

## Notas

- **No crees GitHub Releases en este repo** mientras uses este modo: si hay releases,
  la store lee `oie.json` en el tag más reciente en vez de en `main`.
- La store solo comprueba integridad (sha256), no revisa código: el usuario ve un
  aviso al instalar.
- Si una extensión depende de librerías de terceros (p. ej. `com.werfen.mirth` en
  Modulab GIPE), indícalo en su README: la store no resuelve dependencias.
