/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package farmaciaapp;

/**
 *
 * @author mabel
 */

import java.time.LocalDate;

public class Medicamento extends ProductoFarmaceutico {

    private static final long serialVersionUID = 1L;
    private boolean requiereReceta;

    public Medicamento(String nombre, String dosis, LocalDate fechaVencimiento, boolean requiereReceta) {
        super(nombre, dosis, fechaVencimiento);
        this.requiereReceta = requiereReceta;
    }

    public boolean isRequiereReceta() { return requiereReceta; }
    public void setRequiereReceta(boolean requiereReceta) { this.requiereReceta = requiereReceta; }

    @Override
    public String getDetalleExtra() {
        return requiereReceta ? "Requiere Receta" : "Venta Libre";
    }
    
    @Override
    public String getTipoProducto() {
        return "Medicamento";
    }
    
    @Override
    public String toString() {
        return "[MED] " + nombre + " (" + dosis + ") - Vence: " + fechaVencimiento + " - " + getDetalleExtra();
    }
}