package com.dam.jobtrack.controller;

import com.dam.jobtrack.service.EstadisticasService;
import com.dam.jobtrack.service.EstadisticasService.Recuento;
import com.dam.jobtrack.service.EstadisticasService.Resumen;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

/** Panel de estadísticas. Equipo de Juan Antonio Moreno Hevilla y Óscar Ramírez Toro. */
public final class EstadisticasController {
    private final EstadisticasService servicio = new EstadisticasService();
    private final ObservableList<Recuento> datosEmpresas = FXCollections.observableArrayList();
    private final ObservableList<Recuento> datosEstados = FXCollections.observableArrayList();
    private final ObservableList<Recuento> datosMeses = FXCollections.observableArrayList();
    private final NumberFormat porcentaje = NumberFormat.getPercentInstance(Locale.forLanguageTag("es-ES"));
    private long totalOfertas;

    @FXML private Label resumen;
    @FXML private Label aviso;
    @FXML private Button actualizar;
    @FXML private TableView<Recuento> empresas;
    @FXML private TableView<Recuento> estados;
    @FXML private TableView<Recuento> meses;
    @FXML private TableColumn<Recuento, String> empresa;
    @FXML private TableColumn<Recuento, Number> totalEmpresa;
    @FXML private TableColumn<Recuento, String> estado;
    @FXML private TableColumn<Recuento, Number> totalEstado;
    @FXML private TableColumn<Recuento, Number> porcentajeEstado;
    @FXML private TableColumn<Recuento, String> mes;
    @FXML private TableColumn<Recuento, Number> totalMes;

    @FXML
    private void initialize() {
        empresas.setItems(datosEmpresas);
        estados.setItems(datosEstados);
        meses.setItems(datosMeses);
        porcentaje.setMaximumFractionDigits(1);
        configurar(empresa, totalEmpresa);
        configurar(estado, totalEstado);
        configurar(mes, totalMes);
        porcentajeEstado.setCellValueFactory(fila -> new ReadOnlyDoubleWrapper(
                totalOfertas == 0 ? 0 : (double) fila.getValue().total() / totalOfertas));
        porcentajeEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number proporcion, boolean vacia) {
                super.updateItem(proporcion, vacia);
                setText(vacia || proporcion == null ? null : porcentaje.format(proporcion));
            }
        });
        cargar();
    }

    private void configurar(TableColumn<Recuento, String> grupo, TableColumn<Recuento, Number> total) {
        grupo.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().grupo()));
        total.setCellValueFactory(fila -> new ReadOnlyLongWrapper(fila.getValue().total()));
    }

    @FXML
    private void cargar() {
        actualizar.setDisable(true);
        aviso.setText("Cargando estadísticas…");
        Task<Resumen> consulta = new Task<>() {
            @Override
            protected Resumen call() {
                return servicio.consultar();
            }
        };
        consulta.setOnSucceeded(event -> {
            mostrar(consulta.getValue());
            actualizar.setDisable(false);
            aviso.setText("");
        });
        consulta.setOnFailed(event -> {
            actualizar.setDisable(false);
            aviso.setText("No se pudieron consultar las estadísticas. Comprueba la conexión con MySQL.");
        });
        Thread.ofVirtual().start(consulta);
    }

    private void mostrar(Resumen datos) {
        totalOfertas = datos.total();
        datosEmpresas.setAll(datos.porEmpresa());
        datosEstados.setAll(datos.porEstado());
        datosMeses.setAll(datos.porMes());

        String tasa = porcentaje.format(datos.porcentajeExito() / 100);
        resumen.setText(totalOfertas == 0 ? "Sin candidaturas registradas"
                : totalOfertas + " candidaturas   ·   " + datos.aceptadas() + " aceptadas   ·   Tasa de éxito del " + tasa);
    }

    @FXML
    private void cerrar() {
        ((Stage) resumen.getScene().getWindow()).close();
    }
}
