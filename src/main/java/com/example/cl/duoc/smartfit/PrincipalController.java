package com.example.cl.duoc.smartfit;

import com.example.cl.duoc.smartfit.dao.MembresiaDAOImpl;
import com.example.cl.duoc.smartfit.dao.SocioDAOImpl;
import com.example.cl.duoc.smartfit.modelo.Membresia;
import com.example.cl.duoc.smartfit.repository.MembresiaRepository;
import com.example.cl.duoc.smartfit.repository.SocioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private TableView<Membresia> tablaMembresias;
    @FXML
    private TableColumn<Membresia, String> colCodigo;
    @FXML
    private TableColumn<Membresia, String> colTipo;
    @FXML
    private TableColumn<Membresia, String> colNombrePlan;
    @FXML
    private TableColumn<Membresia, String> colSocio;
    @FXML
    private TableColumn<Membresia, String> colEstado;
    @FXML
    private TableColumn<Membresia, String> colCosto;
    @FXML
    private Label lblTotalRegistros;
    @FXML
    private Label lblSumaCostos;

    private MembresiaRepository membresiaRepo;
    private SocioRepository socioRepo;
    private List<Membresia> listaCompleta;
    private ObservableList<Membresia> listaObservable;

    @FXML
    public void initialize() {
        membresiaRepo = new MembresiaRepository(new MembresiaDAOImpl());
        socioRepo = new SocioRepository(new SocioDAOImpl());
        listaCompleta = new ArrayList<>();
        listaObservable = FXCollections.observableArrayList();

        configurarTabla();
        configurarFiltros();
        cargarDatos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoPlan()));
        colNombrePlan.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombrePlan()));
        colSocio.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getSocio().getNombreCompleto() + " (" + cell.getValue().getSocio().getRut() + ")"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colCosto.setCellValueFactory(cell -> new SimpleStringProperty("$" + cell.getValue().calcularCostoTotal()));

        tablaMembresias.setItems(listaObservable);

        tablaMembresias.setRowFactory(tv -> new TableRow<Membresia>() {
            @Override
            protected void updateItem(Membresia item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-registrado", "estado-activo", "estado-vencido", "estado-finalizado");
                if (item != null && !empty) {
                    String estado = item.getEstado();
                    if ("Registrado".equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-registrado");
                    } else if ("Activo".equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-activo");
                    } else if ("Vencido".equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-vencido");
                    } else if ("Finalizado".equalsIgnoreCase(estado)) {
                        getStyleClass().add("estado-finalizado");
                    }
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "ESTANDAR", "GUIADO"));
        cmbFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    public void cargarDatos() {
        try {
            listaCompleta = membresiaRepo.listarTodas();
            aplicarFiltros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar las membresias: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue() == null ? "Todos" : cmbFiltroTipo.getValue();

        listaObservable.clear();
        int sumaTotal = 0;

        for (int i = 0; i < listaCompleta.size(); i++) {
            Membresia m = listaCompleta.get(i);

            boolean coincideTipo = "Todos".equalsIgnoreCase(tipoSeleccionado)
                    || m.getTipoPlan().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || m.getCodigo().toLowerCase().contains(texto)
                    || m.getSocio().getNombreCompleto().toLowerCase().contains(texto)
                    || m.getSocio().getRut().toLowerCase().contains(texto);

            if (coincideTipo && coincideTexto) {
                listaObservable.add(m);
                sumaTotal += m.calcularCostoTotal();
            }
        }

        lblTotalRegistros.setText("Membresias registradas: " + listaObservable.size());
        lblSumaCostos.setText("Suma costo total: $" + sumaTotal);
    }

    @FXML
    private void abrirNuevaMembresia() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirEditarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Debe seleccionar una membresia de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(Membresia membresiaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(membresiaRepo, socioRepo, membresiaEditar);

            Stage stage = new Stage();
            stage.setTitle(membresiaEditar == null ? "Nueva Membresia" : "Editar Membresia");
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            if (getClass().getResource("estilos.css") != null) {
                scene.getStylesheets().add(getClass().getResource("estilos.css").toExternalForm());
            }
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Debe seleccionar una membresia de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("Eliminar membresia " + seleccionada.getCodigo());
        confirmacion.setContentText("Esta seguro que desea eliminar esta membresia?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = membresiaRepo.eliminar(seleccionada.getCodigo());
                if (eliminado) {
                    cargarDatos();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "La membresia fue eliminada correctamente.");
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}