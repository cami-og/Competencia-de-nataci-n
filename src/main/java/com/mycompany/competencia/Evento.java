/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.competencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
/**
 *
 * @author camila og
 * Agrupa los heats por distancia, estilo y rama (sexo).
 * Genera resultados de la matriz, controla el podio oficial, empates (Swim-Off) y exclusiones DQ.
 */
public class Evento {
    // Atributos privados
    private String distancia;
    private String estilo;
    private char sexoPermitido;
    private Heat[] listaHeats; // Arreglo unidimensional de objetos tipo Heat
    private int carrilesPorHeat;
    private boolean premiado;        // Bandera para no sumar medallas dobles
    private boolean empatePendiente; // S4: Bandera que pausa la premiacion si hay empate en Top 3 (Swim-Off)
    private double recordMundial;    // Record mundial leido desde el archivo records_mundiales.txt
    private double tiempoMaximo;     // S4: Tiempo maximo permitido acorde a la distancia de la prueba

    // Guarda el texto con el resultado del podio, alertas de empate y lista de descalificados (DQ)
    private String ultimoReportePodio;
    // Guarda a los 3 atletas que recibieron medalla por si se modifica un tiempo y hay que recalcular
    private Atleta[] ultimosGanadoresMedalla;
    
    // Constructor
    public Evento(String distancia, String estilo, char sexoPermitido, int cantidadHeats, int carrilesPorHeat) {
        this.distancia = distancia;
        this.estilo = estilo;
        this.sexoPermitido = sexoPermitido;
        this.carrilesPorHeat = carrilesPorHeat;
        this.premiado = false;
        this.empatePendiente = false;
        this.ultimoReportePodio = "";
        this.ultimosGanadoresMedalla = new Atleta[3];
        
        // Buscamos el record mundial de este evento en nuestro archivo .txt y calculamos el maximo segun distancia
        this.recordMundial = buscarRecordEnArchivo(distancia, estilo, sexoPermitido);
        this.tiempoMaximo = obtenerTiempoMaximoPorDistancia(distancia);

        // Inicializacion del arreglo heats
        this.listaHeats = new Heat[cantidadHeats];

        // Ciclo for para instanciar cada heat dentro del arreglo pasandole recordMundial y tiempoMaximo
        for (int i = 0; i < cantidadHeats; i++) {
            listaHeats[i] = new Heat(i + 1, carrilesPorHeat, this.recordMundial, this.tiempoMaximo);
        }
    }

    // ==================== METODOS ESTATICOS DE REGLAS Y SIEMBRA ====================

    // SPRINT 4: Valida que la combinacion de distancia y estilo sea reglamentaria (400m, 800m y 1500m solo en Crol)
    public static boolean esCombinacionValida(String distancia, String estilo) {
        if (distancia == null || estilo == null) {
            return false;
        }
        String d = distancia.trim().toLowerCase();
        String e = estilo.trim();
        if (d.equals("400m") || d.equals("800m") || d.equals("1500m")) {
            return e.equalsIgnoreCase("Crol");
        }
        if (d.equals("50m") || d.equals("100m") || d.equals("200m")) {
            return e.equalsIgnoreCase("Crol") || e.equalsIgnoreCase("Dorso")
                    || e.equalsIgnoreCase("Pecho") || e.equalsIgnoreCase("Mariposa");
        }
        return false;
    }

    // SPRINT 4: Tiempo maximo realista adaptado a pruebas cortas y pruebas de fondo (largas)
    public static double obtenerTiempoMaximoPorDistancia(String distancia) {
        if (distancia == null) {
            return 3600.0;
        }
        switch (distancia.trim().toLowerCase()) {
            case "50m":   return 300.0;  // Hasta 5 minutos
            case "100m":  return 600.0;  // Hasta 10 minutos
            case "200m":  return 1200.0; // Hasta 20 minutos
            case "400m":  return 2400.0; // Hasta 40 minutos
            case "800m":  return 4500.0; // Hasta 1 hora 15 minutos
            case "1500m": return 7200.0; // Hasta 2 horas para nadadores recreativos en fondo
            default:      return 3600.0;
        }
    }

