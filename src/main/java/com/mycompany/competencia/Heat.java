/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

import java.util.ArrayList; // S4: Para devolver la clasificacion ordenada del heat desplazando DQ al final
import java.util.Locale;

/**
 *
 * @author camila og
 * Gestiona una carrera especifica de 2 a 10 participantes
 */
public class Heat {
    // Atributos privados
    private int nHeat;                   // Numero de heat
    private RegistroTiempo[] carriles;   // Arreglo de objetos de tamano fijo (numero de carriles)
    private double[] tiemposEnSegundos;  // Arreglo unidimensional de datos primitivos para guardar los puros tiempos
    private int maxCarriles;             // Maximo de carriles por heat (2 a 10)
    private int ocupados;                // Contador de carriles ocupados
    private boolean finalizado;          // Bandera que indica si todos los carriles ocupados ya tienen tiempo o DQ
    private double recordDelEvento;      // Record mundial que le comunica la clase Evento
    private double tiempoMaximoEvento;   // S4: Tiempo maximo permitido segun la distancia del evento
    
    // Constructor actualizado en Sprint 4 con record y tiempo maximo por distancia
    public Heat(int nHeat, int maxCarriles, double recordDelEvento, double tiempoMaximoEvento) {
        this.nHeat = nHeat;
        this.maxCarriles = maxCarriles;
        this.ocupados = 0;
        this.recordDelEvento = recordDelEvento;
        this.tiempoMaximoEvento = tiempoMaximoEvento;

        // Inicializacion del arreglo de objetos y del arreglo de primitivos con la capacidad maxima (2-10)
        this.carriles = new RegistroTiempo[maxCarriles];
        this.tiemposEnSegundos = new double[maxCarriles];
        this.finalizado = false;
    }
    
    // Metodo para colocar a un nadador en el arreglo junto con su tiempo base real para esta prueba
    public boolean asignarAtleta(Atleta a, int carril, double tiempoBase) {
        // Verificar que el indice de carril sea valido (0 <= carril < tamano del arreglo)
        if (a != null && carril >= 0 && carril < maxCarriles) {
            // Verificar si el carril esta vacio (null)
            if (carriles[carril] == null) {
                // Instanciamos RegistroTiempo sumando +1 al carril para que visualmente sea Carril 1, 2, 3...
                carriles[carril] = new RegistroTiempo(a, carril + 1, recordDelEvento, tiempoMaximoEvento, tiempoBase);
                ocupados++;
                // Al inscribir un nuevo nadador sin tiempo (0.0s), el heat aun no esta finalizado
                this.finalizado = false;
                return true;
            }
        }
        // Retornar false si el carril estaba ocupado o fuera de rango
        return false;
    }

    // ==================== ACTUALIZADO EN SPRINT 4 ====================
    // Captura un tiempo oficial valido o registra la descalificacion (DQ) del carril indicado
    public boolean capturarTiempo(int carril, double tiempo, boolean descalificado) {
        if (carril >= 0 && carril < maxCarriles && carriles[carril] != null) {
            RegistroTiempo reg = carriles[carril];
            
            if (descalificado) {
                // Al descalificar (DQ), limpiamos tanto el objeto RegistroTiempo como el arreglo primitivo
                reg.setDescalificado(true);
                tiemposEnSegundos[carril] = 0.0;
            } else {
                // Intentamos guardar el tiempo validando limite humano minimo y tiempo maximo de la distancia
                if (!reg.setTiempoS(tiempo)) {
                    return false;
                }
                tiemposEnSegundos[carril] = reg.getTiempoS();
            }

            // Revisamos si ya todos los carriles ocupados tienen tiempo o estado DQ para marcar finalizado = true
            int capturados = 0;
            for (int i = 0; i < maxCarriles; i++) {
                if (carriles[i] != null && (carriles[i].getTiempoS() > 0 || carriles[i].isDescalificado())) {
                    capturados++;
                }
            }
            this.finalizado = (capturados == ocupados && ocupados > 0);
            return true;
        }
        return false;
    }

