package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.dao.PersistenciaException;
import org.example.model.*;
import org.example.repository.CintaVivaRepository;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtCodigo, txtDescripcion, txtTarifa, txtRut, txtNombre, txtCorreo, txtCantidad;
    @FXML private ComboBox<String> cmbTipo, cmbDetalle;
    @FXML private Label lblMensaje;
    @FXML private TableView<TrabajoDigitalizacion> tabla;
    @FXML private TableColumn<TrabajoDigitalizacion, String> colCodigo, colTipo, colPrecio;

    @FXML private TableColumn<TrabajoDigitalizacion, String> colCliente, colDetalle, colPeso, colEstado;
    @FXML private Label lblTotalTrabajos, lblCupoVideos, lblCupoEscaneos, lblTotalIngresos;

    private final ObservableList<TrabajoDigitalizacion> lista = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getIntegerInstance(new Locale("es", "CL"));
    private CintaVivaRepository repositorio;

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
        tabla.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((obs, antes, texto) -> filtrarTabla(texto));
        configurarColumnasOpcionales();
    }

    public void inicializarDatos(CintaVivaRepository repositorio) {
        this.repositorio = repositorio;
        refrescarVista();
    }
    private void filtrarTabla(String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        listaFiltrada.setPredicate(t -> buscado.isEmpty()
                || t.getCodigo().toLowerCase().contains(buscado)
                || t.getDescripcion().toLowerCase().contains(buscado)
                || t.getTipo().toLowerCase().contains(buscado)
                || t.getCliente().getNombre().toLowerCase().contains(buscado)
                || t.getCliente().getRut().toLowerCase().contains(buscado));
    }

    @FXML
    private void onGuardar() {
        try {
            if (cmbTipo.getValue() == null) {
                throw new ValidacionException("tipo", "Debes elegir el tipo de trabajo.");
            }
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtCorreo.getText());
            int tarifa = parsearEntero(txtTarifa.getText(), "La tarifa base debe ser un número entero.");
            int cantidad = parsearEntero(txtCantidad.getText(), "Los minutos o la cantidad de fotos deben ser un número entero.");
            EstadoDigitalizacion estado = EstadoDigitalizacion.inicial();

            TrabajoDigitalizacion trabajo;
            if ("VIDEO".equals(cmbTipo.getValue())) {
                trabajo = new DigitalizacionVideo(txtCodigo.getText(), txtDescripcion.getText(),
                        tarifa, estado, cliente, cmbDetalle.getValue(), cantidad);
            } else {
                trabajo = new EscaneoFotografico(txtCodigo.getText(), txtDescripcion.getText(),
                        tarifa, estado, cliente, cmbDetalle.getValue(), cantidad);
            }

            if (repositorio.buscarClientePorRut(cliente.getRut()) == null) {
                repositorio.registrarCliente(cliente);
            }
            repositorio.registrarTrabajo(trabajo);

            refrescarVista();
            limpiarCamposTrabajo();
            mostrarExito("Trabajo " + trabajo.getCodigo() + " guardado correctamente.");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlertaBD("Error al guardar", e.getMessage());
        }
    }
    @FXML
    private void onLimpiar() {
        txtDescripcion.clear();
        txtTarifa.clear();
        txtRut.clear();
        txtNombre.clear();
        txtCorreo.clear();
        txtCantidad.clear();
        cmbTipo.setValue(null);
        cmbDetalle.setValue(null);
        lblMensaje.setText("");
    }
    @FXML
    private void onAvanzarEstado() {
        TrabajoDigitalizacion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un trabajo de la tabla para avanzar su estado.");
            return;
        }
        try {
            TrabajoDigitalizacion actualizado = repositorio.avanzarEstado(seleccionado.getCodigo());
            refrescarVista();
            mostrarExito("Trabajo " + actualizado.getCodigo() + " actualizado a: " + actualizado.getEstado() + ".");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlertaBD("Error al actualizar estado", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        TrabajoDigitalizacion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un trabajo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("¿Eliminar el trabajo " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("El trabajo se borrara permanentemente.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarTrabajo(seleccionado.getCodigo());
                refrescarVista();
                mostrarExito("Trabajo " + seleccionado.getCodigo() + " eliminado.");
            } catch (ValidacionException e) {
                mostrarError(e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlertaBD("Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onVerEtiqueta() {
        TrabajoDigitalizacion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un trabajo de la tabla para ver su etiqueta.");
            return;
        }

        int totalFinal = repositorio.calcularPrecioFinal(seleccionado, lista);
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Etiqueta de Entrega Digital");
        info.setHeaderText("Entregable · " + seleccionado.getCodigo());
        info.setContentText(seleccionado.generarEtiquetaEntrega()
                + "\nPeso estimado: " + String.format(Locale.US, "%.1f MB", seleccionado.calcularPesoEstimadoMB())
                + "\nTotal a pagar: $" + formatoCLP.format(totalFinal) + " CLP");
        info.showAndWait();
    }

    @FXML
    private void onBuscarClientePorRut() {
        try {
            Cliente encontrado = repositorio.buscarClientePorRut(txtRut.getText());
            if (encontrado != null) {
                txtNombre.setText(encontrado.getNombre());
                txtCorreo.setText(encontrado.getCorreo());
                mostrarExito("Cliente encontrado: " + encontrado.getNombre());
            } else {
                mostrarError("RUT no registrado. Complete el campo nombre y correo para crearlo al guardar.");
            }
        } catch (PersistenciaException e) {
            mostrarAlertaBD("Error en la bsqueda", e.getMessage());
        }
    }


    private void refrescarVista() {
        try {
            lista.setAll(repositorio.listarTrabajos());
            tabla.refresh();
            txtCodigo.setText(repositorio.generarSiguienteCodigo());
            actualizarIndicadores();
        } catch (PersistenciaException e) {
            mostrarAlertaBD("Error al cargar datos de mysql", e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        if (lblTotalTrabajos != null) {
            lblTotalTrabajos.setText("Trabajos: " + lista.size());
        }
        if (lblCupoVideos != null) {
            lblCupoVideos.setText("Digitalizacion de video activos: "
                    + repositorio.contarVideosActivos(lista) + "/" + CintaVivaRepository.MAX_VIDEOS_ACTIVOS);
        }
        if (lblCupoEscaneos != null) {
            lblCupoEscaneos.setText("Escaneos fotograficos activos: "
                    + repositorio.contarEscaneosActivos(lista) + "/" + CintaVivaRepository.MAX_ESCANEOS_ACTIVOS);
        }
        if (lblTotalIngresos != null) {
            lblTotalIngresos.setText("Total CLP: $"
                    + formatoCLP.format(repositorio.calcularTotalIngresos(lista)));
        }
    }

    private void configurarColumnasOpcionales() {
        if (colCliente != null) {
            colCliente.setCellValueFactory(c -> {
                Cliente cli = c.getValue().getCliente();
                boolean desc = repositorio != null && repositorio.aplicaDescuento(cli.getRut(), lista);
                return new ReadOnlyObjectWrapper<>(cli.getRut() + " - " + cli.getNombre() + (desc ? " (-10%)" : ""));
            });
        }
        if (colDetalle != null) {
            colDetalle.setCellValueFactory(c -> {
                TrabajoDigitalizacion t = c.getValue();
                if (t instanceof DigitalizacionVideo v) {
                    return new ReadOnlyObjectWrapper<>(v.getFormato() + " (" + v.getDuracion() + " min)");
                } else if (t instanceof EscaneoFotografico e) {
                    return new ReadOnlyObjectWrapper<>(e.getSoporte() + " (" + e.getCantidadFotos() + " fotos)");
                }
                return new ReadOnlyObjectWrapper<>("-");
            });
        }
        if (colPeso != null) {
            colPeso.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                    String.format(Locale.US, "%.1f MB", c.getValue().calcularPesoEstimadoMB())));
        }
        if (colEstado != null) {
            colEstado.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado().toString()));
        }
    }

    private void limpiarCamposTrabajo() {
        txtDescripcion.clear();
        txtTarifa.clear();
        txtCantidad.clear();
    }

    private int parsearEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("numero", mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("numero", mensajeError);
        }
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarAlertaBD(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
