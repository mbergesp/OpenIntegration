package com.mirth.connect.connectors.modulabgipe;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.TitledBorder;

import net.miginfocom.swing.MigLayout;

import org.apache.commons.lang3.StringUtils;

import com.mirth.connect.client.ui.UIConstants;
import com.mirth.connect.client.ui.components.MirthCheckBox;
import com.mirth.connect.client.ui.components.MirthPasswordField;
import com.mirth.connect.client.ui.components.MirthRadioButton;
import com.mirth.connect.client.ui.components.MirthTextArea;
import com.mirth.connect.client.ui.components.MirthTextField;
import com.mirth.connect.client.ui.panels.connectors.ConnectorSettingsPanel;
import com.mirth.connect.donkey.model.channel.ConnectorProperties;

/**
 * Panel del conector "Modulab GIPE Sender" para el Administrator clasico (Swing).
 */
public class ModulabGipeWriter extends ConnectorSettingsPanel {

    private MirthRadioButton channelMapModeRadio;
    private MirthRadioButton connectorModeRadio;
    private MirthTextField interfaceMapKeyField;
    private MirthTextField hostMapKeyField;
    private MirthTextField hostField;
    private MirthTextField portField;
    private MirthTextField usernameField;
    private MirthPasswordField passwordField;
    private MirthTextField applicationCodeField;
    private MirthTextField centerCodeField;

    private MirthTextField messageTemplateField;
    private MirthTextField cInformacionField;
    private MirthTextField cInformacionNteField;
    private MirthTextField prefijoNumHostField;
    private MirthTextField rejectContainerReasonField;
    private MirthTextField idGrupoUsuariosField;
    private MirthCheckBox reglasRegistroCheck;
    private MirthCheckBox recibirMuestrasCheck;
    private MirthCheckBox dateCollectionCheck;
    private MirthCheckBox newDoctorCheck;
    private MirthTextArea forcedCodesArea;

    private MirthTextField responseVariableField;
    private MirthCheckBox errorOnEmptyResponseCheck;

    public ModulabGipeWriter() {
        initComponents();
    }

    @Override
    public String getConnectorName() {
        return new ModulabGipeDispatcherProperties().getName();
    }

    @Override
    public ConnectorProperties getProperties() {
        ModulabGipeDispatcherProperties p = new ModulabGipeDispatcherProperties();

        p.setConnectionMode(connectorModeRadio.isSelected() ? ModulabGipeDispatcherProperties.MODE_CONNECTOR : ModulabGipeDispatcherProperties.MODE_CHANNEL_MAP);
        p.setInterfaceMapKey(interfaceMapKeyField.getText());
        p.setHostMapKey(hostMapKeyField.getText());
        p.setHost(hostField.getText());
        p.setPort(portField.getText());
        p.setUsername(usernameField.getText());
        p.setPassword(new String(passwordField.getPassword()));
        p.setApplicationCode(applicationCodeField.getText());
        p.setCenterCode(centerCodeField.getText());

        p.setMessageTemplate(messageTemplateField.getText());
        p.setCInformacion(cInformacionField.getText());
        p.setCInformacionNte(cInformacionNteField.getText());
        p.setPrefijoNumHost(prefijoNumHostField.getText());
        p.setRejectContainerReason(rejectContainerReasonField.getText());
        p.setIdGrupoUsuarios(idGrupoUsuariosField.getText());
        p.setReglasRegistro(reglasRegistroCheck.isSelected());
        p.setRecibirMuestras(recibirMuestrasCheck.isSelected());
        p.setDateCollection(dateCollectionCheck.isSelected());
        p.setNewDoctor(newDoctorCheck.isSelected());
        p.setForcedCodes(forcedCodesArea.getText());

        p.setResponseVariable(responseVariableField.getText());
        p.setErrorOnEmptyResponse(errorOnEmptyResponseCheck.isSelected());

        return p;
    }

