/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

/**
 *
 * @author camila og
 * Superclase 
 * Sirve como base para cualquier individuo en el sistema.
 */
public class Persona {
    // Atributos con visibilidad protegida para que la subclase Atleta pueda acceder a ellos
    protected String id;
    protected String nombre;
    protected String apellido;
    
    // Constructor para inicializar los atributos de persona limpiando espacios y comas (para proteger el CSV)
    public Persona(String id, String nombre, String apellido) {
        this.id = limpiarTextoCSV(id);
        this.nombre = limpiarTextoCSV(nombre);
        this.apellido = limpiarTextoCSV(apellido);
    }

    // Metodo auxiliar interno para evitar valores null o comas que rompan el formato CSV
    protected String limpiarTextoCSV(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(',', ' ').trim().replaceAll("\\s+", " ");
    }
    
    // metodo getter id
    public String getId() {
        return id;
    }
    
    // metodo setter id con validacion para no aceptar cadenas vacias o nulas
    public void setId(String id) {
        String limpio = limpiarTextoCSV(id);
        if (!limpio.isEmpty()) {
            this.id = limpio;
        }
    }
    
    // metodo getter nombre
    public String getNombre() {
        return nombre;
    }
    
    // metodo setter nombre con validacion
    public void setNombre(String nombre) {
        String limpio = limpiarTextoCSV(nombre);
        if (!limpio.isEmpty()) {
            this.nombre = limpio;
        }
    }
    
    // metodo getter apellido
    public String getApellido() {
        return apellido;
    }

    // metodo setter apellido con validacion
    public void setApellido(String apellido) {
        String limpio = limpiarTextoCSV(apellido);
        if (!limpio.isEmpty()) {
            this.apellido = limpio;
        }
    }
}