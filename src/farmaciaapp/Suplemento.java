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

public class Suplemento extends ProductoFarmaceutico {

    private static final long serialVersionUID = 1L;
    private String objetivo; 

    public Suplemento(String nombre, String dosis, LocalDate fechaVencimiento, String objetivo) {
        super(nombre, dosis, fechaVencimiento);
        this.objetivo = objetivo;
    }

    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }

    @Override
    public String getDetalleExtra() {
        return "Objetivo: " + objetivo;
    }
    
    @Override
    public String getTipoProducto() {
        return "Suplemento";
}
    
    @Override
    public String toString() {
        return "[SUP] " + nombre + " (" + dosis + ") - Vence: " + fechaVencimiento + " - " + objetivo;
    }
}