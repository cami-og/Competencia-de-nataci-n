/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

import java.util.ArrayList;      // Para guardar el historial de comparaciones del atleta
import java.util.LinkedHashMap;  // S4: Para guardar los tiempos base reales por cada evento (distancia + estilo)
import java.util.Locale;         // S4: Para asegurar punto decimal en el formato de segundos
import java.util.Map;

/**
 *
 * @author camila og
 * Clase que representa a los competidores
 * subclase de Persona
 */
public class Atleta extends Persona {
    // Atributos private
    private char sexo; // M o F

    // Atributos para desglosar las medallas por lugar y darles peso por puntos:
    // 1er lugar (Oro) = 3 puntos | 2do lugar (Plata) = 2 puntos | 3er lugar (Bronce) = 1 punto
    private int medallasOro;
    private int medallasPlata;
    private int medallasBronce;

    // ==================== NUEVO EN SPRINT 4 ====================
    // Mapa ordenado que almacena el tiempo base real del atleta por cada evento donde se inscribe
    // Ejemplo de clave: "100m Crol (F)" -> valor: 64.50 segundos
    private LinkedHashMap<String, Double> tiemposBasePorEvento;

    // Lista dinamica para guardar el historial de comparaciones (Tiempo Base vs Competencia en ms) y estados DQ
    private ArrayList<String> historialComparaciones;
    // ===========================================================
    
    // Constructor: en Sprint 4 no pide tiempos base al inicio, porque se solicitan al inscribirlo en cada evento
    public Atleta(String id, String nombre, String apellido, char sexo) {
        super(id, nombre, apellido); // llamamos al constructor de la Superclase (Persona)
        this.sexo = (sexo == 'M' || sexo == 'F') ? sexo : 'F';
        this.medallasOro = 0;
        this.medallasPlata = 0;
        this.medallasBronce = 0;
        this.tiemposBasePorEvento = new LinkedHashMap<>();
        this.historialComparaciones = new ArrayList<>();
    }
    
    // getters y setters especificos de Atleta
    public char getSexo() {
        return sexo;
    }

    public void setSexo(char sexo) {
        // validacion para asegurar que solo sea M o F
        if (sexo == 'M' || sexo == 'F') {
            this.sexo = sexo;
        }
    }

    // SPRINT 4: El total de medallas se calcula dinamicamente para evitar desincronizaciones
    public int getMedallasGanadas() {
        return medallasOro + medallasPlata + medallasBronce;
    }

    // Metodo que suma la medalla correspondiente segun el lugar obtenido en el podio (1, 2 o 3)
    public void incrementarMedallaPorLugar(int lugar) {
        if (lugar == 1) {
            this.medallasOro++;
        } else if (lugar == 2) {
            this.medallasPlata++;
        } else if (lugar == 3) {
            this.medallasBronce++;
        }
    }

    // Metodo para restar una medalla si un evento premiado se modifica o se elimina (evita medallas fantasma)
    public void restarMedallaPorLugar(int lugar) {
        if (lugar == 1 && this.medallasOro > 0) {
            this.medallasOro--;
        } else if (lugar == 2 && this.medallasPlata > 0) {
            this.medallasPlata--;
        } else if (lugar == 3 && this.medallasBronce > 0) {
            this.medallasBronce--;
        }
    }

    // Metodo que calcula los puntos totales del medallero ponderado:
    // Oro vale 3 puntos, Plata vale 2 puntos y Bronce vale 1 punto
    public int getPuntosMedallas() {
        return (medallasOro * 3) + (medallasPlata * 2) + (medallasBronce * 1);
    }

    // ==================== NUEVO EN SPRINT 4: TIEMPOS BASE POR EVENTO ====================
    // Guarda o actualiza el tiempo base real capturado al inscribir al atleta en un evento especifico
    public void setTiempoBaseEvento(String claveEvento, double tiempoBase) {
        if (claveEvento == null || claveEvento.trim().isEmpty()) {
            return;
        }
        if (Double.isFinite(tiempoBase) && tiempoBase > 0) {
            double redondeado = Math.round(tiempoBase * 100.0) / 100.0;
            this.tiemposBasePorEvento.put(claveEvento.trim(), redondeado);
        } else {
            this.tiemposBasePorEvento.remove(claveEvento.trim());
        }
    }

    // Obtiene el tiempo base del atleta para un evento especifico (retorna 0.0 si no tiene marca previa)
    public double getTiempoBaseEvento(String claveEvento) {
        if (claveEvento == null) {
            return 0.0;
        }
        Double valor = this.tiemposBasePorEvento.get(claveEvento.trim());
        return (valor != null) ? valor : 0.0;
    }

    // Elimina el tiempo base guardado de un evento cuando dicho evento es eliminado del torneo
    public void eliminarTiempoBaseEvento(String claveEvento) {
        if (claveEvento != null) {
            this.tiemposBasePorEvento.remove(claveEvento.trim());
        }
    }

    // Arma un texto legible con los tiempos base reales registrados del atleta en sus eventos
    public String mostrarTiemposBase() {
        if (tiemposBasePorEvento.isEmpty()) {
            return "Sin tiempos base registrados";
        }
        StringBuilder info = new StringBuilder();
        int contador = 0;
        for (Map.Entry<String, Double> entrada : tiemposBasePorEvento.entrySet()) {
            if (contador > 0) {
                info.append(" | ");
            }
            info.append(entrada.getKey()).append(": ")
                .append(String.format(Locale.US, "%.2f", entrada.getValue())).append("s");
            contador++;
        }
        return info.toString();
    }

