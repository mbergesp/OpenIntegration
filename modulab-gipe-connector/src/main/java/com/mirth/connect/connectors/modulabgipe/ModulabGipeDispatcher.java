package com.mirth.connect.connectors.modulabgipe;

import java.util.HashSet;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mirth.connect.donkey.model.channel.ConnectorProperties;
import com.mirth.connect.donkey.model.event.ConnectionStatusEventType;
import com.mirth.connect.donkey.model.event.ErrorEventType;
import com.mirth.connect.donkey.model.message.ConnectorMessage;
import com.mirth.connect.donkey.model.message.Response;
import com.mirth.connect.donkey.model.message.Status;
import com.mirth.connect.donkey.server.ConnectorTaskException;
import com.mirth.connect.donkey.server.channel.DestinationConnector;
import com.mirth.connect.donkey.server.event.ConnectionStatusEvent;
import com.mirth.connect.donkey.server.event.ErrorEvent;
import com.mirth.connect.server.controllers.ContextFactoryController;
import com.mirth.connect.server.controllers.ControllerFactory;
import com.mirth.connect.server.controllers.EventController;
import com.mirth.connect.server.util.GlobalChannelVariableStoreFactory;
import com.mirth.connect.server.util.TemplateValueReplacer;
import com.mirth.connect.server.util.javascript.MirthContextFactory;
import com.mirth.connect.util.ErrorMessageBuilder;

/**
 * Equivalente en Java del JavaScript Writer del canal Webservice_SALUD_GIPE_V2:
 *
 * <pre>
 * hl7Message = new HL7SALUDGipe().newRequest(aModulabApplicationActionInterface, aHost, $('mensaje'),
 *         Cinformacion, CinformacionNTE, prefijoNUMHOST, rejectContainerReason, reglasregistro,
 *         recibirmuestras, datecollection, idgrupousuarios, forcedCodes, NewDoctor);
 * responseMap.put("ACK_ORL_O22", hl7Message);
 * </pre>
 *
 * con todos los parámetros leidos de la pantalla del conector.
 */
public class ModulabGipeDispatcher extends DestinationConnector {

    private final Logger logger = LogManager.getLogger(getClass());
    private final TemplateValueReplacer replacer = new TemplateValueReplacer();
    private final EventController eventController = ControllerFactory.getFactory().createEventController();
    private final ContextFactoryController contextFactoryController = ControllerFactory.getFactory().createContextFactoryController();

    private ModulabGipeDispatcherProperties connectorProperties;
    private ClassLoader werfenClassLoader;

    // Solo se usan en modo CONNECTOR (conexión propia del conector)
    private Object modulabConnection;
    private Object ownApplicationActionInterface;
    private Object ownHost;

    @Override
    public void onDeploy() throws ConnectorTaskException {
        connectorProperties = (ModulabGipeDispatcherProperties) getConnectorProperties();
        try {
            // Mismo classloader que usaria el JavaScript Writer con los recursos del destino
            MirthContextFactory contextFactory = contextFactoryController.getContextFactory(getResourceIds());
            werfenClassLoader = contextFactory.getApplicationClassLoader();
        } catch (Exception e) {
            throw new ConnectorTaskException("No se pudo obtener el classloader de los recursos del conector", e);
        }
    }

    @Override
    public void onUndeploy() throws ConnectorTaskException {
        werfenClassLoader = null;
    }

