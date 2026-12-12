package com.mirth.connect.connectors.modulabgipe;

import java.util.Map;

import org.apache.commons.lang3.builder.EqualsBuilder;

import com.mirth.connect.donkey.model.channel.ConnectorProperties;
import com.mirth.connect.donkey.model.channel.DestinationConnectorProperties;
import com.mirth.connect.donkey.model.channel.DestinationConnectorPropertiesInterface;
import com.mirth.connect.donkey.util.DonkeyElement;

/**
 * Propiedades del conector de destino "Modulab GIPE Sender".
 *
 * Sustituye a las variables de la seccion "CONFIGURACION" del JavaScript Writer del canal
 * Webservice_SALUD_GIPE_V2 y, opcionalmente, a los datos de conexión del deploy script.
 *
 * Todos los campos de texto admiten variables Velocity (${mensaje}, ${miClaveDeConfigMap}, ...).
 *
 * El paquete com.mirth.connect.* se mantiene a proposito: el serializador XStream del motor
 * permite por defecto las clases de ese paquete al leer canales.
 */
public class ModulabGipeDispatcherProperties extends ConnectorProperties implements DestinationConnectorPropertiesInterface {

    public static final String NAME = "Modulab GIPE Sender";
    public static final String PROTOCOL = "modulabgipe";

    /** Reutiliza la conexión que el deploy script deja en globalChannelMap. */
    public static final String MODE_CHANNEL_MAP = "CHANNEL_MAP";
    /** El propio conector abre y cierra la conexión con Modulab. */
    public static final String MODE_CONNECTOR = "CONNECTOR";

    private DestinationConnectorProperties destinationConnectorProperties;

    // Conexión
    private String connectionMode;
    private String interfaceMapKey;
    private String hostMapKey;
    private String host;
    private String port;
    private String username;
    private String password;
    private String applicationCode;
    private String centerCode;

    // Petición (antes: seccion CONFIGURACION del script)
    private String messageTemplate;
    private String cInformacion;
    private String cInformacionNte;
    private String prefijoNumHost;
    private String rejectContainerReason;
    private String idGrupoUsuarios;
    private boolean reglasRegistro;
    private boolean recibirMuestras;
    private boolean dateCollection;
    private boolean newDoctor;
    private String forcedCodes;

    // Respuesta
    private String responseVariable;
    private boolean errorOnEmptyResponse;

    public ModulabGipeDispatcherProperties() {
        destinationConnectorProperties = new DestinationConnectorProperties(false);

        connectionMode = MODE_CHANNEL_MAP;
        interfaceMapKey = "aModulabApplicationActionInterface";
        hostMapKey = "aHost";
        host = "127.0.0.1";
        port = "8888";
        username = "";
        password = "";
        applicationCode = "";
        centerCode = "";

        messageTemplate = "${mensaje}";
        cInformacion = "GIPEREQCOM";
        cInformacionNte = "GIPEOTHOBS";
        prefijoNumHost = "SGP";
        rejectContainerReason = "";
        idGrupoUsuarios = "138";
        reglasRegistro = true;
        recibirMuestras = false;
        dateCollection = false;
        newDoctor = true;
        forcedCodes = "";

        responseVariable = "ACK_ORL_O22";
        errorOnEmptyResponse = false;
    }

    public ModulabGipeDispatcherProperties(ModulabGipeDispatcherProperties props) {
        super(props);
        destinationConnectorProperties = new DestinationConnectorProperties(props.getDestinationConnectorProperties());

        connectionMode = props.getConnectionMode();
        interfaceMapKey = props.getInterfaceMapKey();
        hostMapKey = props.getHostMapKey();
        host = props.getHost();
        port = props.getPort();
        username = props.getUsername();
        password = props.getPassword();
        applicationCode = props.getApplicationCode();
        centerCode = props.getCenterCode();

        messageTemplate = props.getMessageTemplate();
        cInformacion = props.getCInformacion();
        cInformacionNte = props.getCInformacionNte();
        prefijoNumHost = props.getPrefijoNumHost();
        rejectContainerReason = props.getRejectContainerReason();
        idGrupoUsuarios = props.getIdGrupoUsuarios();
        reglasRegistro = props.isReglasRegistro();
        recibirMuestras = props.isRecibirMuestras();
        dateCollection = props.isDateCollection();
        newDoctor = props.isNewDoctor();
        forcedCodes = props.getForcedCodes();

        responseVariable = props.getResponseVariable();
        errorOnEmptyResponse = props.isErrorOnEmptyResponse();
    }

    public boolean isConnectorManagedConnection() {
        return MODE_CONNECTOR.equals(connectionMode);
    }

