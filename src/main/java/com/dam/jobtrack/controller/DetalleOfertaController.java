package com.dam.jobtrack.controller;

import com.dam.jobtrack.App.App;
import com.dam.jobtrack.exception.DatabaseException;
import com.dam.jobtrack.model.Empresa;
import com.dam.jobtrack.model.Entrevista;
import com.dam.jobtrack.model.EntrevistaResumen;
import com.dam.jobtrack.model.Nota;
import com.dam.jobtrack.model.Oferta;
import com.dam.jobtrack.repository.EmpresaRepositoryJpa;
import com.dam.jobtrack.repository.EntrevistaRepositoryJpa;
import com.dam.jobtrack.repository.NotaRepositoryJpa;
import com.dam.jobtrack.service.AsistenteIaPort;
import com.dam.jobtrack.service.OllamaService;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class DetalleOfertaController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Label lblTituloOferta;
    @FXML private Label lblSubtituloOferta;
    @FXML private Label lblEstadoBadge;
    @FXML private Label lblSalario;
    @FXML private Hyperlink linkEnlace;
    @FXML private TextArea txtDescripcion;

    @FXML private Label lblEmpresaNombre;
    @FXML private Label lblEmpresaSector;
    @FXML private Label lblEmpresaWeb;

    @FXML private TableView<EntrevistaResumen> tablaEntrevistas;
    @FXML private TableColumn<EntrevistaResumen, LocalDate> colEntFecha;
    @FXML private TableColumn<EntrevistaResumen, String> colEntTipo;
    @FXML private TableColumn<EntrevistaResumen, String> colEntResultado;
    @FXML private TableColumn<EntrevistaResumen, String> colEntNotas;

    @FXML private Tab tabNotas;
    @FXML private TextField txtNuevaNota;
    @FXML private Button btnAgregarNota;
    @FXML private Button btnEditarNota;
    @FXML private Button btnEliminarNota;
    @FXML private TableView<Nota> tablaNotas;
    @FXML private TableColumn<Nota, String> colNotaFecha;
    @FXML private TableColumn<Nota, String> colNotaContenido;

    @FXML private Button btnAsistenteIa;
    @FXML private Label lblEstadoIa;

    private Oferta ofertaActual;
    private ListadoOfertasController listadoController;

    private final ObservableList<EntrevistaResumen> entrevistasData = FXCollections.observableArrayList();
    private final ObservableList<Nota> notasData = FXCollections.observableArrayList();

    private final EmpresaRepositoryJpa empresaRepository = new EmpresaRepositoryJpa();
    private final EntrevistaRepositoryJpa entrevistaRepository = new EntrevistaRepositoryJpa();
    private final NotaRepositoryJpa notaRepository = new NotaRepositoryJpa();
    private final AsistenteIaPort asistenteIaService = new OllamaService();

    @FXML
    private void initialize() {
        colEntFecha.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().fecha()));
        colEntTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().tipo()));
        colEntResultado.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().resultado() != null ? cell.getValue().resultado() : "Pendiente"
        ));
        colEntNotas.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().notas()));
        tablaEntrevistas.setItems(entrevistasData);

        colNotaFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaCreacion() != null
                        ? cell.getValue().getFechaCreacion().format(FORMATO_FECHA_HORA)
                        : "-"
        ));
        colNotaContenido.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getContenido()));
        tablaNotas.setItems(notasData);

        btnAgregarNota.disableProperty().bind(txtNuevaNota.textProperty().isEmpty());
        btnEditarNota.disableProperty().bind(tablaNotas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminarNota.disableProperty().bind(tablaNotas.getSelectionModel().selectedItemProperty().isNull());
        tabNotas.textProperty().bind(Bindings.concat("Notas de Seguimiento (", Bindings.size(notasData), ")"));
    }

    public void setOferta(Oferta oferta, ListadoOfertasController listadoController) {
        this.ofertaActual = oferta;
        this.listadoController = listadoController;

        lblTituloOferta.setText(oferta.getTitulo());
        lblSubtituloOferta.setText("Candidatura #" + oferta.getId() + " • Postulada el " + oferta.getFechaPostulacion());
        lblEstadoBadge.setText(oferta.getEstado());
        aplicarEstiloBadge(oferta.getEstado());

        lblSalario.setText(oferta.getSalario() != null ? oferta.getSalario() + " € / año" : "No especificado");
        linkEnlace.setText((oferta.getEnlace() != null && !oferta.getEnlace().isBlank()) ? oferta.getEnlace() : "Sin enlace");
        txtDescripcion.setText(oferta.getDescripcion() != null ? oferta.getDescripcion() : "");

        cargarDatosEmpresaYEntrevistas(oferta.getIdEmpresa(), oferta.getId());
        cargarNotas(oferta.getId());
    }

    private void cargarDatosEmpresaYEntrevistas(int idEmpresa, int idOferta) {
        empresaRepository.findById(idEmpresa).ifPresent((Empresa emp) -> {
            lblEmpresaNombre.setText(emp.getNombre());
            lblEmpresaSector.setText(emp.getSector() != null ? emp.getSector() : "-");
            lblEmpresaWeb.setText(emp.getWeb() != null ? emp.getWeb() : "-");
        });

        entrevistasData.clear();
        List<Entrevista> entrevistas = entrevistaRepository.findByOferta(idOferta);
        for (Entrevista ent : entrevistas) {
            entrevistasData.add(new EntrevistaResumen(
                    ent.getId(),
                    ent.getFecha(),
                    ent.getTipo(),
                    ent.getResultado(),
                    ent.getNotas()
            ));
        }
    }

    private void cargarNotas(int idOferta) {
        notasData.setAll(notaRepository.findByOferta(idOferta));
    }

    @FXML
    private void handleAsistenteIa() {
        if (ofertaActual == null) {
            return;
        }

        btnAsistenteIa.setDisable(true);
        lblEstadoIa.setText("Generando carta de presentación con IA local...");

        Task<String> tareaGenerarCarta = new Task<>() {
            @Override
            protected String call() throws Exception {
                return asistenteIaService.generarCartaPresentacion(ofertaActual);
            }
        };

        tareaGenerarCarta.setOnSucceeded(event -> {
            btnAsistenteIa.setDisable(false);
            lblEstadoIa.setText("");
            mostrarDialogoCartaPresentacion(tareaGenerarCarta.getValue());
        });

        tareaGenerarCarta.setOnFailed(event -> {
            btnAsistenteIa.setDisable(false);
            lblEstadoIa.setText("");
            Throwable error = tareaGenerarCarta.getException();
            String mensaje = (error != null && error.getMessage() != null)
                    ? error.getMessage()
                    : "No se pudo obtener respuesta del servidor local de Ollama.";
            mostrarAlerta(Alert.AlertType.ERROR, "Asistente IA no disponible", mensaje);
        });

        Thread hiloIa = new Thread(tareaGenerarCarta);
        hiloIa.setDaemon(true);
        hiloIa.start();
    }

    private void mostrarDialogoCartaPresentacion(String textoCarta) {
        Dialog<Void> dialogo = new Dialog<>();
        dialogo.setTitle("Asistente IA • Carta de Presentación");
        dialogo.setHeaderText("Borrador generado para: " + ofertaActual.getTitulo() + " (" + ofertaActual.getNombreEmpresa() + ")");
        dialogo.initOwner(lblTituloOferta.getScene().getWindow());

        TextArea areaCarta = new TextArea(textoCarta);
        areaCarta.setWrapText(true);
        areaCarta.setEditable(true);
        areaCarta.setPrefWidth(620.0);
        areaCarta.setPrefHeight(360.0);
        VBox.setVgrow(areaCarta, Priority.ALWAYS);

        Label lblCopiado = new Label("");
        lblCopiado.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");

        Button btnCopiar = new Button("Copiar al portapapeles");
        btnCopiar.getStyleClass().add("btn-primary");
        btnCopiar.setOnAction(e -> {
            ClipboardContent contenido = new ClipboardContent();
            contenido.putString(areaCarta.getText());
            Clipboard.getSystemClipboard().setContent(contenido);
            lblCopiado.setText("Texto copiado al portapapeles.");
        });

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);
        HBox barraAcciones = new HBox(10.0, btnCopiar, lblCopiado, espaciador);

        VBox contenedor = new VBox(12.0, areaCarta, barraAcciones);
        contenedor.setPadding(new Insets(12.0));

        dialogo.getDialogPane().setContent(contenedor);
        dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialogo.showAndWait();
    }

    @FXML
    private void handleAgregarNota() {
        String contenido = txtNuevaNota.getText() != null ? txtNuevaNota.getText().trim() : "";
        if (contenido.isEmpty() || ofertaActual == null) {
            return;
        }
        try {
            Nota nueva = new Nota(ofertaActual, contenido, LocalDateTime.now());
            notaRepository.save(nueva);
            txtNuevaNota.clear();
            cargarNotas(ofertaActual.getId());
        } catch (DatabaseException error) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar nota", error.getMessage());
        }
    }

    @FXML
    private void handleEditarNota() {
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        TextInputDialog dialogo = new TextInputDialog(seleccionada.getContenido());
        dialogo.setTitle("Editar Nota");
        dialogo.setHeaderText("Modificar nota del " + seleccionada.getFechaCreacion().format(FORMATO_FECHA_HORA));
        dialogo.setContentText("Contenido:");

        Optional<String> resultado = dialogo.showAndWait();
        resultado.ifPresent(nuevoTexto -> {
            String limpio = nuevoTexto.trim();
            if (limpio.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Contenido vacío", "La nota no puede quedar vacía.");
                return;
            }
            try {
                seleccionada.setContenido(limpio);
                notaRepository.update(seleccionada);
                cargarNotas(ofertaActual.getId());
            } catch (DatabaseException error) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar nota", error.getMessage());
            }
        });
    }

    @FXML
    private void handleEliminarNota() {
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar Nota");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas eliminar la nota seleccionada?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                notaRepository.delete(seleccionada.getId());
                cargarNotas(ofertaActual.getId());
            } catch (DatabaseException error) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar nota", error.getMessage());
            }
        }
    }

    private void aplicarEstiloBadge(String estado) {
        String estiloBase = "-fx-font-weight: bold; -fx-padding: 6 14 6 14; -fx-background-radius: 14px; ";
        switch (estado) {
            case "Aceptada" -> lblEstadoBadge.setStyle(estiloBase + "-fx-background-color: #DCFCE7; -fx-text-fill: #15803D;");
            case "Rechazada" -> lblEstadoBadge.setStyle(estiloBase + "-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C;");
            case "En proceso" -> lblEstadoBadge.setStyle(estiloBase + "-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8;");
            default -> lblEstadoBadge.setStyle(estiloBase + "-fx-background-color: #F1F5F9; -fx-text-fill: #475569;");
        }
    }

    @FXML
    private void handleAbrirEnlace() {
        String url = linkEnlace.getText();
        if (url != null && url.startsWith("http") && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(new URI(url));
            } catch (Exception ignored) {
            }
        }
    }

    @FXML
    private void handleGestionarEntrevistas() {
        App.abrirVentanaEntrevistas(ofertaActual, tablaEntrevistas.getScene().getWindow());
        cargarDatosEmpresaYEntrevistas(ofertaActual.getIdEmpresa(), ofertaActual.getId());
    }

    @FXML
    private void handleEditarOferta() {
        handleCerrar();
        Platform.runLater(() -> App.abrirFormularioOferta(ofertaActual, listadoController));
    }

    @FXML
    private void handleCerrar() {
        Stage stage = (Stage) lblTituloOferta.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}