    // Compara el tiempo base real del evento contra el tiempo cronometrado en competencia
    // Calcula la diferencia exacta en segundos y en milisegundos (1 segundo = 1000 milisegundos)
    // Si el evento ya existia en su historial (por correccion de tiempo), lo actualiza sin duplicarlo
    public String registrarComparacionTiempo(String claveEvento, double tiempoBaseEvento, double tiempoCompetencia) {
        String resultadoComparacion;

        if (tiempoBaseEvento > 0) {
            double diferenciaSegundos = tiempoBaseEvento - tiempoCompetencia;
            // Multiplicamos por 1000 y redondeamos con Math.round para obtener los milisegundos exactos
            long diferenciaMilisegundos = Math.round(diferenciaSegundos * 1000.0);

            if (diferenciaMilisegundos > 0) {
                resultadoComparacion = claveEvento + " -> Tiempo Base: " + String.format(Locale.US, "%.2f", tiempoBaseEvento)
                        + "s | Competencia: " + String.format(Locale.US, "%.2f", tiempoCompetencia)
                        + "s | ¡Mejoró por " + String.format(Locale.US, "%.2f", diferenciaSegundos)
                        + "s (" + diferenciaMilisegundos + " ms)!";
            } else if (diferenciaMilisegundos < 0) {
                resultadoComparacion = claveEvento + " -> Tiempo Base: " + String.format(Locale.US, "%.2f", tiempoBaseEvento)
                        + "s | Competencia: " + String.format(Locale.US, "%.2f", tiempoCompetencia)
                        + "s | Subió +" + String.format(Locale.US, "%.2f", Math.abs(diferenciaSegundos))
                        + "s (" + Math.abs(diferenciaMilisegundos) + " ms sobre su tiempo base)";
            } else {
                resultadoComparacion = claveEvento + " -> Tiempo Base: " + String.format(Locale.US, "%.2f", tiempoBaseEvento)
                        + "s | Competencia: " + String.format(Locale.US, "%.2f", tiempoCompetencia)
                        + "s | Igualó su marca exacta (0 ms)";
            }
        } else {
            resultadoComparacion = claveEvento + " -> Competencia: " + String.format(Locale.US, "%.2f", tiempoCompetencia)
                    + "s (Sin tiempo base registrado para este evento)";
        }

        actualizarOAgregarEnHistorial(claveEvento, resultadoComparacion);
        return resultadoComparacion;
    }

    // SPRINT 4: Registra en el historial individual que el atleta quedo descalificado (DQ) en la prueba
    public void registrarDescalificacionEnHistorial(String claveEvento) {
        String textoDQ = claveEvento + " -> DQ (Descalificado - Excluido de premiación)";
        actualizarOAgregarEnHistorial(claveEvento, textoDQ);
    }

    // Metodo auxiliar privado para reemplazar un registro previo del mismo evento o agregarlo si es nuevo
    private void actualizarOAgregarEnHistorial(String claveEvento, String textoRegistro) {
        String prefijo = claveEvento + " ->";
        for (int i = 0; i < historialComparaciones.size(); i++) {
            if (historialComparaciones.get(i).startsWith(prefijo)) {
                historialComparaciones.set(i, textoRegistro);
                return;
            }
        }
        historialComparaciones.add(textoRegistro);
    }

    // Si borran el evento del torneo, limpia la comparacion de esa prueba especifica (con todo y rama M/F)
    public void eliminarComparacionDeEvento(String claveEvento) {
        String prefijo = claveEvento + " ->";
        for (int i = historialComparaciones.size() - 1; i >= 0; i--) {
            if (historialComparaciones.get(i).startsWith(prefijo)) {
                historialComparaciones.remove(i);
            }
        }
    }
    // ====================================================================================

    // Getters y Setters de medallas desglosadas e historial (usados por la GUI y el archivo CSV)
    public int getMedallasOro() { return medallasOro; }
    public void setMedallasOro(int medallasOro) { this.medallasOro = Math.max(0, medallasOro); }

    public int getMedallasPlata() { return medallasPlata; }
    public void setMedallasPlata(int medallasPlata) { this.medallasPlata = Math.max(0, medallasPlata); }

    public int getMedallasBronce() { return medallasBronce; }
    public void setMedallasBronce(int medallasBronce) { this.medallasBronce = Math.max(0, medallasBronce); }

    // Retorna una copia defensiva para proteger el encapsulamiento de la lista interna
    public ArrayList<String> getHistorialComparaciones() {
        return new ArrayList<>(historialComparaciones);
    }

    // @Override indica que estamos reescribiendo el metodo toString() de Java
    // para que cuando imprimamos un objeto Atleta, muestre sus datos en texto legible
    @Override
    public String toString() {
        return id + " - " + nombre + " " + apellido + " | Sexo: " + sexo + " | Medallas: " + getMedallasGanadas()
                + " (Oro:" + medallasOro + " Plata:" + medallasPlata + " Bronce:" + medallasBronce
                + " | Pts:" + getPuntosMedallas() + ") | Tiempos Base: [ " + mostrarTiemposBase() + " ]";
    }
}