    // Record de respaldo coherente por distancia si llegara a fallar la lectura del archivo .txt
    private static double obtenerRecordRespaldoPorDistancia(String distBuscada) {
        if (distBuscada == null) {
            return 20.91;
        }
        switch (distBuscada.trim().toLowerCase()) {
            case "50m":   return 20.91;
            case "100m":  return 46.40;
            case "200m":  return 102.00;
            case "400m":  return 220.07;
            case "800m":  return 452.12;
            case "1500m": return 870.67;
            default:      return 20.91;
        }
    }

    // Calcula el orden de indices para acomodar a los nadadores mas rapidos en los carriles centrales
    // Ejemplo con 6 carriles (indices 0 a 5): 2, 3, 1, 4, 0, 5 (Carriles 3, 4, 2, 5, 1, 6)
    public static int[] generarOrdenCarrilesCentrales(int carrilesPorHeat) {
        int[] orden = new int[carrilesPorHeat];
        int centro = (carrilesPorHeat - 1) / 2;
        orden[0] = centro;
        int paso = 1;
        int idx = 1;

        while (idx < carrilesPorHeat) {
            if (centro + paso < carrilesPorHeat) {
                orden[idx] = centro + paso;
                idx++;
            }
            if (idx < carrilesPorHeat && centro - paso >= 0) {
                orden[idx] = centro - paso;
                idx++;
            }
            paso++;
        }
        return orden;
    }

