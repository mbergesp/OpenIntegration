# Código fuente (parcial)

No se conserva el proyecto original de astmmode. `AstmProtocolEngine.java` se ha reconstruido decompilando el jar 1.0.2 (CFR 0.152) y modificado para la 1.0.3 (terminador de trama tolerante y mensajes de error con los bytes recibidos).

Compilar y sustituir en el jar shared:

```sh
javac --release 17 -cp astmmode-shared.jar -d out src/com/mirth/connect/plugins/astmmode/AstmProtocolEngine.java
```

`../test/AstmTerminatorTest.java` simula un analizador por TCP (CR LF, solo LF, solo CR, LF CR, checksum que no coincide con la configuración).
