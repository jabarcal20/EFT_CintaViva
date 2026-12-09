package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.model.*;

public class MainController {

    @FXML private TextField txtCodigo, txtDescripcion, txtTarifa, txtRut, txtNombre, txtCorreo, txtCantidad;
    @FXML private ComboBox<String> cmbTipo, cmbDetalle;
    @FXML private Label lblMensaje;
    @FXML private TableView<TrabajoDigitalizacion> tabla;
    @FXML private TableColumn<TrabajoDigitalizacion, String> colCodigo, colTipo, colPrecio;

    private final ObservableList<TrabajoDigitalizacion> lista = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("VIDEO", "FOTOS");
        cmbTipo.valueProperty().addListener((obs, antes, tipo) -> {
            cmbDetalle.getItems().clear();
            if ("VIDEO".equals(tipo)) {
                cmbDetalle.getItems().addAll("VHS", "MINIDV", "HI8");
            } else {
                cmbDetalle.getItems().addAll("PAPEL", "NEGATIVO", "DIAPOSITIVA");
            }
        });

        colCodigo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTipo()));
        colPrecio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>("$" + c.getValue().calcularPrecio()));
        tabla.setItems(lista);
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtCorreo.getText());
            int tarifa = Integer.parseInt(txtTarifa.getText().trim());
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            EstadoDigitalizacion estado = EstadoDigitalizacion.inicial();

            if ("VIDEO".equals(cmbTipo.getValue())) {
                lista.add(new DigitalizacionVideo(txtCodigo.getText(), txtDescripcion.getText(),
                        tarifa, estado, cliente, cmbDetalle.getValue(), cantidad));
            } else {
                lista.add(new EscaneoFotografico(txtCodigo.getText(), txtDescripcion.getText(),
                        tarifa, estado, cliente, cmbDetalle.getValue(), cantidad));
            }
            lblMensaje.setText("Guardado");
        } catch (ValidacionException e) {
            lblMensaje.setText(e.getMessage());
        } catch (NumberFormatException e) {
            lblMensaje.setText("La tarifa y la cantidad deben ser números.");
        }
    }
}