    // SPRINT 4: Devuelve la clasificacion del heat ordenada:
    // 1) Nadadores con tiempo oficial valido de menor a mayor tiempo
    // 2) Nadadores aun sin tiempo capturado
    // 3) Nadadores descalificados (DQ) desplazados siempre a la ultima posicion del heat
    public ArrayList<RegistroTiempo> obtenerClasificacionHeat() {
        ArrayList<RegistroTiempo> conTiempo = new ArrayList<>();
        ArrayList<RegistroTiempo> sinCapturar = new ArrayList<>();
        ArrayList<RegistroTiempo> descalificados = new ArrayList<>();

        for (int i = 0; i < maxCarriles; i++) {
            if (carriles[i] != null) {
                if (carriles[i].isDescalificado()) {
                    descalificados.add(carriles[i]);
                } else if (carriles[i].getTiempoS() > 0) {
                    conTiempo.add(carriles[i]);
                } else {
                    sinCapturar.add(carriles[i]);
                }
            }
        }

        // Ordenamiento burbuja (Bubble Sort) por tiempo en milisegundos de menor a mayor
        for (int i = 0; i < conTiempo.size() - 1; i++) {
            for (int j = 0; j < conTiempo.size() - 1 - i; j++) {
                if (conTiempo.get(j).getTiempoEnMilisegundos() > conTiempo.get(j + 1).getTiempoEnMilisegundos()) {
                    RegistroTiempo temp = conTiempo.get(j);
                    conTiempo.set(j, conTiempo.get(j + 1));
                    conTiempo.set(j + 1, temp);
                }
            }
        }

        // Unimos las tres listas respetando estrictamente a los DQ en las ultimas posiciones
        ArrayList<RegistroTiempo> clasificacion = new ArrayList<>();
        clasificacion.addAll(conTiempo);
        clasificacion.addAll(sinCapturar);
        clasificacion.addAll(descalificados);
        return clasificacion;
    }

    // Metodo para encontrar al ganador oficial del heat (excluye por completo a los descalificados DQ)
    public Atleta obtenerGanador() {
        long tiempoMenorMs = Long.MAX_VALUE;
        Atleta ganador = null;
        
        for (int i = 0; i < maxCarriles; i++) {
            if (carriles[i] != null && !carriles[i].isDescalificado() && carriles[i].getTiempoS() > 0) {
                long tiempoActualMs = carriles[i].getTiempoEnMilisegundos();
                if (tiempoActualMs < tiempoMenorMs) {
                    tiempoMenorMs = tiempoActualMs;
                    ganador = carriles[i].getAtleta();
                }
            }
        }
        return ganador;
    }

    // SPRINT 4: Genera un texto descriptivo del ganador del heat (indicando si hubo empate o si todos fueron DQ)
    public String obtenerResumenGanadorHeat() {
        ArrayList<RegistroTiempo> clasif = obtenerClasificacionHeat();
        ArrayList<RegistroTiempo> validos = new ArrayList<>();
        for (int i = 0; i < clasif.size(); i++) {
            if (!clasif.get(i).isDescalificado() && clasif.get(i).getTiempoS() > 0) {
                validos.add(clasif.get(i));
            }
        }

        if (validos.isEmpty()) {
            return finalizado ? "Sin ganador oficial (Todos DQ)" : "Pendiente";
        }

        long mejorMs = validos.get(0).getTiempoEnMilisegundos();
        StringBuilder sb = new StringBuilder();
        int empatados = 0;
        for (int i = 0; i < validos.size(); i++) {
            if (validos.get(i).getTiempoEnMilisegundos() == mejorMs) {
                if (empatados > 0) {
                    sb.append(" / ");
                }
                Atleta a = validos.get(i).getAtleta();
                sb.append(a.getNombre()).append(" ").append(a.getApellido());
                empatados++;
            }
        }

        String marca = String.format(Locale.US, "%.2f", validos.get(0).getTiempoS()) + "s";
        if (empatados > 1) {
            return "Empate: " + sb.toString() + " (" + marca + ")";
        }
        return sb.toString() + " (" + marca + ")";
    }
    // =================================================================
    
    // Getters y setters
    public boolean isFinalizado() {
        return finalizado;
    }
    
    public void setFinalizado(boolean finalizado) {
        this.finalizado = finalizado;
    }
    
    public int getNHeat() {
        return nHeat;
    }
    
    public int getOcupados() {
        return ocupados;
    }
    
    public int getMaxCarriles() {
        return maxCarriles;
    }

    public double getRecordDelEvento() {
        return recordDelEvento;
    }

    public double getTiempoMaximoEvento() {
        return tiempoMaximoEvento;
    }
    
    // Retorna el arreglo de carriles del heat
    public RegistroTiempo[] getCarriles() {
        return carriles;
    }
    
    // Getter del arreglo primitivo de tiempos
    public double[] getTiemposEnSegundos() {
        return tiemposEnSegundos;
    }
}