    // LECTURA DE ARCHIVOS EN JAVA con try-with-resources (cierra el archivo automaticamente)
    // Lee "records_mundiales.txt" (formato: distancia,estilo,sexo,record)
    public static double buscarRecordEnArchivo(String distBuscada, String estBuscado, char sexoBuscado) {
        File archivo = new File("records_mundiales.txt");
        if (!archivo.exists() || !archivo.isFile() || !archivo.canRead()) {
            return obtenerRecordRespaldoPorDistancia(distBuscada);
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            // readLine() lee linea por linea hasta llegar al final del archivo (null)
            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 4) {
                    try {
                        String d = datos[0].trim();
                        String e = datos[1].trim();
                        String sTxt = datos[2].trim();
                        if (sTxt.isEmpty()) continue;
                        char s = sTxt.charAt(0);
                        double rec = Double.parseDouble(datos[3].trim());

                        if (d.equalsIgnoreCase(distBuscada) && e.equalsIgnoreCase(estBuscado) && s == sexoBuscado) {
                            return rec;
                        }
                    } catch (NumberFormatException ignored) {
                        // Si una linea esta danada, continuamos leyendo las demas
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Aviso: Usando record de referencia estandar por distancia.");
        }
        return obtenerRecordRespaldoPorDistancia(distBuscada);
    }

    // ==================== LOGICA DEL EVENTO Y PODIO ====================

    // SPRINT 4: Clave unica del evento incluyendo rama (M/F) para no mezclar historiales entre ramas
    public String getClaveEvento() {
        return distancia + " " + estilo + " (" + sexoPermitido + ")";
    }

    // Si se modifica un tiempo de este evento o se elimina el evento, revierte las medallas entregadas
    public void revertirPremiacion() {
        if (this.premiado) {
            for (int i = 0; i < 3; i++) {
                if (ultimosGanadoresMedalla[i] != null) {
                    ultimosGanadoresMedalla[i].restarMedallaPorLugar(i + 1);
                    ultimosGanadoresMedalla[i] = null;
                }
            }
        }
        this.premiado = false;
        this.empatePendiente = false;
        this.ultimoReportePodio = "";
    }

    // Metodo auxiliar para contar cuantos nadadores hay inscritos en total en este evento
    public int contarCompetidores() {
        int total = 0;
        for (int i = 0; i < listaHeats.length; i++) {
            total = total + listaHeats[i].getOcupados();
        }
        return total;
    }

    // Verifica que todos los heats del evento ya tengan todos sus carriles capturados o en DQ
    public boolean todosLosHeatsFinalizados() {
        if (listaHeats.length == 0) {
            return false;
        }
        for (int i = 0; i < listaHeats.length; i++) {
            if (!listaHeats[i].isFinalizado()) {
                return false;
            }
        }
        return true;
    }

    // Metodo que construye y retorna la matriz bidimensional (filas = heats, columnas = carriles)
    public String[][] genMtRests() {
        int filas = listaHeats.length;
        int columnas = carrilesPorHeat;
        
        // Instanciar matriz bidimensional de Strings
        String[][] matriz = new String[filas][columnas];
        
        // Ciclo for anidado para recorrer cada heat y cada carril
        for (int i = 0; i < filas; i++) {
            RegistroTiempo[] carrilesDelHeat = listaHeats[i].getCarriles();
            for (int j = 0; j < columnas; j++) {
                if (carrilesDelHeat[j] != null) {
                    String nombreAtleta = carrilesDelHeat[j].getAtleta().getNombre();
                    double tiempo = carrilesDelHeat[j].getTiempoS();
                    if (carrilesDelHeat[j].isDescalificado()) {
                        // SPRINT 4: Etiqueta permanente DQ (Disqualified)
                        matriz[i][j] = nombreAtleta + " (DQ)";
                    } else if (tiempo > 0) {
                        matriz[i][j] = nombreAtleta + " (" + String.format(Locale.US, "%.2f", tiempo) + "s)";
                    } else {
                        matriz[i][j] = nombreAtleta + " (Sin tiempo)";
                    }
                } else {
                    matriz[i][j] = "[ Carril Vacío ]";
                }
            }
        }
        return matriz;
    }

    // Calcula y premia automaticamente a los 3 mejores tiempos oficiales del evento (usado por Organizador)
    public Atleta[] obtenerTop3Ev() {
        return evaluarPodio(!this.premiado);
    }

    // SPRINT 4: Reconstruye el texto del podio y las referencias de ganadores al abrir el programa desde CSV
    // sin volver a sumar medallas duplicadas
    public void reconstruirPodioDesdeArchivo() {
        evaluarPodio(false);
    }

    // Metodo interno centralizado que ordena tiempos, detecta empates (Swim-Off), excluye DQ y otorga medallas
    private Atleta[] evaluarPodio(boolean otorgarMedallas) {
        ArrayList<RegistroTiempo> todosLosTiempos = new ArrayList<>();
        ArrayList<RegistroTiempo> descalificados = new ArrayList<>();
        StringBuilder reporte = new StringBuilder();

        // Separamos estrictamente tiempos oficiales validos de nadadores descalificados (DQ)
        for (int i = 0; i < listaHeats.length; i++) {
            RegistroTiempo[] carriles = listaHeats[i].getCarriles();
            for (int j = 0; j < carriles.length; j++) {
                if (carriles[j] != null) {
                    if (carriles[j].isDescalificado()) {
                        descalificados.add(carriles[j]);
                    } else if (carriles[j].getTiempoS() > 0) {
                        todosLosTiempos.add(carriles[j]);
                    }
                }
            }
        }

        // Ordenamiento burbuja (Bubble Sort) por tiempo en milisegundos de menor a mayor
        for (int i = 0; i < todosLosTiempos.size() - 1; i++) {
            for (int j = 0; j < todosLosTiempos.size() - 1 - i; j++) {
                if (todosLosTiempos.get(j).getTiempoEnMilisegundos() > todosLosTiempos.get(j + 1).getTiempoEnMilisegundos()) {
                    RegistroTiempo temp = todosLosTiempos.get(j);
                    todosLosTiempos.set(j, todosLosTiempos.get(j + 1));
                    todosLosTiempos.set(j + 1, temp);
                }
            }
        }

        Atleta[] ganadores = new Atleta[3];

        // Caso 1: Todos los competidores fueron descalificados (DQ)
        if (todosLosTiempos.isEmpty()) {
            this.empatePendiente = false;
            this.premiado = false;
            reporte.append("No existen tiempos oficiales válidos para otorgar medallas en este evento.\n");
            agregarSeccionDescalificados(reporte, descalificados);
            this.ultimoReportePodio = reporte.toString();
            return ganadores;
        }

        // Caso 2: Verificamos si existe empate en 1er, 2do o 3er lugar usando milisegundos exactos
        boolean hayEmpate = detectarEmpatesEnPodio(todosLosTiempos, reporte);
        if (hayEmpate) {
            // SPRINT 4: Si hay empate en puestos de podio, se pausa la entrega de medallas hasta el Swim-Off
            this.empatePendiente = true;
            this.premiado = false;
            for (int i = 0; i < 3; i++) {
                ultimosGanadoresMedalla[i] = null;
            }
            reporte.append("PREMIACIÓN PAUSADA POR EMPATE (SWIM-OFF REQUERIDO).\n");
            reporte.append("El organizador debe actualizar los tiempos de los nadadores empatados en el Módulo Organizador\n");
            reporte.append("para desempatar y generar automaticamente el podio oficial.\n\n");
            reporte.append("--- CLASIFICACIÓN PROVISIONAL (SIN MEDALLAS OTORGADAS) ---\n");
            for (int i = 0; i < todosLosTiempos.size(); i++) {
                RegistroTiempo reg = todosLosTiempos.get(i);
                reporte.append((i + 1)).append(". ")
                       .append(reg.getAtleta().getNombre()).append(" ").append(reg.getAtleta().getApellido())
                       .append(" (").append(reg.getAtleta().getId()).append(") -> ")
                       .append(String.format(Locale.US, "%.2f", reg.getTiempoS())).append("s\n");
            }
            agregarSeccionDescalificados(reporte, descalificados);
            this.ultimoReportePodio = reporte.toString();
            return ganadores;
        }

        // Caso 3: Sin empates en el podio -> generamos Top 3 oficial y premiamos automaticamente
        this.empatePendiente = false;
        String[] etiquetasLugar = {"1° Lugar (ORO - 3 pts)", "2° Lugar (PLATA - 2 pts)", "3° Lugar (BRONCE - 1 pt)"};

        for (int i = 0; i < 3 && i < todosLosTiempos.size(); i++) {
            RegistroTiempo regGanador = todosLosTiempos.get(i);
            ganadores[i] = regGanador.getAtleta();
            
            reporte.append(etiquetasLugar[i]).append(": ")
                   .append(ganadores[i].getNombre()).append(" ").append(ganadores[i].getApellido())
                   .append(" (").append(ganadores[i].getId()).append(")")
                   .append(" -> Tiempo Oficial: ")
                   .append(String.format(Locale.US, "%.2f", regGanador.getTiempoS())).append("s");

            // Comparamos contra el tiempo base real que registro el atleta para este evento
            double tBase = regGanador.getTiempoBase();
            if (tBase > 0) {
                long mejoraMs = Math.round((tBase - regGanador.getTiempoS()) * 1000.0);
                if (mejoraMs > 0) {
                    double mejoraSeg = mejoraMs / 1000.0;
                    reporte.append("  [¡Mejoró su marca base de ")
                           .append(String.format(Locale.US, "%.2f", tBase)).append("s por ")
                           .append(String.format(Locale.US, "%.2f", mejoraSeg)).append("s / ")
                           .append(mejoraMs).append(" ms!]");
                }
            }
            reporte.append("\n");
            
            // Sumamos la medalla solo si corresponde premiar ahora
            if (otorgarMedallas) {
                ganadores[i].incrementarMedallaPorLugar(i + 1); // 1=Oro, 2=Plata, 3=Bronce
                ultimosGanadoresMedalla[i] = ganadores[i];
            } else if (this.premiado) {
                // Si se esta reconstruyendo desde archivo, solo restauramos la referencia sin volver a sumar
                ultimosGanadoresMedalla[i] = ganadores[i];
            }
        }

        if (otorgarMedallas) {
            this.premiado = true;
        }

        // Mostramos a los descalificados (DQ) al final del reporte confirmando su exclusion del podio
        agregarSeccionDescalificados(reporte, descalificados);
        this.ultimoReportePodio = reporte.toString();
        return ganadores;
    }

    // Detecta empates reales (dobles, triples o multiples) en 1er, 2do o 3er lugar comparando en milisegundos
    private boolean detectarEmpatesEnPodio(ArrayList<RegistroTiempo> ordenados, StringBuilder reporte) {
        boolean hayEmpate = false;

        // Empate en 1er lugar (Oro)
        if (ordenados.size() >= 2 && ordenados.get(0).getTiempoEnMilisegundos() == ordenados.get(1).getTiempoEnMilisegundos()) {
            hayEmpate = true;
            long msEmpate = ordenados.get(0).getTiempoEnMilisegundos();
            reporte.append("¡ALERTA DE EMPATE EN 1ER LUGAR (ORO) con ")
                   .append(String.format(Locale.US, "%.2f", ordenados.get(0).getTiempoS())).append("s! Empatados: ");
            reporte.append(listarEmpatadosConMarca(ordenados, msEmpate)).append("\n\n");
        }

        // Empate en 2do lugar (Plata) - solo si no forman parte del empate del 1er lugar
        if (ordenados.size() >= 3
                && ordenados.get(1).getTiempoEnMilisegundos() == ordenados.get(2).getTiempoEnMilisegundos()
                && ordenados.get(1).getTiempoEnMilisegundos() != ordenados.get(0).getTiempoEnMilisegundos()) {
            hayEmpate = true;
            long msEmpate = ordenados.get(1).getTiempoEnMilisegundos();
            reporte.append("¡ALERTA DE EMPATE EN 2DO LUGAR (PLATA) con ")
                   .append(String.format(Locale.US, "%.2f", ordenados.get(1).getTiempoS())).append("s! Empatados: ");
            reporte.append(listarEmpatadosConMarca(ordenados, msEmpate)).append("\n\n");
        }

        // Empate en 3er lugar (Bronce) - solo si no forman parte del empate del 2do lugar
        if (ordenados.size() >= 4
                && ordenados.get(2).getTiempoEnMilisegundos() == ordenados.get(3).getTiempoEnMilisegundos()
                && ordenados.get(2).getTiempoEnMilisegundos() != ordenados.get(1).getTiempoEnMilisegundos()) {
            hayEmpate = true;
            long msEmpate = ordenados.get(2).getTiempoEnMilisegundos();
            reporte.append("¡ALERTA DE EMPATE EN 3ER LUGAR (BRONCE) con ")
                   .append(String.format(Locale.US, "%.2f", ordenados.get(2).getTiempoS())).append("s! Empatados: ");
            reporte.append(listarEmpatadosConMarca(ordenados, msEmpate)).append("\n\n");
        }

        return hayEmpate;
    }

    // Metodo auxiliar para listar los nombres de todos los atletas que empataron en una misma marca
    private String listarEmpatadosConMarca(ArrayList<RegistroTiempo> ordenados, long marcaMs) {
        StringBuilder nombres = new StringBuilder();
        int count = 0;
        for (int i = 0; i < ordenados.size(); i++) {
            if (ordenados.get(i).getTiempoEnMilisegundos() == marcaMs) {
                if (count > 0) {
                    nombres.append(", ");
                }
                Atleta a = ordenados.get(i).getAtleta();
                nombres.append(a.getNombre()).append(" ").append(a.getApellido()).append(" (").append(a.getId()).append(")");
                count++;
            }
        }
        return nombres.toString();
    }

    // Agrega al pie del reporte de podio los nadadores con etiqueta permanente DQ
    private void agregarSeccionDescalificados(StringBuilder reporte, ArrayList<RegistroTiempo> descalificados) {
        if (!descalificados.isEmpty()) {
            reporte.append("\n--- NADADORES DESCALIFICADOS (DQ - EXCLUIDOS DE PREMIACIÓN) ---\n");
            for (int i = 0; i < descalificados.size(); i++) {
                Atleta a = descalificados.get(i).getAtleta();
                reporte.append("• ").append(a.getNombre()).append(" ").append(a.getApellido())
                       .append(" (").append(a.getId()).append(") -> DQ\n");
            }
        }
    }

    // SPRINT 4: Devuelve un texto claro del estado actual del evento para la tabla de Organizador
    public String getEstadoTexto() {
        if (premiado) {
            return "Finalizado (Premiado)";
        } else if (empatePendiente) {
            return "Empate (Swim-Off)";
        } else if (todosLosHeatsFinalizados()) {
            return "Finalizado (Sin podio)";
        }
        return "En curso";
    }

    // Getters y setters
    public String getDistancia() { return distancia; }
    public String getEstilo() { return estilo; }
    public char getSexoPermitido() { return sexoPermitido; }
    public double getRecordMundial() { return recordMundial; }
    public double getTiempoMaximo() { return tiempoMaximo; }
    public Heat[] getListaHeats() { return listaHeats; }
    public int getCarrilesPorHeat() { return carrilesPorHeat; }
    public String getUltimoReportePodio() { return ultimoReportePodio; }
    public boolean isPremiado() { return premiado; }
    public boolean isEmpatePendiente() { return empatePendiente; }

    public void setPremiado(boolean premiado) {
        this.premiado = premiado;
    }

    public void setUltimoGanadorMedalla(int pos, Atleta a) {
        if (pos >= 0 && pos < 3) {
            this.ultimosGanadoresMedalla[pos] = a;
        }
    }
}