    @Override
    public void setProperties(ConnectorProperties properties) {
        ModulabGipeDispatcherProperties p = (ModulabGipeDispatcherProperties) properties;

        boolean connectorMode = p.isConnectorManagedConnection();
        connectorModeRadio.setSelected(connectorMode);
        channelMapModeRadio.setSelected(!connectorMode);
        interfaceMapKeyField.setText(p.getInterfaceMapKey());
        hostMapKeyField.setText(p.getHostMapKey());
        hostField.setText(p.getHost());
        portField.setText(p.getPort());
        usernameField.setText(p.getUsername());
        passwordField.setText(p.getPassword());
        applicationCodeField.setText(p.getApplicationCode());
        centerCodeField.setText(p.getCenterCode());

        messageTemplateField.setText(p.getMessageTemplate());
        cInformacionField.setText(p.getCInformacion());
        cInformacionNteField.setText(p.getCInformacionNte());
        prefijoNumHostField.setText(p.getPrefijoNumHost());
        rejectContainerReasonField.setText(p.getRejectContainerReason());
        idGrupoUsuariosField.setText(p.getIdGrupoUsuarios());
        reglasRegistroCheck.setSelected(p.isReglasRegistro());
        recibirMuestrasCheck.setSelected(p.isRecibirMuestras());
        dateCollectionCheck.setSelected(p.isDateCollection());
        newDoctorCheck.setSelected(p.isNewDoctor());
        forcedCodesArea.setText(p.getForcedCodes());

        responseVariableField.setText(p.getResponseVariable());
        errorOnEmptyResponseCheck.setSelected(p.isErrorOnEmptyResponse());

        updateConnectionModeEnabled();
    }

    @Override
    public ConnectorProperties getDefaults() {
        return new ModulabGipeDispatcherProperties();
    }

    @Override
    public boolean checkProperties(ConnectorProperties properties, boolean highlight) {
        ModulabGipeDispatcherProperties p = (ModulabGipeDispatcherProperties) properties;
        boolean valid = true;

        valid &= require(messageTemplateField, p.getMessageTemplate(), highlight);
        if (p.isConnectorManagedConnection()) {
            valid &= require(hostField, p.getHost(), highlight);
            valid &= require(portField, p.getPort(), highlight);
        } else {
            valid &= require(interfaceMapKeyField, p.getInterfaceMapKey(), highlight);
            valid &= require(hostMapKeyField, p.getHostMapKey(), highlight);
        }
        return valid;
    }

    private boolean require(MirthTextField field, String value, boolean highlight) {
        if (StringUtils.isBlank(value)) {
            if (highlight) {
                field.setBackground(UIConstants.INVALID_COLOR);
            }
            return false;
        }
        return true;
    }

    @Override
    public void resetInvalidProperties() {
        messageTemplateField.setBackground(null);
        hostField.setBackground(null);
        portField.setBackground(null);
        interfaceMapKeyField.setBackground(null);
        hostMapKeyField.setBackground(null);
    }

    private void updateConnectionModeEnabled() {
        boolean own = connectorModeRadio.isSelected();
        interfaceMapKeyField.setEnabled(!own);
        hostMapKeyField.setEnabled(!own);
        hostField.setEnabled(own);
        portField.setEnabled(own);
        usernameField.setEnabled(own);
        passwordField.setEnabled(own);
        applicationCodeField.setEnabled(own);
        centerCodeField.setEnabled(own);
    }

