// web/plugin.tsx
import { platform } from "@oie/web-shell";
import { ConnectorForm, defaultDestinationProperties, requireFields, asBool } from "@oie/web-ui";
var React = platform.React;
var PROPERTIES_CLASS = "com.mirth.connect.connectors.modulabgipe.ModulabGipeDispatcherProperties";
var TRANSPORT_NAME = "Modulab GIPE Sender";
var isOwnConnection = (p) => p.connectionMode === "CONNECTOR";
var modulabGipeSender = {
  defaults(version) {
    return {
      "@class": PROPERTIES_CLASS,
      "@version": version,
      pluginProperties: null,
      destinationConnectorProperties: defaultDestinationProperties(version),
      connectionMode: "CHANNEL_MAP",
      interfaceMapKey: "aModulabApplicationActionInterface",
      hostMapKey: "aHost",
      host: "127.0.0.1",
      port: "8888",
      username: "",
      password: "",
      applicationCode: "",
      centerCode: "",
      messageTemplate: "${mensaje}",
      cInformacion: "GIPEREQCOM",
      cInformacionNte: "GIPEOTHOBS",
      prefijoNumHost: "SGP",
      rejectContainerReason: "",
      idGrupoUsuarios: "138",
      reglasRegistro: true,
      recibirMuestras: false,
      dateCollection: false,
      newDoctor: true,
      forcedCodes: "",
      responseVariable: "ACK_ORL_O22",
      errorOnEmptyResponse: false
    };
  },
  component({ properties, onChange }) {
    for (const k of ["reglasRegistro", "recibirMuestras", "dateCollection", "newDoctor", "errorOnEmptyResponse"]) {
      if (typeof properties[k] === "string") properties[k] = asBool(properties[k]);
    }
    const disabledWhenOwn = (p) => isOwnConnection(p);
    const disabledWhenChannelMap = (p) => !isOwnConnection(p);
    return /* @__PURE__ */ React.createElement(ConnectorForm, { properties, onChange, fields: [
      { section: "Conexi\xF3n Modulab" },
      {
        key: "connectionMode",
        label: "Modo",
        type: "radio",
        refresh: true,
        options: [
          { value: "CHANNEL_MAP", label: "Conexi\xF3n del deploy script (globalChannelMap)" },
          { value: "CONNECTOR", label: "Conexi\xF3n propia del conector" }
        ],
        tooltip: 'Con "Conexi\xF3n propia" el conector abre la conexi\xF3n al iniciar el canal y la cierra al pararlo; el deploy script ya no hace falta.'
      },
      {
        key: "interfaceMapKey",
        label: "Clave interfaz",
        disabled: disabledWhenOwn,
        width: "250px",
        tooltip: "Clave de globalChannelMap con el ModulabApplicationActionInterface."
      },
      {
        key: "hostMapKey",
        label: "Clave host",
        disabled: disabledWhenOwn,
        width: "250px",
        tooltip: "Clave de globalChannelMap con el host de Modulab."
      },
      { key: "host", label: "Host", disabled: disabledWhenChannelMap, width: "200px", tooltip: "Admite ${variables}." },
      { key: "port", label: "Puerto", disabled: disabledWhenChannelMap, width: "80px", tooltip: "Admite ${variables}." },
      { key: "username", label: "Usuario", disabled: disabledWhenChannelMap, width: "150px" },
      {
        key: "password",
        label: "Contrase\xF1a",
        type: "password",
        disabled: disabledWhenChannelMap,
        width: "150px",
        tooltip: "Recomendado: ${clave} de la Configuration Map en lugar del valor en claro."
      },
      {
        key: "applicationCode",
        label: "Aplicaci\xF3n",
        disabled: disabledWhenChannelMap,
        width: "150px",
        tooltip: "5o par\xE1metro de ModulabConnection (en el canal actual: GIPEP)."
      },
      {
        key: "centerCode",
        label: "Centro",
        disabled: disabledWhenChannelMap,
        width: "150px",
        tooltip: "6o par\xE1metro de ModulabConnection (en el canal actual: 332)."
      },
      { section: "Petici\xF3n GIPE" },
      {
        key: "messageTemplate",
        label: "Mensaje",
        width: "250px",
        tooltip: "Mensaje que se pasa a newRequest. Por defecto ${mensaje}."
      },
      {
        key: "cInformacion",
        label: "Cinformacion",
        width: "150px",
        tooltip: "C\xF3digo valor informaci\xF3n adicional para diagnostico."
      },
      {
        key: "cInformacionNte",
        label: "CinformacionNTE",
        width: "150px",
        tooltip: "C\xF3digo valor informaci\xF3n adicional para comentario GIPE."
      },
      {
        key: "prefijoNumHost",
        label: "Prefijo NUMHOST",
        width: "80px",
        tooltip: "Prefijo para el OrderPlacerNumber."
      },
      {
        key: "rejectContainerReason",
        label: "rejectContainerReason",
        width: "150px",
        tooltip: "id_incidencia de contenedor."
      },
      { key: "idGrupoUsuarios", label: "idgrupousuarios", width: "80px" },
      { key: "reglasRegistro", label: "Reglas de registro", type: "checkbox", checkLabel: "Aplicar reglas de registro" },
      { key: "recibirMuestras", label: "Recibir muestras", type: "checkbox", checkLabel: "Autorecibir muestras" },
      { key: "dateCollection", label: "Date collection", type: "checkbox", checkLabel: "datecollection" },
      { key: "newDoctor", label: "Nuevo doctor", type: "checkbox", checkLabel: "NewDoctor" },
      {
        key: "forcedCodes",
        label: "forcedCodes",
        type: "textarea",
        rows: 4,
        placeholder: "Un c\xF3digo por l\xEDnea, p. ej. M-00062",
        tooltip: "Un c\xF3digo por l\xEDnea (tambi\xE9n se aceptan comas)."
      },
      { section: "Respuesta" },
      {
        key: "responseVariable",
        label: "Variable respuesta",
        width: "150px",
        tooltip: "Clave del responseMap donde se guarda la respuesta de Modulab."
      },
      {
        key: "errorOnEmptyResponse",
        label: "Respuesta vac\xEDa",
        type: "checkbox",
        checkLabel: "Marcar como ERROR si Modulab no devuelve respuesta"
      }
    ] });
  },
  validate(properties) {
    return requireFields(properties, [
      { key: "messageTemplate", label: "Mensaje" },
      { key: "host", label: "Host", when: isOwnConnection },
      { key: "port", label: "Puerto", when: isOwnConnection },
      { key: "interfaceMapKey", label: "Clave interfaz", when: (p) => !isOwnConnection(p) },
      { key: "hostMapKey", label: "Clave host", when: (p) => !isOwnConnection(p) }
    ]);
  }
};
function register(p) {
  (p || platform).registerConnectorPanel(TRANSPORT_NAME, "DESTINATION", modulabGipeSender);
}
export {
  register
};