    @Override
    public String getProtocol() {
        return PROTOCOL;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String toFormattedString() {
        StringBuilder builder = new StringBuilder();
        String newLine = "\n";
        if (isConnectorManagedConnection()) {
            builder.append("MODULAB: ").append(host).append(":").append(port).append(newLine);
            builder.append("USER: ").append(username).append(newLine);
        } else {
            builder.append("CONEXION: globalChannelMap (").append(interfaceMapKey).append(", ").append(hostMapKey).append(")").append(newLine);
        }
        builder.append("NUMHOST PREFIX: ").append(prefijoNumHost).append(newLine);
        builder.append("RESPONSE VARIABLE: ").append(responseVariable).append(newLine);
        return builder.toString();
    }

    @Override
    public DestinationConnectorProperties getDestinationConnectorProperties() {
        return destinationConnectorProperties;
    }

    @Override
    public ConnectorProperties clone() {
        return new ModulabGipeDispatcherProperties(this);
    }

    @Override
    public boolean canValidateResponse() {
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    // @formatter:off
    @Override public void migrate3_0_1(DonkeyElement element) {}
    @Override public void migrate3_0_2(DonkeyElement element) {}
    // @formatter:on

    @Override
    public Map<String, Object> getPurgedProperties() {
        // Nunca se incluye la contraseña ni los datos de conexión.
        Map<String, Object> purgedProperties = super.getPurgedProperties();
        purgedProperties.put("destinationConnectorProperties", destinationConnectorProperties.getPurgedProperties());
        purgedProperties.put("connectionMode", connectionMode);
        purgedProperties.put("reglasRegistro", reglasRegistro);
        purgedProperties.put("recibirMuestras", recibirMuestras);
        purgedProperties.put("dateCollection", dateCollection);
        purgedProperties.put("newDoctor", newDoctor);
        return purgedProperties;
    }

    // ---- getters / setters ----

    public String getConnectionMode() { return connectionMode; }
    public void setConnectionMode(String connectionMode) { this.connectionMode = connectionMode; }

    public String getInterfaceMapKey() { return interfaceMapKey; }
    public void setInterfaceMapKey(String interfaceMapKey) { this.interfaceMapKey = interfaceMapKey; }

    public String getHostMapKey() { return hostMapKey; }
    public void setHostMapKey(String hostMapKey) { this.hostMapKey = hostMapKey; }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public String getPort() { return port; }
    public void setPort(String port) { this.port = port; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getApplicationCode() { return applicationCode; }
    public void setApplicationCode(String applicationCode) { this.applicationCode = applicationCode; }

    public String getCenterCode() { return centerCode; }
    public void setCenterCode(String centerCode) { this.centerCode = centerCode; }

    public String getMessageTemplate() { return messageTemplate; }
    public void setMessageTemplate(String messageTemplate) { this.messageTemplate = messageTemplate; }

    public String getCInformacion() { return cInformacion; }
    public void setCInformacion(String cInformacion) { this.cInformacion = cInformacion; }

    public String getCInformacionNte() { return cInformacionNte; }
    public void setCInformacionNte(String cInformacionNte) { this.cInformacionNte = cInformacionNte; }

    public String getPrefijoNumHost() { return prefijoNumHost; }
    public void setPrefijoNumHost(String prefijoNumHost) { this.prefijoNumHost = prefijoNumHost; }

    public String getRejectContainerReason() { return rejectContainerReason; }
    public void setRejectContainerReason(String rejectContainerReason) { this.rejectContainerReason = rejectContainerReason; }

    public String getIdGrupoUsuarios() { return idGrupoUsuarios; }
    public void setIdGrupoUsuarios(String idGrupoUsuarios) { this.idGrupoUsuarios = idGrupoUsuarios; }

    public boolean isReglasRegistro() { return reglasRegistro; }
    public void setReglasRegistro(boolean reglasRegistro) { this.reglasRegistro = reglasRegistro; }

    public boolean isRecibirMuestras() { return recibirMuestras; }
    public void setRecibirMuestras(boolean recibirMuestras) { this.recibirMuestras = recibirMuestras; }

    public boolean isDateCollection() { return dateCollection; }
    public void setDateCollection(boolean dateCollection) { this.dateCollection = dateCollection; }

    public boolean isNewDoctor() { return newDoctor; }
    public void setNewDoctor(boolean newDoctor) { this.newDoctor = newDoctor; }

    public String getForcedCodes() { return forcedCodes; }
    public void setForcedCodes(String forcedCodes) { this.forcedCodes = forcedCodes; }

    public String getResponseVariable() { return responseVariable; }
    public void setResponseVariable(String responseVariable) { this.responseVariable = responseVariable; }

    public boolean isErrorOnEmptyResponse() { return errorOnEmptyResponse; }
    public void setErrorOnEmptyResponse(boolean errorOnEmptyResponse) { this.errorOnEmptyResponse = errorOnEmptyResponse; }
}
