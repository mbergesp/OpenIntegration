/*
 * Modulab GIPE Sender — panel del conector para el web administrator de OIE.
 *
 * Equivale a ModulabGipeWriter (Swing). defaults() refleja el constructor de
 * com.mirth.connect.connectors.modulabgipe.ModulabGipeDispatcherProperties:
 * mismos nombres de campo y mismos valores por defecto.
 */
import { platform } from '@oie/web-shell';
import { ConnectorForm, defaultDestinationProperties, requireFields, asBool } from '@oie/web-ui';

const React = platform.React;

const PROPERTIES_CLASS = 'com.mirth.connect.connectors.modulabgipe.ModulabGipeDispatcherProperties';
const TRANSPORT_NAME = 'Modulab GIPE Sender';

const isOwnConnection = (p: any) => p.connectionMode === 'CONNECTOR';

const modulabGipeSender = {
    defaults(version: any) {
        return {
            '@class': PROPERTIES_CLASS,
            '@version': version,
            pluginProperties: null,
            destinationConnectorProperties: defaultDestinationProperties(version),

            connectionMode: 'CHANNEL_MAP',
            interfaceMapKey: 'aModulabApplicationActionInterface',
            hostMapKey: 'aHost',
            host: '127.0.0.1',
            port: '8888',
            username: '',
            password: '',
            applicationCode: '',
            centerCode: '',

            messageTemplate: '${mensaje}',
            cInformacion: 'GIPEREQCOM',
            cInformacionNte: 'GIPEOTHOBS',
            prefijoNumHost: 'SGP',
            rejectContainerReason: '',
            idGrupoUsuarios: '138',
            reglasRegistro: true,
            recibirMuestras: false,
            dateCollection: false,
            newDoctor: true,
            forcedCodes: '',

            responseVariable: 'ACK_ORL_O22',
            errorOnEmptyResponse: false
        };
    },

    component({ properties, onChange }: any) {
        // Normaliza booleanos que pueden llegar como "true"/"false" al cargar el canal
        for (const k of ['reglasRegistro', 'recibirMuestras', 'dateCollection', 'newDoctor', 'errorOnEmptyResponse']) {
            if (typeof properties[k] === 'string') properties[k] = asBool(properties[k]);
        }
        const disabledWhenOwn = (p: any) => isOwnConnection(p);
        const disabledWhenChannelMap = (p: any) => !isOwnConnection(p);

        return (
            <ConnectorForm properties={properties} onChange={onChange} fields={[
                { section: 'Conexión Modulab' },
                {
                    key: 'connectionMode', label: 'Modo', type: 'radio', refresh: true,
                    options: [
                        { value: 'CHANNEL_MAP', label: 'Conexión del deploy script (globalChannelMap)' },
                        { value: 'CONNECTOR', label: 'Conexión propia del conector' }
                    ],
                    tooltip: 'Con "Conexión propia" el conector abre la conexión al iniciar el canal y la cierra al pararlo; el deploy script ya no hace falta.'
                },
                { key: 'interfaceMapKey', label: 'Clave interfaz', disabled: disabledWhenOwn, width: '250px',
                  tooltip: 'Clave de globalChannelMap con el ModulabApplicationActionInterface.' },
                { key: 'hostMapKey', label: 'Clave host', disabled: disabledWhenOwn, width: '250px',
                  tooltip: 'Clave de globalChannelMap con el host de Modulab.' },
                { key: 'host', label: 'Host', disabled: disabledWhenChannelMap, width: '200px', tooltip: 'Admite ${variables}.' },
                { key: 'port', label: 'Puerto', disabled: disabledWhenChannelMap, width: '80px', tooltip: 'Admite ${variables}.' },
                { key: 'username', label: 'Usuario', disabled: disabledWhenChannelMap, width: '150px' },
                { key: 'password', label: 'Contraseña', type: 'password', disabled: disabledWhenChannelMap, width: '150px',
                  tooltip: 'Recomendado: ${clave} de la Configuration Map en lugar del valor en claro.' },
                { key: 'applicationCode', label: 'Aplicación', disabled: disabledWhenChannelMap, width: '150px',
                  tooltip: '5o parámetro de ModulabConnection (en el canal actual: GIPEP).' },
                { key: 'centerCode', label: 'Centro', disabled: disabledWhenChannelMap, width: '150px',
                  tooltip: '6o parámetro de ModulabConnection (en el canal actual: 332).' },

                { section: 'Petición GIPE' },
                { key: 'messageTemplate', label: 'Mensaje', width: '250px',
                  tooltip: 'Mensaje que se pasa a newRequest. Por defecto ${mensaje}.' },
                { key: 'cInformacion', label: 'Cinformacion', width: '150px',
                  tooltip: 'Código valor información adicional para diagnostico.' },
                { key: 'cInformacionNte', label: 'CinformacionNTE', width: '150px',
                  tooltip: 'Código valor información adicional para comentario GIPE.' },
                { key: 'prefijoNumHost', label: 'Prefijo NUMHOST', width: '80px',
                  tooltip: 'Prefijo para el OrderPlacerNumber.' },
                { key: 'rejectContainerReason', label: 'rejectContainerReason', width: '150px',
                  tooltip: 'id_incidencia de contenedor.' },
                { key: 'idGrupoUsuarios', label: 'idgrupousuarios', width: '80px' },
                { key: 'reglasRegistro', label: 'Reglas de registro', type: 'checkbox', checkLabel: 'Aplicar reglas de registro' },
                { key: 'recibirMuestras', label: 'Recibir muestras', type: 'checkbox', checkLabel: 'Autorecibir muestras' },
                { key: 'dateCollection', label: 'Date collection', type: 'checkbox', checkLabel: 'datecollection' },
                { key: 'newDoctor', label: 'Nuevo doctor', type: 'checkbox', checkLabel: 'NewDoctor' },
                { key: 'forcedCodes', label: 'forcedCodes', type: 'textarea', rows: 4,
                  placeholder: 'Un código por línea, p. ej. M-00062',
                  tooltip: 'Un código por línea (también se aceptan comas).' },

                { section: 'Respuesta' },
                { key: 'responseVariable', label: 'Variable respuesta', width: '150px',
                  tooltip: 'Clave del responseMap donde se guarda la respuesta de Modulab.' },
                { key: 'errorOnEmptyResponse', label: 'Respuesta vacía', type: 'checkbox',
                  checkLabel: 'Marcar como ERROR si Modulab no devuelve respuesta' }
            ]} />
        );
    },

    validate(properties: any) {
        return requireFields(properties, [
            { key: 'messageTemplate', label: 'Mensaje' },
            { key: 'host', label: 'Host', when: isOwnConnection },
            { key: 'port', label: 'Puerto', when: isOwnConnection },
            { key: 'interfaceMapKey', label: 'Clave interfaz', when: (p: any) => !isOwnConnection(p) },
            { key: 'hostMapKey', label: 'Clave host', when: (p: any) => !isOwnConnection(p) }
        ]);
    }
};

export function register(p: any) {
    (p || platform).registerConnectorPanel(TRANSPORT_NAME, 'DESTINATION', modulabGipeSender);
}