    @Override
    public void onStart() throws ConnectorTaskException {
        if (connectorProperties.isConnectorManagedConnection()) {
            connect();
        }
        eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.IDLE));
    }

    @Override
    public void onStop() throws ConnectorTaskException {
        disconnect();
        eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.DISCONNECTED));
    }

    @Override
    public void onHalt() throws ConnectorTaskException {
        disconnect();
        eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.DISCONNECTED));
    }

    private synchronized void connect() throws ConnectorTaskException {
        ModulabGipeDispatcherProperties p = connectorProperties;
        String channelName = getChannel() != null ? getChannel().getName() : null;
        String host = replacer.replaceValues(p.getHost(), getChannelId(), channelName);
        String port = replacer.replaceValues(p.getPort(), getChannelId(), channelName);
        String username = replacer.replaceValues(p.getUsername(), getChannelId(), channelName);
        String password = replacer.replaceValues(p.getPassword(), getChannelId(), channelName);
        String applicationCode = replacer.replaceValues(p.getApplicationCode(), getChannelId(), channelName);
        String centerCode = replacer.replaceValues(p.getCenterCode(), getChannelId(), channelName);

        eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.CONNECTING, "Modulab " + host + ":" + port));
        try {
            // new ModulabConnection(host, port, user, password, aplicacion, centro)
            modulabConnection = WerfenBridge.newInstance(werfenClassLoader, WerfenBridge.MODULAB_CONNECTION_CLASS, host, port, username, password, applicationCode, centerCode);
            WerfenBridge.invoke(modulabConnection, "connectToModulabHost");
            ownApplicationActionInterface = WerfenBridge.invoke(modulabConnection, "getModulabApplicationActionInterface");
            ownHost = WerfenBridge.invoke(modulabConnection, "getHost");
            logger.info("Conectado a Modulab " + host + ":" + port + " (" + getDestinationName() + ")");
        } catch (Exception e) {
            modulabConnection = null;
            throw new ConnectorTaskException("No se pudo conectar con Modulab en " + host + ":" + port, e);
        }
    }

    private synchronized void disconnect() {
        if (modulabConnection != null) {
            try {
                WerfenBridge.invoke(modulabConnection, "disconnect");
            } catch (Exception e) {
                logger.warn("Error al desconectar de Modulab (" + getDestinationName() + ")", e);
            } finally {
                modulabConnection = null;
                ownApplicationActionInterface = null;
                ownHost = null;
            }
        }
    }

    @Override
    public void replaceConnectorProperties(ConnectorProperties properties, ConnectorMessage message) {
        ModulabGipeDispatcherProperties p = (ModulabGipeDispatcherProperties) properties;
        p.setMessageTemplate(replacer.replaceValues(p.getMessageTemplate(), message));
        p.setCInformacion(replacer.replaceValues(p.getCInformacion(), message));
        p.setCInformacionNte(replacer.replaceValues(p.getCInformacionNte(), message));
        p.setPrefijoNumHost(replacer.replaceValues(p.getPrefijoNumHost(), message));
        p.setRejectContainerReason(replacer.replaceValues(p.getRejectContainerReason(), message));
        p.setIdGrupoUsuarios(replacer.replaceValues(p.getIdGrupoUsuarios(), message));
        p.setForcedCodes(replacer.replaceValues(p.getForcedCodes(), message));
        p.setResponseVariable(replacer.replaceValues(p.getResponseVariable(), message));
    }

    @Override
    public Response send(ConnectorProperties properties, ConnectorMessage message) throws InterruptedException {
        ModulabGipeDispatcherProperties p = (ModulabGipeDispatcherProperties) properties;

        eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.SENDING, "Modulab GIPE"));

        String responseData = null;
        String responseError = null;
        String responseStatusMessage = null;
        Status responseStatus = Status.QUEUED;

        long start = System.currentTimeMillis();
        try {
            Object applicationActionInterface;
            Object host;
            if (p.isConnectorManagedConnection()) {
                if (modulabConnection == null) {
                    connect();
                }
                applicationActionInterface = ownApplicationActionInterface;
                host = ownHost;
            } else {
                applicationActionInterface = GlobalChannelVariableStoreFactory.getInstance().get(getChannelId()).get(p.getInterfaceMapKey());
                host = GlobalChannelVariableStoreFactory.getInstance().get(getChannelId()).get(p.getHostMapKey());
                if (applicationActionInterface == null || host == null) {
                    throw new IllegalStateException("No se encontró la conexión de Modulab en globalChannelMap (claves '" + p.getInterfaceMapKey() + "' y '" + p.getHostMapKey() + "'). Revisa el deploy script o cambia el modo de conexión.");
                }
            }

            Object hl7Builder = WerfenBridge.newInstance(werfenClassLoader, WerfenBridge.HL7_SALUD_GIPE_CLASS);
            Object result = WerfenBridge.invoke(hl7Builder, "newRequest",
                    applicationActionInterface,
                    host,
                    p.getMessageTemplate(),
                    p.getCInformacion(),
                    p.getCInformacionNte(),
                    p.getPrefijoNumHost(),
                    p.getRejectContainerReason(),
                    p.isReglasRegistro(),
                    p.isRecibirMuestras(),
                    p.isDateCollection(),
                    p.getIdGrupoUsuarios(),
                    parseForcedCodes(p.getForcedCodes()),
                    p.isNewDoctor());

            responseData = result != null ? result.toString() : null;

            if (StringUtils.isNotBlank(p.getResponseVariable())) {
                message.getResponseMap().put(p.getResponseVariable(), responseData);
            }

            if (p.isErrorOnEmptyResponse() && StringUtils.isBlank(responseData)) {
                responseStatus = Status.ERROR;
                responseStatusMessage = "Modulab no devolvió respuesta";
                responseError = ErrorMessageBuilder.buildErrorMessage(p.getName(), responseStatusMessage, null);
            } else {
                responseStatus = Status.SENT;
                responseStatusMessage = "Petición procesada por Modulab en " + (System.currentTimeMillis() - start) + " ms";
            }
            logger.debug("Get Request ---> " + (System.currentTimeMillis() - start) + "ms");
        } catch (Throwable e) {
            String error = "Error enviando la petición a Modulab GIPE";
            eventController.dispatchEvent(new ErrorEvent(getChannelId(), getMetaDataId(), message.getMessageId(), ErrorEventType.DESTINATION_CONNECTOR, getDestinationName(), p.getName(), error, e));
            responseStatusMessage = ErrorMessageBuilder.buildErrorResponse(error, e);
            responseError = ErrorMessageBuilder.buildErrorMessage(p.getName(), error, e);
            responseStatus = Status.ERROR;
        } finally {
            eventController.dispatchEvent(new ConnectionStatusEvent(getChannelId(), getMetaDataId(), getDestinationName(), ConnectionStatusEventType.IDLE));
        }

        return new Response(responseStatus, responseData, responseStatusMessage, responseError, false);
    }

    /** Un código por línea, o separados por comas o punto y coma. */
    static Set<String> parseForcedCodes(String text) {
        Set<String> codes = new HashSet<String>();
        if (StringUtils.isNotBlank(text)) {
            for (String code : text.split("[\\r\\n,;]+")) {
                String trimmed = code.trim();
                if (!trimmed.isEmpty()) {
                    codes.add(trimmed);
                }
            }
        }
        return codes;
    }
}
