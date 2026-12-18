package com.example.power;

import com.example.power.dao.ServicioDAO;
import com.example.power.dao.ServicioDAOMySql;
import com.example.power.dao.SocioDAOMySql;
import com.example.power.model.ClaseGrupal;
import com.example.power.model.EntrenamientoPersonal;
import com.example.power.model.EvaluacionNutricional;
import com.example.power.model.Reprogramable;
import com.example.power.model.ServicioContratado;
import com.example.power.model.Socio;
import com.example.power.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PowerController {

    private static final String TIPO_CLASE_GRUPAL = "CLASE GRUPAL";
    private static final String TIPO_ENTRENAMIENTO = "ENTRENAMIENTO PERSONAL";
    private static final String TIPO_NUTRICION = "EVALUACION NUTRICIONAL";

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private TextField txtNombreServicio;
    @FXML private Spinner<Integer> spnSemanas;
    @FXML private ComboBox<String> cmbHorario;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private VBox boxClaseGrupal;
    @FXML private Spinner<Integer> spnCupo;
    @FXML private ComboBox<String> cmbDisciplina;
    @FXML private VBox boxEntrenamiento;
    @FXML private Spinner<Integer> spnSesiones;
    @FXML private ComboBox<String> cmbNivel;
    @FXML private VBox boxNutricion;
    @FXML private Spinner<Integer> spnControles;
    @FXML private ComboBox<String> cmbTipoPlan;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private ComboBox<String> cmbNuevoHorario;
    @FXML private Button btnReprogramar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<ServicioContratado> tblServicios;
    @FXML private TableColumn<ServicioContratado, String> colCodigo;
    @FXML private TableColumn<ServicioContratado, String> colTipo;
    @FXML private TableColumn<ServicioContratado, String> colNombre;
    @FXML private TableColumn<ServicioContratado, String> colSemanas;
    @FXML private TableColumn<ServicioContratado, String> colHorario;
    @FXML private TableColumn<ServicioContratado, String> colEstado;
    @FXML private TableColumn<ServicioContratado, String> colRut;
    @FXML private TableColumn<ServicioContratado, String> colSocio;
    @FXML private TableColumn<ServicioContratado, String> colCosto;
    @FXML private Label lblDescuentoInfo;
    @FXML private Label lblEstado;

    private ServicioRepository repository;
    private List<ServicioContratado> cacheServicios = new ArrayList<>();
    private final ObservableList<ServicioContratado> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        ServicioDAO servicioDAO = new ServicioDAOMySql();
        SocioDAOMySql socioDAO = new SocioDAOMySql();
        this.repository = new ServicioRepository(servicioDAO, socioDAO);

        cmbTipoServicio.setItems(FXCollections.observableArrayList(
                TIPO_CLASE_GRUPAL, TIPO_ENTRENAMIENTO, TIPO_NUTRICION
        ));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "TODOS", TIPO_CLASE_GRUPAL, TIPO_ENTRENAMIENTO, TIPO_NUTRICION
        ));
        cmbFiltroTipo.getSelectionModel().select("TODOS");

        ObservableList<String> horarios = FXCollections.observableArrayList("Mañana", "Tarde", "Noche");
        cmbHorario.setItems(horarios);
        cmbNuevoHorario.setItems(FXCollections.observableArrayList("Mañana", "Tarde", "Noche"));

        cmbEstado.setItems(FXCollections.observableArrayList(
                "Solicitado", "Confirmado", "En curso", "Finalizado"
        ));
        cmbEstado.getSelectionModel().select("Solicitado");

        spnSemanas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 52, 4));
        spnCupo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 30, 10));
        spnSesiones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 3));
        spnControles.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 2));

        cmbDisciplina.setItems(FXCollections.observableArrayList("Spinning", "Yoga", "Funcional"));
        cmbNivel.setItems(FXCollections.observableArrayList("Principiante", "Intermedio", "Avanzado"));
        cmbTipoPlan.setItems(FXCollections.observableArrayList("Deportivo", "Reducción de peso", "Mantención"));

        configurarColumnas();
        configurarListeners();
        actualizarPanelSubtipo(null);
        cargarServicios();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCodigo()));

        colTipo.setCellValueFactory(cell ->
                new SimpleStringProperty(obtenerTipoServicio(cell.getValue())));

        colNombre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNombreServicio()));

        colSemanas.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getDuracionSemanas())));

        colHorario.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getHorario()));

        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEstado()));

        colRut.setCellValueFactory(cell -> {
            Socio socio = cell.getValue().getSocio();
            String rut = (socio != null) ? socio.getRut() : "";
            return new SimpleStringProperty(rut);
        });

        colSocio.setCellValueFactory(cell -> {
            Socio socio = cell.getValue().getSocio();
            String nombre = (socio != null) ? socio.getNombreCompleto() : "";
            return new SimpleStringProperty(nombre);
        });

        colCosto.setCellValueFactory(cell -> {
            int costoFinal = repository.calcularCostoFinal(cell.getValue(), cacheServicios);
            return new SimpleStringProperty("$" + costoFinal);
        });

        tblServicios.setItems(datosTabla);
    }

    private void configurarListeners() {
        cmbTipoServicio.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelSubtipo(newVal));

        tblServicios.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });

        txtRutSocio.textProperty().addListener((obs, oldVal, newVal) -> actualizarEtiquetaDescuento());
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void actualizarPanelSubtipo(String tipo) {
        boolean esCG = TIPO_CLASE_GRUPAL.equals(tipo);
        boolean esEP = TIPO_ENTRENAMIENTO.equals(tipo);
        boolean esEN = TIPO_NUTRICION.equals(tipo);

        boxClaseGrupal.setVisible(esCG);
        boxClaseGrupal.setManaged(esCG);

        boxEntrenamiento.setVisible(esEP);
        boxEntrenamiento.setManaged(esEP);

        boxNutricion.setVisible(esEN);
        boxNutricion.setManaged(esEN);
    }

    @FXML
    private void onGuardarServicio() {
        try {
            ServicioContratado servicio = construirServicioDesdeFormulario();
            boolean guardado = repository.registrarServicio(servicio);
            if (guardado) {
                setEstado("Servicio guardado correctamente.");
                cargarServicios();
                onLimpiarCampos();
            } else {
                setEstado("No se pudo guardar el servicio.");
            }
        } catch (SQLException | RuntimeException e) {
            mostrarAlerta("Error al guardar", e.getMessage());
            setEstado("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizarServicio() {
        try {
            ServicioContratado servicio = construirServicioDesdeFormulario();
            boolean actualizado = repository.actualizarServicio(servicio);
            if (actualizado) {
                setEstado("Servicio actualizado correctamente.");
                cargarServicios();
            } else {
                setEstado("No se encontró el servicio para actualizar.");
            }
        } catch (SQLException | RuntimeException e) {
            mostrarAlerta("Error al actualizar", e.getMessage());
            setEstado("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarServicio() {
        ServicioContratado seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        String codigo = (seleccionado != null) ? seleccionado.getCodigo() : txtCodigo.getText().trim().toUpperCase();

        if (codigo.isEmpty()) {
            mostrarAlerta("Aviso", "Selecciona un servicio de la tabla o ingresa su código.");
            return;
        }

        try {
            boolean eliminado = repository.eliminarServicio(codigo);
            if (eliminado) {
                setEstado("Servicio eliminado: " + codigo);
                cargarServicios();
                onLimpiarCampos();
            } else {
                setEstado("No se pudo eliminar el servicio " + codigo);
            }
        } catch (RuntimeException e) {
            mostrarAlerta("Error al eliminar", e.getMessage());
            setEstado("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void onReprogramarServicio() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.isEmpty()) {
            ServicioContratado seleccionado = tblServicios.getSelectionModel().getSelectedItem();
            if (seleccionado != null) {
                codigo = seleccionado.getCodigo();
            }
        }

        String nuevoHorario = cmbNuevoHorario.getValue();
        if (codigo.isEmpty() || nuevoHorario == null || nuevoHorario.isEmpty()) {
            mostrarAlerta("Aviso", "Indica el código del servicio y selecciona el nuevo horario.");
            return;
        }

        try {
            boolean reprogramado = repository.reprogramarServicio(codigo, nuevoHorario);
            if (reprogramado) {
                cmbNuevoHorario.getSelectionModel().clearSelection();
                setEstado("Horario actualizado para " + codigo + ".");
                cargarServicios();
            } else {
                setEstado("No se pudo reprogramar el servicio.");
            }
        } catch (RuntimeException e) {
            mostrarAlerta("Reprogramación no permitida", e.getMessage());
            setEstado(e.getMessage());
        }
    }

    @FXML
    private void onRefrescarTabla() {
        cargarServicios();
        setEstado("Tabla actualizada.");
    }

    @FXML
    private void onLimpiarCampos() {
        txtCodigo.clear();
        cmbTipoServicio.getSelectionModel().clearSelection();
        txtNombreServicio.clear();
        spnSemanas.getValueFactory().setValue(4);
        cmbHorario.getSelectionModel().clearSelection();
        cmbEstado.getSelectionModel().select("Solicitado");

        spnCupo.getValueFactory().setValue(10);
        cmbDisciplina.getSelectionModel().clearSelection();

        spnSesiones.getValueFactory().setValue(3);
        cmbNivel.getSelectionModel().clearSelection();

        spnControles.getValueFactory().setValue(2);
        cmbTipoPlan.getSelectionModel().clearSelection();

        txtRutSocio.clear();
        txtNombreSocio.clear();
        txtTelefonoSocio.clear();

        cmbNuevoHorario.getSelectionModel().clearSelection();
        cmbNuevoHorario.setDisable(false);
        btnReprogramar.setDisable(false);

        tblServicios.getSelectionModel().clearSelection();
        actualizarPanelSubtipo(null);
        setEstado("Campos limpios.");
    }

    private void cargarServicios() {
        List<ServicioContratado> lista = repository.listarServicios();
        cacheServicios = (lista != null) ? lista : new ArrayList<>();
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String textoBusqueda = (txtBuscar.getText() != null)
                ? txtBuscar.getText().trim().toLowerCase()
                : "";
        String tipoFiltro = cmbFiltroTipo.getValue();

        List<ServicioContratado> filtrados = new ArrayList<>();
        for (ServicioContratado s : cacheServicios) {
            String tipoActual = obtenerTipoServicio(s);

            if (tipoFiltro != null && !tipoFiltro.equals("TODOS") && !tipoActual.equalsIgnoreCase(tipoFiltro)) {
                continue;
            }

            if (!textoBusqueda.isEmpty()) {
                String codigo = (s.getCodigo() != null) ? s.getCodigo().toLowerCase() : "";
                String rut = (s.getSocio() != null && s.getSocio().getRut() != null)
                        ? s.getSocio().getRut().toLowerCase()
                        : "";
                String nombre = (s.getSocio() != null && s.getSocio().getNombreCompleto() != null)
                        ? s.getSocio().getNombreCompleto().toLowerCase()
                        : "";

                if (!codigo.contains(textoBusqueda)
                        && !rut.contains(textoBusqueda)
                        && !nombre.contains(textoBusqueda)) {
                    continue;
                }
            }

            filtrados.add(s);
        }

        datosTabla.setAll(filtrados);
        actualizarEtiquetaDescuento();
    }

    private void actualizarEtiquetaDescuento() {
        String rutActual = txtRutSocio.getText().trim();
        if (rutActual.isEmpty()) {
            lblDescuentoInfo.setText("Descuento 3+ servicios: 10%");
            return;
        }

        int contador = 0;
        for (ServicioContratado s : cacheServicios) {
            if (s.getSocio() != null && s.getSocio().getRut() != null
                    && s.getSocio().getRut().equalsIgnoreCase(rutActual)) {
                contador++;
            }
        }

        if (contador >= 3) {
            lblDescuentoInfo.setText("Socio con " + contador + " servicios: 10% DCTO activo");
        } else {
            lblDescuentoInfo.setText("Socio con " + contador + " servicio(s) (faltan " + (3 - contador) + " para 10%)");
        }
    }

    private void cargarEnFormulario(ServicioContratado s) {
        txtCodigo.setText(s.getCodigo());
        cmbTipoServicio.setValue(obtenerTipoServicio(s));
        txtNombreServicio.setText(s.getNombreServicio());
        spnSemanas.getValueFactory().setValue(s.getDuracionSemanas());
        cmbHorario.setValue(normalizarOpcion(cmbHorario, s.getHorarioPreferente()));
        cmbEstado.setValue(normalizarOpcion(cmbEstado, s.getEstado()));

        if (s instanceof ClaseGrupal cg) {
            spnCupo.getValueFactory().setValue(cg.getCupo());
            cmbDisciplina.setValue(normalizarOpcion(cmbDisciplina, cg.getDisciplina()));
        } else if (s instanceof EntrenamientoPersonal ep) {
            spnSesiones.getValueFactory().setValue(ep.getSesionPorSemana());
            cmbNivel.setValue(normalizarOpcion(cmbNivel, ep.getNivel()));
        } else if (s instanceof EvaluacionNutricional en) {
            spnControles.getValueFactory().setValue(en.getCantidadControles());
            cmbTipoPlan.setValue(normalizarOpcion(cmbTipoPlan, en.getTipoPlan()));
        }

        if (s.getSocio() != null) {
            txtRutSocio.setText(s.getSocio().getRut());
            txtNombreSocio.setText(s.getSocio().getNombreCompleto());
            txtTelefonoSocio.setText(s.getSocio().getTelefono());
        }

        boolean esReprogramable = s instanceof Reprogramable;
        cmbNuevoHorario.setDisable(!esReprogramable);
        btnReprogramar.setDisable(!esReprogramable);
        actualizarEtiquetaDescuento();
    }

    private ServicioContratado construirServicioDesdeFormulario() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String tipo = cmbTipoServicio.getValue();
        String nombreServicio = txtNombreServicio.getText().trim();
        String horario = cmbHorario.getValue();
        String estado = cmbEstado.getValue();
        String rut = txtRutSocio.getText().trim();
        String nombreSocio = txtNombreSocio.getText().trim();
        String telefono = txtTelefonoSocio.getText().trim();

        if (codigo.isEmpty() || tipo == null || tipo.isEmpty() || nombreServicio.isEmpty()
                || horario == null || horario.isEmpty() || rut.isEmpty() || nombreSocio.isEmpty()) {
            throw new IllegalArgumentException("Completa código, tipo, nombre del servicio, horario, RUT y nombre del socio.");
        }

        int semanas = leerEnteroSpinner(spnSemanas, "Las semanas");
        Socio socio = new Socio(rut, nombreSocio, telefono);

        ServicioContratado servicio = crearServicio(tipo, codigo, nombreServicio, semanas, horario, socio);
        if (estado != null && !estado.isEmpty()) {
            servicio.setEstado(estado);
        }
        return servicio;
    }

    private ServicioContratado crearServicio(String tipo, String codigo, String nombreServicio,
                                             int semanas, String horario, Socio socio) {
        if (TIPO_CLASE_GRUPAL.equals(tipo)) {
            if (!codigo.startsWith("CG-")) {
                throw new IllegalArgumentException("Para Clase Grupal el código debe comenzar con CG- (ej: CG-0001).");
            }
            int cupo = leerEnteroSpinner(spnCupo, "El cupo");
            String disciplina = cmbDisciplina.getValue();
            if (disciplina == null || disciplina.isBlank()) {
                throw new IllegalArgumentException("Selecciona una disciplina (Spinning, Yoga o Funcional).");
            }
            return new ClaseGrupal(codigo, nombreServicio, semanas, horario, socio, cupo, disciplina);
        }

        if (TIPO_ENTRENAMIENTO.equals(tipo)) {
            if (!codigo.startsWith("EP-")) {
                throw new IllegalArgumentException("Para Entrenamiento Personal el código debe comenzar con EP- (ej: EP-0001).");
            }
            int sesiones = leerEnteroSpinner(spnSesiones, "Las sesiones por semana");
            String nivel = cmbNivel.getValue();
            if (nivel == null || nivel.isBlank()) {
                throw new IllegalArgumentException("Selecciona un nivel (Principiante, Intermedio o Avanzado).");
            }
            return new EntrenamientoPersonal(codigo, nombreServicio, semanas, horario, socio, sesiones, nivel);
        }

        if (TIPO_NUTRICION.equals(tipo)) {
            if (!codigo.startsWith("EN-")) {
                throw new IllegalArgumentException("Para Evaluación Nutricional el código debe comenzar con EN- (ej: EN-0001).");
            }
            int controles = leerEnteroSpinner(spnControles, "La cantidad de controles");
            String tipoPlan = cmbTipoPlan.getValue();
            if (tipoPlan == null || tipoPlan.isBlank()) {
                throw new IllegalArgumentException("Selecciona un tipo de plan (Deportivo, Reducción de peso o Mantención).");
            }
            return new EvaluacionNutricional(codigo, nombreServicio, semanas, horario, socio, controles, tipoPlan);
        }

        throw new IllegalArgumentException("Tipo de servicio no válido: " + tipo);
    }

    private int leerEnteroSpinner(Spinner<Integer> spinner, String nombreCampo) {
        String texto = spinner.getEditor().getText().trim();
        try {
            int valor = Integer.parseInt(texto);
            spinner.getValueFactory().setValue(valor);
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero válido.");
        }
    }

    private String obtenerTipoServicio(ServicioContratado s) {
        if (s instanceof ClaseGrupal) {
            return TIPO_CLASE_GRUPAL;
        }
        if (s instanceof EntrenamientoPersonal) {
            return TIPO_ENTRENAMIENTO;
        }
        if (s instanceof EvaluacionNutricional) {
            return TIPO_NUTRICION;
        }
        return (s != null && s.getTipo() != null) ? s.getTipo() : "";
    }

    private String normalizarOpcion(ComboBox<String> combo, String valor) {
        if (valor == null) {
            return null;
        }
        for (String item : combo.getItems()) {
            if (item.equalsIgnoreCase(valor.trim())) {
                return item;
            }
        }
        return valor;
    }

    private void setEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}