    private void initComponents() {
        setBackground(UIConstants.BACKGROUND_COLOR);
        setLayout(new MigLayout("insets 0, novisualpadding, hidemode 3, fillx, wrap 1", "[grow]"));

        // ---- Conexión ----
        channelMapModeRadio = new MirthRadioButton("Usar la conexión del deploy script (globalChannelMap)");
        connectorModeRadio = new MirthRadioButton("Conexión propia del conector");
        for (MirthRadioButton radio : new MirthRadioButton[] { channelMapModeRadio, connectorModeRadio }) {
            radio.setBackground(UIConstants.BACKGROUND_COLOR);
            radio.addActionListener(e -> updateConnectionModeEnabled());
        }
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(channelMapModeRadio);
        modeGroup.add(connectorModeRadio);
        channelMapModeRadio.setToolTipText("Usa los objetos que el deploy script guarda en globalChannelMap (comportamiento actual del canal).");
        connectorModeRadio.setToolTipText("El conector abre la conexión con Modulab al iniciar el canal y la cierra al pararlo. El deploy script ya no hace falta.");

        interfaceMapKeyField = textField("Clave de globalChannelMap con el ModulabApplicationActionInterface.");
        hostMapKeyField = textField("Clave de globalChannelMap con el host de Modulab.");
        hostField = textField("Host del servidor Modulab. Admite ${variables}.");
        portField = textField("Puerto de Modulab. Admite ${variables}.");
        usernameField = textField("Usuario de Modulab. Admite ${variables}.");
        passwordField = new MirthPasswordField();
        passwordField.setToolTipText("Contraseña de Modulab. Se recomienda ${clave} de la Configuration Map en lugar del valor en claro.");
        applicationCodeField = textField("5o parámetro de ModulabConnection (en el canal actual: GIPEP).");
        centerCodeField = textField("6o parámetro de ModulabConnection (en el canal actual: 332).");

        JPanel connectionPanel = section("Conexión Modulab");
        connectionPanel.add(channelMapModeRadio, "span 2, alignx left");
        connectionPanel.add(connectorModeRadio, "span 2, alignx left");
        addRow(connectionPanel, "Clave interfaz:", interfaceMapKeyField, "w 250!");
        addRow(connectionPanel, "Clave host:", hostMapKeyField, "w 250!");
        addRow(connectionPanel, "Host:", hostField, "w 200!");
        addRow(connectionPanel, "Puerto:", portField, "w 75!");
        addRow(connectionPanel, "Usuario:", usernameField, "w 150!");
        addRow(connectionPanel, "Contraseña:", passwordField, "w 150!");
        addRow(connectionPanel, "Aplicación:", applicationCodeField, "w 150!");
        addRow(connectionPanel, "Centro:", centerCodeField, "w 150!");
        add(connectionPanel, "growx");

        // ---- Petición ----
        messageTemplateField = textField("Mensaje que se envia a newRequest. Por defecto ${mensaje} (variable del transformer de origen).");
        cInformacionField = textField("Código valor información adicional para diagnostico (Cinformacion).");
        cInformacionNteField = textField("Código valor información adicional para comentario GIPE (CinformacionNTE).");
        prefijoNumHostField = textField("Prefijo para el OrderPlacerNumber (prefijoNUMHOST).");
        rejectContainerReasonField = textField("id_incidencia de contenedor (rejectContainerReason).");
        idGrupoUsuariosField = textField("Grupo de usuarios (idgrupousuarios).");
        reglasRegistroCheck = checkBox("Aplicar reglas de registro", "reglasregistro");
        recibirMuestrasCheck = checkBox("Autorecibir muestras", "recibirmuestras");
        dateCollectionCheck = checkBox("Date collection", "datecollection");
        newDoctorCheck = checkBox("Nuevo doctor (NewDoctor)", "NewDoctor");
        forcedCodesArea = new MirthTextArea();
        forcedCodesArea.setRows(4);
        forcedCodesArea.setToolTipText("forcedCodes: un código por línea (también se aceptan comas). Ej.: M-00062");
        JScrollPane forcedCodesScroll = new JScrollPane(forcedCodesArea);

        JPanel requestPanel = section("Petición GIPE");
        addRow(requestPanel, "Mensaje:", messageTemplateField, "w 250!");
        addRow(requestPanel, "Cinformacion:", cInformacionField, "w 150!");
        addRow(requestPanel, "CinformacionNTE:", cInformacionNteField, "w 150!");
        addRow(requestPanel, "Prefijo NUMHOST:", prefijoNumHostField, "w 75!");
        addRow(requestPanel, "rejectContainerReason:", rejectContainerReasonField, "w 150!");
        addRow(requestPanel, "idgrupousuarios:", idGrupoUsuariosField, "w 75!");
        requestPanel.add(new JLabel(), "");
        requestPanel.add(reglasRegistroCheck, "split 2");
        requestPanel.add(recibirMuestrasCheck, "");
        requestPanel.add(new JLabel(), "");
        requestPanel.add(dateCollectionCheck, "split 2");
        requestPanel.add(newDoctorCheck, "");
        addRow(requestPanel, "forcedCodes:", forcedCodesScroll, "w 250!, h 70!");
        add(requestPanel, "growx");

        // ---- Respuesta ----
        responseVariableField = textField("Variable del responseMap donde se guarda la respuesta (la que usa el origen como respuesta).");
        errorOnEmptyResponseCheck = checkBox("Marcar como ERROR si Modulab no devuelve respuesta", null);

        JPanel responsePanel = section("Respuesta");
        addRow(responsePanel, "Variable respuesta:", responseVariableField, "w 150!");
        responsePanel.add(new JLabel(), "");
        responsePanel.add(errorOnEmptyResponseCheck, "");
        add(responsePanel, "growx");

        channelMapModeRadio.setSelected(true);
        updateConnectionModeEnabled();
    }

    private JPanel section(String title) {
        JPanel panel = new JPanel(new MigLayout("insets 4 8 4 4, novisualpadding, hidemode 3, gap 12 6, wrap 2", "[right][left]"));
        panel.setBackground(UIConstants.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(204, 204, 204)), title, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 11)));
        return panel;
    }

    private void addRow(JPanel panel, String label, java.awt.Component component, String constraints) {
        panel.add(new JLabel(label));
        panel.add(component, constraints);
    }

    private MirthTextField textField(String tooltip) {
        MirthTextField field = new MirthTextField();
        field.setToolTipText(tooltip);
        return field;
    }

    private MirthCheckBox checkBox(String text, String variable) {
        MirthCheckBox check = new MirthCheckBox(text);
        check.setBackground(UIConstants.BACKGROUND_COLOR);
        if (variable != null) {
            check.setToolTipText("Parámetro " + variable + " de newRequest.");
        }
        return check;
    }
}
