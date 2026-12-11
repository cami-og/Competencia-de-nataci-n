/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

/**
 *
 * @author camila og
 * Clase auxiliar
 * Vincula a un nadador con su carril, su tiempo base en el evento,
 * su tiempo cronometrado en competencia y su estado de descalificacion (DQ).
 */
public class RegistroTiempo {
    // Atributos privados
    private Atleta atleta;
    private double tiempoBase;         // S4: Tiempo base real del atleta en esta distancia y estilo (0.0 si no tiene)
    private double tiempoS;            // Tiempo cronometrado en competencia (segundos)
    private int carril;                // Numero visual de carril (1 a 10)
    private boolean descalificado;     // Bandera de descalificacion oficial (DQ)
    private double recordDelEvento;    // Record mundial del evento para calcular el limite minimo humano
    private double tiempoMaximoEvento; // S4: Limite maximo logico segun la distancia (toma en cuenta pruebas largas)

    // Arreglo unidimensional de datos primitivos de respaldo (records base de 50m)
    private double[] recordsMundialesRespaldo = {20.91, 23.55, 25.95, 22.27};

    // Constructor actualizado en Sprint 4: recibe record, tiempo maximo por distancia y tiempo base del evento
    public RegistroTiempo(Atleta atleta, int carril, double recordDelEvento, double tiempoMaximoEvento, double tiempoBase) {
        this.atleta = atleta;
        this.carril = carril;
        this.tiempoS = 0.0; // inicializamos en 0.0 (pendiente de cronometrar)
        this.descalificado = false;
        this.recordDelEvento = (recordDelEvento > 0) ? recordDelEvento : recordsMundialesRespaldo[0];
        this.tiempoMaximoEvento = (tiempoMaximoEvento > this.recordDelEvento) ? tiempoMaximoEvento : 3600.0;
        this.tiempoBase = (Double.isFinite(tiempoBase) && tiempoBase > 0) ? (Math.round(tiempoBase * 100.0) / 100.0) : 0.0;
    }

    // Metodo para validar el tiempo segun los requerimientos del sistema:
    // Rechaza tiempos negativos, menores a 1 segundo debajo del record mundial o mayores al limite de la distancia
    public boolean validarTiempo(double tiempo) {
        // Verifica que sea un numero decimal finito y mayor a 0
        if (!Double.isFinite(tiempo) || tiempo <= 0) {
            return false;
        }
        
        // Calculamos el limite biologico humano restando 1 segundo al record mundial del evento
        double recordReferencia = (recordDelEvento > 0) ? recordDelEvento : recordsMundialesRespaldo[0];
        double limiteHumano = Math.max(1.0, recordReferencia - 1.0);
        
        // Verificamos que el tiempo este dentro del rango permitido para esta prueba (corta o larga)
        return tiempo >= limiteHumano && tiempo <= tiempoMaximoEvento;
    }

    // Setter con validacion incluida y redondeo a centesimas (2 decimales, estandar en natacion)
    // Retorna true si el tiempo fue aceptado o false si fue rechazado
    public boolean setTiempoS(double tiempo) {
        if (!Double.isFinite(tiempo)) {
            return false;
        }
        double tiempoRedondeado = Math.round(tiempo * 100.0) / 100.0;
        if (validarTiempo(tiempoRedondeado)) {
            this.tiempoS = tiempoRedondeado;
            this.descalificado = false; // Si se captura un tiempo valido, ya no esta en DQ
            return true;
        }
        return false;
    }

    // SPRINT 4: Convierte el tiempo a milisegundos enteros para evitar errores de punto flotante al comparar empates
    public long getTiempoEnMilisegundos() {
        return Math.round(this.tiempoS * 1000.0);
    }

    // SPRINT 4: Al marcar descalificado (DQ), limpiamos permanentemente cualquier tiempo capturado previamente
    public void setDescalificado(boolean desc) {
        this.descalificado = desc;
        if (desc) {
            this.tiempoS = 0.0;
        }
    }

    // Getters y setters
    public double getTiempoS() {
        return tiempoS;
    }

    public double getTiempoBase() {
        return tiempoBase;
    }

    public void setTiempoBase(double tiempoBase) {
        if (Double.isFinite(tiempoBase) && tiempoBase > 0) {
            this.tiempoBase = Math.round(tiempoBase * 100.0) / 100.0;
        } else {
            this.tiempoBase = 0.0;
        }
    }
    
    public Atleta getAtleta() {
        return atleta;
    }
    
    public int getCarril() {
        return carril;
    }
    
    public boolean isDescalificado() {
        return descalificado;
    }

    public double getRecordDelEvento() {
        return recordDelEvento;
    }

    public double getTiempoMaximoEvento() {
        return tiempoMaximoEvento;
    }
}