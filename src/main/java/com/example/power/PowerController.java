package com.example.power;

import com.example.power.dao.ServicioDAOMySql;
import com.example.power.dao.SocioDAOMySql;
import com.example.power.model.*;
import com.example.power.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class PowerController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombreServicio;
    @FXML private TextField txtSemanas;
    @FXML private TextField txtHorario;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefono;
    @FXML private VBox boxClaseGrupal;
    @FXML private TextField txtCupo;
    @FXML private TextField txtDisciplina;
    @FXML private VBox boxEntrenamiento;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbNivel;
    @FXML private VBox boxNutricion;
    @FXML private TextField txtControles;
    @FXML private TextField txtTipoPlan;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<ServicioContratado> tblServicios;
    @FXML private TableColumn<ServicioContratado, String> colCodigo;
    @FXML private TableColumn<ServicioContratado, String> colTipo;
    @FXML private TableColumn<ServicioContratado, String> colNombre;
    @FXML private TableColumn<ServicioContratado, String> colSocio;
    @FXML private TableColumn<ServicioContratado, String> colHorario;
    @FXML private TableColumn<ServicioContratado, String> colEstado;
    @FXML private TableColumn<ServicioContratado, String> colCosto;
    @FXML private Label lblResumen;

    private ServicioRepository repository;
    private List<ServicioContratado> todosLosServicios = new ArrayList<>();
    private ObservableList<ServicioContratado> listaTabla = FXCollections.observableArrayList();
    private boolean editando = false;

    @FXML
    public void initialize() {
        repository = new ServicioRepository(new ServicioDAOMySql(), new SocioDAOMySql());

        cmbTipo.getItems().addAll("Clase Grupal", "Entrenamiento Personal", "Evaluación Nutricional");
        cmbEstado.getItems().addAll("Activo", "En Curso", "Finalizado", "Cancelado");
        cmbNivel.getItems().addAll("Básico", "Intermedio", "Avanzado");
        cmbFiltroTipo.getItems().addAll("Todos", "Clase Grupal", "Entrenamiento Personal", "Evaluación Nutricional");

        cmbTipo.setValue("Clase Grupal");
        cmbEstado.setValue("Activo");
        cmbNivel.setValue("Básico");
        cmbFiltroTipo.setValue("Todos");

        mostrarCamposTipo("Clase Grupal");
        configurarTabla();
        cargarDatos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(obtenerTipo(d.getValue())));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreServicio()));
        colSocio.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSocio().getNombreCompleto() + " (" + d.getValue().getSocio().getRut() + ")"
        ));
        colHorario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getHorarioPreferente()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colCosto.setCellValueFactory(d -> {
            ServicioContratado s = d.getValue();
            int costo = repository.calcularCostoFinal(s, todosLosServicios);
            String texto = "$" + costo;
            if (repository.aplicaDescuento(s, todosLosServicios)) {
                texto += " (-10%)";
            }
            return new SimpleStringProperty(texto);
        });

        tblServicios.setItems(listaTabla);
    }

    private void cargarDatos() {
        try {
            todosLosServicios = repository.listarServicios();
            onFiltrar();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", "No se pudo conectar a MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void onCambiarTipo() {
        mostrarCamposTipo(cmbTipo.getValue());
    }

    @FXML
    private void onFiltrar() {
        String busqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoFiltro = cmbFiltroTipo.getValue();

        listaTabla.clear();
        int total = 0;
        int conDescuento = 0;

        for (ServicioContratado s : todosLosServicios) {
            boolean coincideTipo = "Todos".equals(tipoFiltro) || obtenerTipo(s).equals(tipoFiltro);
            boolean coincideTexto = busqueda.isEmpty()
                    || s.getCodigo().toLowerCase().contains(busqueda)
                    || s.getNombreServicio().toLowerCase().contains(busqueda)
                    || s.getSocio().getNombreCompleto().toLowerCase().contains(busqueda)
                    || s.getSocio().getRut().toLowerCase().contains(busqueda);

            if (coincideTipo && coincideTexto) {
                listaTabla.add(s);
                total += repository.calcularCostoFinal(s, todosLosServicios);
                if (repository.aplicaDescuento(s, todosLosServicios)) {
                    conDescuento++;
                }
            }
        }

        tblServicios.refresh();
        lblResumen.setText("Servicios: " + listaTabla.size()
                + "  |  Con descuento R4 (10%): " + conDescuento
                + "  |  Total: $" + total);
    }

    @FXML
    private void onBuscarSocio() {
        String rut = txtRut.getText().trim();
        if (rut.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Ingresa un RUT para buscar.");
            return;
        }
        try {
            Socio socio = repository.buscarSocioPorRut(rut);
            if (socio != null) {
                txtNombreSocio.setText(socio.getNombreCompleto());
                txtTelefono.setText(socio.getTelefono());
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Socio nuevo", "RUT no registrado. Ingresa los datos para crearlo.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombreServicio.getText().trim();
            String horario = txtHorario.getText().trim();
            String rut = txtRut.getText().trim();
            String nombreSocio = txtNombreSocio.getText().trim();
            String telefono = txtTelefono.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty() || horario.isEmpty()
                    || rut.isEmpty() || nombreSocio.isEmpty() || telefono.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos vacíos", "Completa todos los campos obligatorios.");
                return;
            }

            int semanas = Integer.parseInt(txtSemanas.getText().trim());
            if (semanas <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "Las semanas deben ser mayores a 0.");
                return;
            }

            Socio socio = new Socio(rut, nombreSocio, telefono);
            ServicioContratado servicio = crearServicio(codigo, nombre, semanas, horario, socio);
            servicio.setEstado(cmbEstado.getValue());

            if (editando) {
                repository.actualizarServicio(servicio);
            } else {
                repository.registrarServicio(servicio);
            }

            onLimpiar();
            cargarDatos();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de número", "Revisa que los campos numéricos sean enteros válidos.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        ServicioContratado s = tblServicios.getSelectionModel().getSelectedItem();
        if (s == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un servicio de la tabla.");
            return;
        }

        editando = true;
        txtCodigo.setText(s.getCodigo());
        txtCodigo.setDisable(true);
        txtNombreServicio.setText(s.getNombreServicio());
        txtSemanas.setText(String.valueOf(s.getDuracionSemanas()));
        txtHorario.setText(s.getHorarioPreferente());
        cmbEstado.setValue(s.getEstado());

        txtRut.setText(s.getSocio().getRut());
        txtNombreSocio.setText(s.getSocio().getNombreCompleto());
        txtTelefono.setText(s.getSocio().getTelefono());

        if (s instanceof ClaseGrupal) {
            ClaseGrupal cg = (ClaseGrupal) s;
            cmbTipo.setValue("Clase Grupal");
            mostrarCamposTipo("Clase Grupal");
            txtCupo.setText(String.valueOf(cg.getCupo()));
            txtDisciplina.setText(cg.getDisciplina());
        } else if (s instanceof EntrenamientoPersonal) {
            EntrenamientoPersonal ep = (EntrenamientoPersonal) s;
            cmbTipo.setValue("Entrenamiento Personal");
            mostrarCamposTipo("Entrenamiento Personal");
            txtSesiones.setText(String.valueOf(ep.getSesionPorSemana()));
            cmbNivel.setValue(ep.getNivel());
        } else if (s instanceof EvaluacionNutricional) {
            EvaluacionNutricional en = (EvaluacionNutricional) s;
            cmbTipo.setValue("Evaluación Nutricional");
            mostrarCamposTipo("Evaluación Nutricional");
            txtControles.setText(String.valueOf(en.getCantidadControles()));
            txtTipoPlan.setText(en.getTipoPlan());
        }
        cmbTipo.setDisable(true);
    }

    @FXML
    private void onEliminar() {
        ServicioContratado s = tblServicios.getSelectionModel().getSelectedItem();
        if (s == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un servicio para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el servicio " + s.getCodigo() + "?");
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminarServicio(s.getCodigo());
                onLimpiar();
                cargarDatos();
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onReprogramar() {
        ServicioContratado s = tblServicios.getSelectionModel().getSelectedItem();
        if (s == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un servicio para reprogramar.");
            return;
        }
        if (!(s instanceof Reprogramable)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Aviso", "Este servicio no permite reprogramación.");
            return;
        }

        TextInputDialog dialogo = new TextInputDialog(s.getHorarioPreferente());
        dialogo.setTitle("Reprogramar");
        dialogo.setHeaderText(null);
        dialogo.setContentText("Nuevo horario:");

        String nuevoHorario = dialogo.showAndWait().orElse("").trim();
        if (!nuevoHorario.isEmpty()) {
            try {
                repository.reprogramarServicio(s.getCodigo(), nuevoHorario);
                cargarDatos();
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiar() {
        editando = false;
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cmbTipo.setDisable(false);
        cmbTipo.setValue("Clase Grupal");
        mostrarCamposTipo("Clase Grupal");

        txtNombreServicio.clear();
        txtSemanas.clear();
        txtHorario.clear();
        cmbEstado.setValue("Activo");

        txtRut.clear();
        txtNombreSocio.clear();
        txtTelefono.clear();

        txtCupo.clear();
        txtDisciplina.clear();
        txtSesiones.clear();
        cmbNivel.setValue("Básico");
        txtControles.clear();
        txtTipoPlan.clear();
    }

    private ServicioContratado crearServicio(String codigo, String nombre, int semanas, String horario, Socio socio) {
        String tipo = cmbTipo.getValue();

        if ("Clase Grupal".equals(tipo)) {
            int cupo = Integer.parseInt(txtCupo.getText().trim());
            String disciplina = txtDisciplina.getText().trim();
            if (cupo <= 0 || disciplina.isEmpty()) {
                throw new IllegalArgumentException("Completa cupo y disciplina.");
            }
            return new ClaseGrupal(codigo, nombre, semanas, horario, socio, cupo, disciplina);
        } else if ("Entrenamiento Personal".equals(tipo)) {
            int sesiones = Integer.parseInt(txtSesiones.getText().trim());
            String nivel = cmbNivel.getValue();
            if (sesiones <= 0 || nivel == null) {
                throw new IllegalArgumentException("Completa sesiones y nivel.");
            }
            return new EntrenamientoPersonal(codigo, nombre, semanas, horario, socio, sesiones, nivel);
        } else {
            int controles = Integer.parseInt(txtControles.getText().trim());
            String plan = txtTipoPlan.getText().trim();
            if (controles <= 0 || plan.isEmpty()) {
                throw new IllegalArgumentException("Completa controles y tipo de plan.");
            }
            return new EvaluacionNutricional(codigo, nombre, semanas, horario, socio, controles, plan);
        }
    }

    private void mostrarCamposTipo(String tipo) {
        boolean esGrupal = "Clase Grupal".equals(tipo);
        boolean esPersonal = "Entrenamiento Personal".equals(tipo);
        boolean esNutricion = "Evaluación Nutricional".equals(tipo);

        boxClaseGrupal.setVisible(esGrupal);
        boxClaseGrupal.setManaged(esGrupal);

        boxEntrenamiento.setVisible(esPersonal);
        boxEntrenamiento.setManaged(esPersonal);

        boxNutricion.setVisible(esNutricion);
        boxNutricion.setManaged(esNutricion);
    }

    private String obtenerTipo(ServicioContratado s) {
        if (s instanceof ClaseGrupal) {
            return "Clase Grupal";
        } else if (s instanceof EntrenamientoPersonal) {
            return "Entrenamiento Personal";
        }
        return "Evaluación Nutricional";
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}