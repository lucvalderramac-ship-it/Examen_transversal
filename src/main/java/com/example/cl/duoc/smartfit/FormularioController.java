package com.example.cl.duoc.smartfit;

import com.example.cl.duoc.smartfit.modelo.Membresia;
import com.example.cl.duoc.smartfit.modelo.PlanEstandar;
import com.example.cl.duoc.smartfit.modelo.PlanGuiado;
import com.example.cl.duoc.smartfit.modelo.Socio;
import com.example.cl.duoc.smartfit.repository.MembresiaRepository;
import com.example.cl.duoc.smartfit.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class FormularioController {

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private CheckBox chkNuevoSocio;
    @FXML
    private ComboBox<Socio> cmbSocios;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombreSocio;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<String> cmbTipoPlan;
    @FXML
    private TextField txtNombrePlan;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private TextField txtDuracion;
    @FXML
    private TextField txtTarifaBase;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private TextField txtSesiones;
    @FXML
    private ComboBox<String> cmbModalidad;
    @FXML
    private TextField txtHorasAsesoria;
    @FXML
    private ComboBox<String> cmbEnfoque;

    private MembresiaRepository membresiaRepo;
    private SocioRepository socioRepo;
    private Membresia membresiaEdicion;
    private boolean guardadoExitoso;

    @FXML
    public void initialize() {
        cmbTipoPlan.setItems(FXCollections.observableArrayList("ESTANDAR", "GUIADO"));
        cmbTipoPlan.setValue("ESTANDAR");

        cmbEstado.setItems(FXCollections.observableArrayList("Registrado", "Activo", "Vencido", "Finalizado"));
        cmbEstado.setValue("Registrado");

        cmbModalidad.setItems(FXCollections.observableArrayList("Presencial", "Hibrida", "FinDeSemana"));
        cmbModalidad.setValue("Presencial");

        cmbEnfoque.setItems(FXCollections.observableArrayList("Fuerza", "Cardio", "Funcional"));
        cmbEnfoque.setValue("Fuerza");

        dpFechaInicio.setValue(LocalDate.now());
        cambiarModoSocio();
        cambiarTipoPlan();
    }

    public void inicializarDatos(MembresiaRepository membresiaRepo, SocioRepository socioRepo, Membresia membresiaEdicion) {
        this.membresiaRepo = membresiaRepo;
        this.socioRepo = socioRepo;
        this.membresiaEdicion = membresiaEdicion;
        this.guardadoExitoso = false;

        cargarSocios();

        if (membresiaEdicion != null) {
            lblTituloFormulario.setText("Editar Membresia");
            txtCodigo.setText(membresiaEdicion.getCodigo());
            txtCodigo.setDisable(true);

            chkNuevoSocio.setSelected(false);
            chkNuevoSocio.setDisable(true);
            cambiarModoSocio();
            seleccionarSocioEnCombo(membresiaEdicion.getSocio().getIdSocio());

            cmbTipoPlan.setValue(membresiaEdicion.getTipoPlan());
            txtNombrePlan.setText(membresiaEdicion.getNombrePlan());
            dpFechaInicio.setValue(membresiaEdicion.getFechaInicio());
            txtDuracion.setText(String.valueOf(membresiaEdicion.getDuracionMeses()));
            txtTarifaBase.setText(String.valueOf(membresiaEdicion.getTarifaBase()));
            cmbEstado.setValue(membresiaEdicion.getEstado());
            cmbEstado.setDisable(false);

            if (membresiaEdicion instanceof PlanEstandar) {
                PlanEstandar pe = (PlanEstandar) membresiaEdicion;
                txtSesiones.setText(String.valueOf(pe.getSesionesSemanales()));
                cmbModalidad.setValue(pe.getModalidad());
            } else if (membresiaEdicion instanceof PlanGuiado) {
                PlanGuiado pg = (PlanGuiado) membresiaEdicion;
                txtHorasAsesoria.setText(String.valueOf(pg.getHorasAsesoria()));
                cmbEnfoque.setValue(pg.getEnfoque());
            }
            cambiarTipoPlan();
        } else {
            lblTituloFormulario.setText("Registrar Membresia");
            cmbEstado.setValue("Registrado");
            cmbEstado.setDisable(true);
        }
    }

    private void cargarSocios() {
        try {
            List<Socio> socios = socioRepo.listarTodos();
            cmbSocios.setItems(FXCollections.observableArrayList(socios));
            if (!socios.isEmpty()) {
                cmbSocios.setValue(socios.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los socios: " + e.getMessage());
        }
    }

    private void seleccionarSocioEnCombo(int idSocio) {
        List<Socio> items = cmbSocios.getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getIdSocio() == idSocio) {
                cmbSocios.setValue(items.get(i));
                break;
            }
        }
    }

    @FXML
    private void cambiarModoSocio() {
        boolean nuevo = chkNuevoSocio.isSelected();
        cmbSocios.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombreSocio.setDisable(!nuevo);
        txtEmail.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    @FXML
    private void cambiarTipoPlan() {
        String tipo = cmbTipoPlan.getValue();
        boolean esEstandar = "ESTANDAR".equalsIgnoreCase(tipo);

        txtSesiones.setDisable(!esEstandar);
        cmbModalidad.setDisable(!esEstandar);

        txtHorasAsesoria.setDisable(esEstandar);
        cmbEnfoque.setDisable(esEstandar);
    }

    @FXML
    private void guardar() {
        try {
            Socio socioSeleccionado;
            if (chkNuevoSocio.isSelected()) {
                Socio nuevoSocio = new Socio(
                        txtRut.getText(),
                        txtNombreSocio.getText(),
                        txtEmail.getText(),
                        txtTelefono.getText()
                );
                socioRepo.registrar(nuevoSocio);
                socioSeleccionado = nuevoSocio;
            } else {
                socioSeleccionado = cmbSocios.getValue();
                if (socioSeleccionado == null) {
                    throw new IllegalArgumentException("Debe seleccionar un socio existente o registrar uno nuevo.");
                }
            }

            String codigo = txtCodigo.getText();
            String tipoPlan = cmbTipoPlan.getValue();
            String nombrePlan = txtNombrePlan.getText();
            LocalDate fechaInicio = dpFechaInicio.getValue();
            int duracion = leerEntero(txtDuracion.getText(), "La duracion en meses debe ser un numero entero.");
            int tarifaBase = leerEntero(txtTarifaBase.getText(), "La tarifa base debe ser un numero entero.");
            String estado = cmbEstado.getValue();

            Membresia membresia;
            if ("ESTANDAR".equalsIgnoreCase(tipoPlan)) {
                int sesiones = leerEntero(txtSesiones.getText(), "Las sesiones semanales deben ser un numero entero.");
                String modalidad = cmbModalidad.getValue();
                membresia = new PlanEstandar(codigo, nombrePlan, fechaInicio, duracion, tarifaBase, estado, socioSeleccionado, sesiones, modalidad);
            } else {
                int horas = leerEntero(txtHorasAsesoria.getText(), "Las horas de asesoria deben ser un numero entero.");
                String enfoque = cmbEnfoque.getValue();
                membresia = new PlanGuiado(codigo, nombrePlan, fechaInicio, duracion, tarifaBase, estado, socioSeleccionado, horas, enfoque);
            }

            if (membresiaEdicion == null) {
                membresiaRepo.registrar(membresia);
            } else {
                membresiaRepo.actualizar(membresia);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato invalido", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo guardar en la base de datos: " + e.getMessage());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}