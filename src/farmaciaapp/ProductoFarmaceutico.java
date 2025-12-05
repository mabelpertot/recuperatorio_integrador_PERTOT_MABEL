/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package farmaciaapp;

/**
 *
 * @author mabel
 */

import java.io.Serializable;
import java.time.LocalDate;

public abstract class ProductoFarmaceutico implements Serializable {

    private static final long serialVersionUID = 1L;
    
    protected String nombre;
    protected String dosis;
    protected LocalDate fechaVencimiento;

    public ProductoFarmaceutico(String nombre, String dosis, LocalDate fechaVencimiento) {
        this.nombre = nombre;
        this.dosis = dosis;
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getNombre() { return nombre; }
    public String getDosis() { return dosis; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public abstract String getTipoProducto();
    
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDosis(String dosis) { this.dosis = dosis; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public abstract String getDetalleExtra();
}