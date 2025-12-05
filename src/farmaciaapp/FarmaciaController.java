/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package farmaciaapp;

/**
 *
 * @author mabel
 */
//RECUPERATORIO INTEGRADOR
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;


public class FarmaciaController implements Initializable {

    private static final String FILE_PATH = "productos_farmacia.dat";
    
    @FXML private TableView<ProductoFarmaceutico> tvProductos;
    @FXML private TableColumn<ProductoFarmaceutico, String> colNombre;
    @FXML private TableColumn<ProductoFarmaceutico, String> colDosis;
    @FXML private TableColumn<ProductoFarmaceutico, LocalDate> colVencimiento;
    @FXML private TableColumn<ProductoFarmaceutico, String> colTipo;
    @FXML private TableColumn<ProductoFarmaceutico, String> colDetalle;
    
    @FXML private Label lblEstado;
    
    private List<ProductoFarmaceutico> listaProductos;

    private static final String[] OBJETIVOS = {"Vitaminas", "Deportivo", "Proteinas", "Acidos grasos"};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colDosis.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDosis()));
        colVencimiento.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getFechaVencimiento()));
        colTipo.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTipoProducto()));
        colDetalle.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDetalleExtra()));
        
        cargarProductos();
    }
    
    private void cargarProductos() {
        Persistencia.generarArchivoInicial(FILE_PATH);
        
        try {
            listaProductos = Persistencia.leerProductos(FILE_PATH);
            tvProductos.getItems().setAll(listaProductos);
            mostrarMensaje("Productos cargados con exito.", true);
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Carga", 
                "No se pudo cargar el archivo de productos.\nDetalle: " + e.getMessage());
            listaProductos = new ArrayList<>();
            tvProductos.getItems().clear();
        }
    }

    @FXML
    private void agregarProducto() {
        Optional<ProductoFarmaceutico> resultado = mostrarDialogoEdicion(null);
        
        if (resultado.isPresent()) {
            try {
                validarProducto(resultado.get());
                listaProductos.add(resultado.get());
                guardarYActualizar("Producto agregado con exito.");
            } catch (DatoInvalidoException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion Fallida", e.getMessage());
            } catch (IOException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Guardado", "No se pudo guardar la informacion.");
            }
        }
    }

    @FXML
    private void modificarProducto() {
        ProductoFarmaceutico seleccionado = tvProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un producto para modificar.", false);
            return;
        }

        Optional<ProductoFarmaceutico> resultado = mostrarDialogoEdicion(seleccionado);
        
        if (resultado.isPresent()) {
            try {
                validarProducto(resultado.get()); 
                
                int index = listaProductos.indexOf(seleccionado);
                if (index != -1) {
                    listaProductos.set(index, resultado.get()); 
                }
                guardarYActualizar("Producto modificado con exito.");
                
            } catch (DatoInvalidoException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validacion Fallida", e.getMessage());
            } catch (IOException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Guardado", "No se pudo guardar la informacion.");
            }
        }
    }

    @FXML
    private void eliminarProducto() {
        ProductoFarmaceutico seleccionado = tvProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un producto para eliminar.", false);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Seguro que desea eliminar " + seleccionado.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Eliminacion");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            listaProductos.remove(seleccionado);
            try {
                guardarYActualizar("Producto eliminado con exito.");
            } catch (IOException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Guardado", "No se pudo guardar la informacion despues de eliminar.");
            }
        }
    }

    private void validarProducto(ProductoFarmaceutico p) throws DatoInvalidoException {
        if (p.getNombre().trim().isEmpty() || p.getDosis().trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre comercial y la dosis no pueden estar vacios.");
        }
        if (p.getFechaVencimiento() == null) {
             throw new DatoInvalidoException("Debe seleccionar una fecha de vencimiento valida.");
        }
        if (p.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de vencimiento no puede ser anterior a la fecha actual.");
        }
        
    }
    
    private void guardarYActualizar(String mensaje) throws IOException {
        Persistencia.guardarProductos(listaProductos, FILE_PATH);
        tvProductos.getItems().setAll(listaProductos);
        tvProductos.refresh();
        mostrarMensaje(mensaje, true);
    }
    
    private Optional<ProductoFarmaceutico> mostrarDialogoEdicion(ProductoFarmaceutico producto) {

        Dialog<ProductoFarmaceutico> dialog = new Dialog<>();
        dialog.setTitle(producto == null ? "Agregar Producto" : "Modificar Producto");
        
        TextField tfNombre = new TextField(producto != null ? producto.getNombre() : "");
        TextField tfDosis = new TextField(producto != null ? producto.getDosis() : "");
        DatePicker dpVencimiento = new DatePicker(producto != null ? producto.getFechaVencimiento() : null);

        RadioButton rbMedicamento = new RadioButton("Medicamento");
        RadioButton rbSuplemento = new RadioButton("Suplemento");
        ToggleGroup tipoGroup = new ToggleGroup();
        rbMedicamento.setToggleGroup(tipoGroup);
        rbSuplemento.setToggleGroup(tipoGroup);
        
        CheckBox cbReceta = new CheckBox("Requiere Receta Médica");
        ComboBox<String> cbObjetivo = new ComboBox<>();
        
        for (String objetivo : OBJETIVOS) {
            cbObjetivo.getItems().add(objetivo);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nombre Comercial:"), 0, 0); grid.add(tfNombre, 1, 0);
        grid.add(new Label("Dosis:"), 0, 1); grid.add(tfDosis, 1, 1);
        grid.add(new Label("Vencimiento:"), 0, 2); grid.add(dpVencimiento, 1, 2);
        grid.add(new Label("Tipo de Producto:"), 0, 3); 
        grid.add(rbMedicamento, 1, 3); grid.add(rbSuplemento, 2, 3);
        grid.add(cbReceta, 1, 4); 
        grid.add(cbObjetivo, 1, 4); 
        
        cbReceta.setVisible(false);
        cbObjetivo.setVisible(false);
        
        if (producto instanceof Medicamento) {
            rbMedicamento.setSelected(true);
            cbReceta.setSelected(((Medicamento) producto).isRequiereReceta());
            cbReceta.setVisible(true);
        } else if (producto instanceof Suplemento) {
            rbSuplemento.setSelected(true);
            cbObjetivo.getSelectionModel().select(((Suplemento) producto).getObjetivo());
            cbObjetivo.setVisible(true);
        } else {
            rbMedicamento.setSelected(true); 
            cbReceta.setVisible(true);
        }
        //Asegura que la interfaz muestre los campos relevantes para el producto seleccionado. Probado
        tipoGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            boolean isMed = rbMedicamento.equals(newToggle);
            cbReceta.setVisible(isMed);
            cbObjetivo.setVisible(!isMed);
        });

        dialog.getDialogPane().setContent(grid);
        
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String nombre = tfNombre.getText();
                String dosis = tfDosis.getText();
                LocalDate fecha = dpVencimiento.getValue();
                
                if (fecha == null) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Validación de Fecha", 
                          "Debe seleccionar una fecha de vencimiento válida.");
                    return null; 
            }
                
                
                if (rbMedicamento.isSelected()) {
                    return new Medicamento(nombre, dosis, fecha, cbReceta.isSelected());
                } else if (rbSuplemento.isSelected()) {
                    return new Suplemento(nombre, dosis, fecha, cbObjetivo.getSelectionModel().getSelectedItem());
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }
    
    private void mostrarMensaje(String mensaje, boolean exito) {
        lblEstado.setText("Estado: " + mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    private static class Persistencia {
        
        public static List<ProductoFarmaceutico> leerProductos(String filePath) {
            ObjectInputStream ois = null; 
            try {
                ois = new ObjectInputStream(new FileInputStream(filePath));
                @SuppressWarnings("unchecked")
                List<ProductoFarmaceutico> productos = (List<ProductoFarmaceutico>) ois.readObject();
                return productos;
            } catch (FileNotFoundException e) {
                return new ArrayList<>();
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("Error al deserializar productos: " + e.getMessage());
            } finally {
                if (ois != null) {
                    try {
                        ois.close(); 
                    } catch (IOException ex) {
                        System.err.println("Error al cerrar OIS: " + ex.getMessage());
                    }
                }
            }
        }
        
        public static void guardarProductos(List<ProductoFarmaceutico> productos, String filePath) throws IOException {
            ObjectOutputStream oos = null; 
            try {
                oos = new ObjectOutputStream(new FileOutputStream(filePath));
                oos.writeObject(productos);
            } finally {
                if (oos != null) {
                    try {
                        oos.close(); 
                    } catch (IOException ex) {
                        System.err.println("Error al cerrar OOS: " + ex.getMessage());
                    }
                }
            }
        }

        public static void generarArchivoInicial(String filePath) {
            File file = new File(filePath);
            if (!file.exists()) {
                List<ProductoFarmaceutico> productosIniciales = new ArrayList<>();

                productosIniciales.add(new Medicamento("Ibuprofeno 600", "600 mg", LocalDate.now().plusMonths(12), false));
                productosIniciales.add(new Medicamento("Amoxicilina", "500 mg", LocalDate.now().plusMonths(6), true));
                productosIniciales.add(new Suplemento("Proteína", "30 gr", LocalDate.now().plusMonths(24), "Proteinas"));
                productosIniciales.add(new Suplemento("Omega-3", "1000 mg", LocalDate.now().plusYears(1), "Acidos grasos"));
                
                try {
                    guardarProductos(productosIniciales, filePath);
                } catch (IOException e) {
                    System.err.println("Error al crear el archivo inicial de productos: " + e.getMessage());
                }
            }
        }
    }
}