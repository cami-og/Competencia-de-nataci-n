/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.competencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.Normalizer; // S4: Para normalizar acentos y Ñ al generar IDs alfanumericos limpios
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author camila og
 * Modulo central del programa (capa de logica de negocio y persistencia).
 * Administra atletas, eventos, siembra balanceada en carriles centrales,
 * premiacion automatica y archivos .txt / .csv.
 */
public class Competencia {
    // Atributos privados
    private String nombreTorneo;
    private ArrayList<Atleta> listaAtletas;
    private ArrayList<Evento> listaEventos;
    // Contador para generar el numero de registro automatico sin que se repita si borran a alguien
    private int contadorRegistros;

    // Constructor
    public Competencia(String nombreTorneo) {
        this.nombreTorneo = nombreTorneo;
        guardarNombreTorneo(); // Guarda el nombre del torneo en "nombre_torneo.txt"
        this.listaAtletas = new ArrayList<>();
        this.listaEventos = new ArrayList<>();
        this.contadorRegistros = 1; // iniciamos el contador en 1
        inicializarArchivoRecords();
        cargarAtletasCSV(); // 1ro: Carga los atletas desde atletas.csv
        cargarEventosCSV(); // 2do: Carga los eventos, tiempos base, carriles y resultados desde eventos.csv
    }

    // =========================================================================
    // ARCHIVO BASE DE RECORDS MUNDIALES (File y FileWriter con try-with-resources)
    // =========================================================================
    public final void inicializarArchivoRecords() {
        File archivo = new File("records_mundiales.txt");
        if (!archivo.exists()) {
            try (FileWriter writer = new FileWriter(archivo)) {
                // Formato: Distancia,Estilo,Sexo,RecordMundialEnSegundos
                writer.write("50m,Crol,M,20.91\n");
                writer.write("50m,Crol,F,23.61\n");
                writer.write("50m,Dorso,M,23.55\n");
                writer.write("50m,Dorso,F,26.86\n");
                writer.write("50m,Pecho,M,25.95\n");
                writer.write("50m,Pecho,F,29.16\n");
                writer.write("50m,Mariposa,M,22.27\n");
                writer.write("50m,Mariposa,F,24.43\n");
                writer.write("100m,Crol,M,46.40\n");
                writer.write("100m,Crol,F,51.71\n");
                writer.write("100m,Dorso,M,51.60\n");
                writer.write("100m,Dorso,F,57.13\n");
                writer.write("100m,Pecho,M,56.88\n");
                writer.write("100m,Pecho,F,64.13\n");
                writer.write("100m,Mariposa,M,49.45\n");
                writer.write("100m,Mariposa,F,55.18\n");
                writer.write("200m,Crol,M,102.00\n");
                writer.write("200m,Crol,F,112.23\n");
                writer.write("200m,Dorso,M,111.92\n");
                writer.write("200m,Dorso,F,123.14\n");
                writer.write("200m,Pecho,M,125.48\n");
                writer.write("200m,Pecho,F,137.55\n");
                writer.write("200m,Mariposa,M,110.34\n");
                writer.write("200m,Mariposa,F,121.81\n");
                writer.write("400m,Crol,M,220.07\n");
                writer.write("400m,Crol,F,235.38\n");
                writer.write("800m,Crol,M,452.12\n");
                writer.write("800m,Crol,F,484.79\n");
                writer.write("1500m,Crol,M,870.67\n");
                writer.write("1500m,Crol,F,920.48\n");
            } catch (IOException e) {
                System.out.println("Error al crear el archivo de records: " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // METODO MAIN: INICIA LA INTERFAZ GRAFICA (VentanaTorneo)
    // =========================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Revisamos si ya hay un nombre guardado en "nombre_torneo.txt"
            String nombreGuardado = cargarNombreTorneo();

            // 2. Si es la primera vez que se abre, solicitamos el nombre validando minimo 3 caracteres
            while (nombreGuardado == null) {
                String entrada = JOptionPane.showInputDialog(
                        null,
                        "Ingrese el nombre oficial de la competencia (mínimo 3 caracteres):",
                        "Configuración Inicial del Torneo",
                        JOptionPane.QUESTION_MESSAGE
                );
                // Si el usuario presiona Cancelar, asignamos un nombre por defecto
                if (entrada == null) {
                    nombreGuardado = "Torneo UDLAP";
                } else {
                    String limpio = entrada.replace(',', ' ').trim().replaceAll("\\s+", " ");
                    if (limpio.length() < 3) {
                        JOptionPane.showMessageDialog(
                                null,
                                "El nombre de la competencia debe tener al menos 3 caracteres.",
                                "Nombre Inválido",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } else {
                        nombreGuardado = limpio;
                    }
                }
            }

            // 3. Instanciamos la competencia con el nombre recuperado y abrimos la ventana
            Competencia torneo = new Competencia(nombreGuardado);
            VentanaTorneo ventana = new VentanaTorneo(torneo);
            ventana.setVisible(true);
        });
    }

    // =========================================================================
    // METODOS DE ADMINISTRACION DE ATLETAS (CRUD Y VALIDACIONES DE INTEGRIDAD)
    // =========================================================================

    // SPRINT 4: Extrae la inicial normalizada en ASCII (ej. "Ángel" -> 'A', "Ñoño" -> 'N')
    // Asi el ID generado siempre pasa la validacion alfanumerica del buscador
    private char obtenerInicialNormalizada(String texto) {
        String normalizado = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        for (int i = 0; i < normalizado.length(); i++) {
            char c = normalizado.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                return c;
            }
        }
        return 'X';
    }

    // Genera el ID automaticamente: InicialNombre + InicialApellido + Sexo + NumeroRegistro
    // Ejemplo: "Camila", "Olivares", 'F', registro 1 -> "COF01"
    public String generarIdAutomatico(String nombre, String apellido, char sexo) {
        char inicialNom = obtenerInicialNormalizada(nombre);
        char inicialApe = obtenerInicialNormalizada(apellido);

        String idGenerado;
        do {
            String numTexto = (contadorRegistros < 10) ? ("0" + contadorRegistros) : ("" + contadorRegistros);
            contadorRegistros++;
            idGenerado = "" + inicialNom + inicialApe + sexo + numTexto;
        } while (getAtletaById(idGenerado) != null);

        return idGenerado;
    }

    // Verifica si ya existe un atleta con el mismo nombre, apellido y sexo para evitar duplicados al registrar
    public boolean existeAtletaPorNombreYSexo(String nombre, String apellido, char sexo) {
        for (int i = 0; i < listaAtletas.size(); i++) {
            Atleta a = listaAtletas.get(i);
            if (a.getNombre().equalsIgnoreCase(nombre.trim())
                    && a.getApellido().equalsIgnoreCase(apellido.trim())
                    && a.getSexo() == sexo) {
                return true;
            }
        }
        return false;
    }

    // SPRINT 4: Verifica si existe OTRO atleta distinto con ese nombre, apellido y sexo al modificar
    public boolean existeOtroAtletaConNombreYSexo(String idExcluir, String nombre, String apellido, char sexo) {
        for (int i = 0; i < listaAtletas.size(); i++) {
            Atleta a = listaAtletas.get(i);
            if (!a.getId().equalsIgnoreCase(idExcluir)
                    && a.getNombre().equalsIgnoreCase(nombre.trim())
                    && a.getApellido().equalsIgnoreCase(apellido.trim())
                    && a.getSexo() == sexo) {
                return true;
            }
        }
        return false;
    }

    // Verifica si un atleta esta inscrito actualmente en algun evento activo antes de permitir eliminarlo
    public boolean estaAtletaEnAlgunEvento(String id) {
        for (int i = 0; i < listaEventos.size(); i++) {
            Heat[] heats = listaEventos.get(i).getListaHeats();
            for (int h = 0; h < heats.length; h++) {
                RegistroTiempo[] carriles = heats[h].getCarriles();
                for (int c = 0; c < carriles.length; c++) {
                    if (carriles[c] != null && carriles[c].getAtleta().getId().equalsIgnoreCase(id)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // 1. REGISTRO DE ATLETA
    public boolean registrarAtleta(Atleta a) {
        if (a == null || getAtletaById(a.getId()) != null) {
            return false;
        }
        listaAtletas.add(a);
        guardarAtletasCSV();
        return true;
    }

    // BUSCAR UN ATLETA POR SU ID
    public Atleta getAtletaById(String id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < listaAtletas.size(); i++) {
            if (listaAtletas.get(i).getId().equalsIgnoreCase(id.trim())) {
                return listaAtletas.get(i);
            }
        }
        return null;
    }

    // CONTAR CUANTOS ATLETAS HAY DE UN SEXO ESPECIFICO
    public int contarAtletasPorSexo(char sexo) {
        int contador = 0;
        for (int i = 0; i < listaAtletas.size(); i++) {
            if (listaAtletas.get(i).getSexo() == sexo) {
                contador++;
            }
        }
        return contador;
    }

    // SPRINT 4: Devuelve la lista de atletas elegibles de una rama para mostrarlos en el dialogo de inscripcion
    public ArrayList<Atleta> obtenerAtletasPorSexo(char sexo) {
        ArrayList<Atleta> resultado = new ArrayList<>();
        for (int i = 0; i < listaAtletas.size(); i++) {
            if (listaAtletas.get(i).getSexo() == sexo) {
                resultado.add(listaAtletas.get(i));
            }
        }
        return resultado;
    }

    // 2. MODIFICACION DE ATLETA
    public boolean modificarAtleta(String id, String nuevoNombre, String nuevoApellido) {
        Atleta a = getAtletaById(id);
        if (a != null) {
            a.setNombre(nuevoNombre);
            a.setApellido(nuevoApellido);
            guardarAtletasCSV();
            // Si el atleta estaba en algun evento ya finalizado, actualizamos el texto de su nombre en el podio
            for (int i = 0; i < listaEventos.size(); i++) {
                Evento ev = listaEventos.get(i);
                if (ev.todosLosHeatsFinalizados()) {
                    ev.reconstruirPodioDesdeArchivo();
                }
            }
            return true;
        }
        return false;
    }

    // 3. ELIMINACION DE ATLETA
    public boolean eliminarAtleta(String id) {
        for (int i = 0; i < listaAtletas.size(); i++) {
            if (listaAtletas.get(i).getId().equalsIgnoreCase(id)) {
                listaAtletas.remove(i);
                guardarAtletasCSV();
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // METODOS DE GESTION DE EVENTOS, SIEMBRA BALANCEADA Y PREMIACION AUTOMATICA
    // =========================================================================

    // Verifica si ya existe un evento con la misma distancia, estilo y sexo
    public boolean existeEvento(String distancia, String estilo, char sexoPermitido) {
        for (int i = 0; i < listaEventos.size(); i++) {
            Evento ev = listaEventos.get(i);
            if (ev.getDistancia().equalsIgnoreCase(distancia)
                    && ev.getEstilo().equalsIgnoreCase(estilo)
                    && ev.getSexoPermitido() == sexoPermitido) {
                return true;
            }
        }
        return false;
    }

    // SPRINT 4: Crea el evento con los atletas inscritos y sus tiempos base reales para esa prueba,
    // ordena por tiempo base, balancea los heats para evitar series de 1 solo nadador y siembra en carriles centrales
    public boolean configurarYCrearEvento(String distancia, String estilo, char sexoPermitido, int carrilesPorHeat,
                                          ArrayList<Atleta> atletasInscritos, ArrayList<Double> tiemposBaseInscritos) {
        if (!Evento.esCombinacionValida(distancia, estilo)) {
            return false;
        }
        if (existeEvento(distancia, estilo, sexoPermitido)) {
            return false;
        }
        if (carrilesPorHeat < 2 || carrilesPorHeat > 10) {
            return false;
        }
        if (atletasInscritos == null || tiemposBaseInscritos == null
                || atletasInscritos.size() < 2
                || atletasInscritos.size() != tiemposBaseInscritos.size()) {
            return false;
        }

        // Con 2 carriles por heat y cantidad impar de nadadores es matematicamente imposible evitar un heat de 1 nadador
        if (carrilesPorHeat == 2 && atletasInscritos.size() % 2 != 0) {
            return false;
        }

        // Copiamos las listas para ordenarlas juntas sin alterar las originales
        ArrayList<Atleta> aptos = new ArrayList<>();
        ArrayList<Double> marcasBase = new ArrayList<>();
        String claveEvento = distancia + " " + estilo + " (" + sexoPermitido + ")";

        for (int i = 0; i < atletasInscritos.size(); i++) {
            Atleta a = atletasInscritos.get(i);
            double tb = tiemposBaseInscritos.get(i);
            if (a != null && a.getSexo() == sexoPermitido) {
                a.setTiempoBaseEvento(claveEvento, tb);
                aptos.add(a);
                marcasBase.add(tb);
            }
        }

        if (aptos.size() < 2) {
            return false;
        }

        // Ordenamos a los atletas inscritos de menor a mayor segun su tiempo base real en este evento (Bubble Sort)
        // Quienes tienen 0.0 (sin marca previa) se consideran con 999999.0 para ir a carriles laterales
        for (int i = 0; i < aptos.size() - 1; i++) {
            for (int j = 0; j < aptos.size() - 1 - i; j++) {
                double tb1 = marcasBase.get(j);
                double tb2 = marcasBase.get(j + 1);
                double valor1 = (tb1 > 0) ? tb1 : 999999.0;
                double valor2 = (tb2 > 0) ? tb2 : 999999.0;

                if (valor1 > valor2) {
                    Atleta tempA = aptos.get(j);
                    aptos.set(j, aptos.get(j + 1));
                    aptos.set(j + 1, tempA);

                    double tempT = marcasBase.get(j);
                    marcasBase.set(j, marcasBase.get(j + 1));
                    marcasBase.set(j + 1, tempT);
                }
            }
        }

        // Calculamos la cantidad de heats necesarios
        int totalInscritos = aptos.size();
        int cantidadHeats = totalInscritos / carrilesPorHeat;
        if (totalInscritos % carrilesPorHeat != 0) {
            cantidadHeats++;
        }

        // SPRINT 4: Balanceo de heats para garantizar minimo 2 competidores en cada heat
        // Si el ultimo heat quedaria con 1 solo nadador (ej. 7 nadadores en 6 carriles),
        // movemos 1 nadador del penultimo heat al ultimo (quedando 5 y 2)
        int[] nadadoresPorHeat = new int[cantidadHeats];
        int restantes = totalInscritos;
        for (int i = 0; i < cantidadHeats; i++) {
            nadadoresPorHeat[i] = Math.min(carrilesPorHeat, restantes);
            restantes -= nadadoresPorHeat[i];
        }
        if (cantidadHeats >= 2 && nadadoresPorHeat[cantidadHeats - 1] == 1 && carrilesPorHeat >= 3) {
            nadadoresPorHeat[cantidadHeats - 2]--;
            nadadoresPorHeat[cantidadHeats - 1]++;
        }

        // Creamos el evento e inscribimos a los nadadores acomodando a los mas rapidos en los carriles centrales
        Evento nuevoEv = new Evento(distancia, estilo, sexoPermitido, cantidadHeats, carrilesPorHeat);
        Heat[] heats = nuevoEv.getListaHeats();
        int[] ordenCarrilesCentrales = Evento.generarOrdenCarrilesCentrales(carrilesPorHeat);
        int indiceAtleta = 0;

        for (int i = 0; i < heats.length; i++) {
            for (int j = 0; j < nadadoresPorHeat[i] && indiceAtleta < aptos.size(); j++) {
                int carrilCentral = ordenCarrilesCentrales[j];
                heats[i].asignarAtleta(aptos.get(indiceAtleta), carrilCentral, marcasBase.get(indiceAtleta));
                indiceAtleta++;
            }
        }

        // Registramos el evento y guardamos en archivo CSV
        listaEventos.add(nuevoEv);
        guardarEventosCSV();
        return true;
    }

    // SPRINT 4: Automatizacion de la premiacion ejecutada desde la logica del Organizador
    // Se dispara automaticamente cuando se captura el ultimo carril del ultimo heat de un evento
    public String procesarCierreAutomaticoEvento(Evento ev) {
        if (ev == null || !ev.todosLosHeatsFinalizados()) {
            return null;
        }

        ev.obtenerTop3Ev();
        guardarAtletasCSV();
        guardarEventosCSV();

        if (ev.isEmpatePendiente()) {
            return "¡ATENCIÓN - EMPATE EN EL PODIO DE " + ev.getClaveEvento() + "!\n"
                    + "La entrega de medallas quedó en pausa hasta realizar el Swim-Off.\n"
                    + "Actualice el tiempo de los nadadores empatados para desempatar y premiar automáticamente.";
        } else if (ev.isPremiado()) {
            return "¡EVENTO FINALIZADO Y PREMIADO AUTOMÁTICAMENTE!\n"
                    + "Se generó y guardó el podio oficial de " + ev.getClaveEvento() + ":\n\n"
                    + ev.getUltimoReportePodio();
        } else {
            return "El evento " + ev.getClaveEvento() + " finalizó sin tiempos oficiales válidos (todos los nadadores fueron DQ).\n"
                    + "No se otorgaron medallas.";
        }
    }

    // Elimina un evento recibiendo su posicion en la tabla; revierte medallas y limpia solo el historial de su rama
    public boolean eliminarEventoPorIndice(int indice) {
        if (indice >= 0 && indice < listaEventos.size()) {
            Evento eliminado = listaEventos.remove(indice);
            eliminado.revertirPremiacion();
            String claveEvento = eliminado.getClaveEvento();
            char sexoEvento = eliminado.getSexoPermitido();

            // Limpiamos historial y tiempo base unicamente a los atletas de la rama de este evento
            for (int i = 0; i < listaAtletas.size(); i++) {
                Atleta a = listaAtletas.get(i);
                if (a.getSexo() == sexoEvento) {
                    a.eliminarComparacionDeEvento(claveEvento);
                    a.eliminarTiempoBaseEvento(claveEvento);
                }
            }
            guardarAtletasCSV();
            guardarEventosCSV();
            return true;
        }
        return false;
    }

    // ==================== RANKING GLOBAL Y RESUMEN INDIVIDUAL ====================

    // SPRINT 4: Ordena una COPIA de listaAtletas para el medallero sin desordenar el padron del organizador
    // Ponderacion: Oro=3, Plata=2, Bronce=1 | Desempates: 1) Oros, 2) Platas, 3) Bronces, 4) ID
    public ArrayList<Atleta> obtenerRankingOrdenadoPorPuntos() {
        ArrayList<Atleta> ranking = new ArrayList<>(listaAtletas);

        for (int i = 0; i < ranking.size() - 1; i++) {
            for (int j = 0; j < ranking.size() - 1 - i; j++) {
                Atleta a1 = ranking.get(j);
                Atleta a2 = ranking.get(j + 1);
                boolean cambiar = false;

                if (a1.getPuntosMedallas() < a2.getPuntosMedallas()) {
                    cambiar = true;
                } else if (a1.getPuntosMedallas() == a2.getPuntosMedallas()) {
                    if (a1.getMedallasOro() < a2.getMedallasOro()) {
                        cambiar = true;
                    } else if (a1.getMedallasOro() == a2.getMedallasOro()) {
                        if (a1.getMedallasPlata() < a2.getMedallasPlata()) {
                            cambiar = true;
                        } else if (a1.getMedallasPlata() == a2.getMedallasPlata()) {
                            if (a1.getMedallasBronce() < a2.getMedallasBronce()) {
                                cambiar = true;
                            } else if (a1.getMedallasBronce() == a2.getMedallasBronce()
                                    && a1.getId().compareToIgnoreCase(a2.getId()) > 0) {
                                cambiar = true;
                            }
                        }
                    }
                }

                if (cambiar) {
                    ranking.set(j, a2);
                    ranking.set(j + 1, a1);
                }
            }
        }
        return ranking;
    }

    // Devuelve toda la ficha de un atleta buscando por su ID, incluyendo comparaciones en milisegundos y registros DQ
    public String obtenerResumenCompletoAtleta(String idBuscado) {
        Atleta a = getAtletaById(idBuscado);
        if (a == null) {
            return "No se encontró ningún atleta registrado con el ID: " + idBuscado;
        }

        StringBuilder info = new StringBuilder();
        info.append("=========================================================\n");
        info.append("              RESUMEN INDIVIDUAL DEL ATLETA              \n");
        info.append("=========================================================\n");
        info.append("ID / Matrícula:  ").append(a.getId()).append("\n");
        info.append("Nombre Completo: ").append(a.getNombre()).append(" ").append(a.getApellido()).append("\n");
        info.append("Rama (Sexo):     ").append(a.getSexo() == 'M' ? "Masculino (M)" : "Femenino (F)").append("\n");
        info.append("Medallas:        Oro: ").append(a.getMedallasOro())
            .append(" | Plata: ").append(a.getMedallasPlata())
            .append(" | Bronce: ").append(a.getMedallasBronce())
            .append(" (Total: ").append(a.getMedallasGanadas()).append(" | Puntos: ").append(a.getPuntosMedallas()).append(" pts)\n");
        info.append("Tiempos Base:    ").append(a.mostrarTiemposBase()).append("\n\n");
        info.append("--- HISTORIAL DE COMPETENCIA Y COMPARACIÓN EN MILISEGUNDOS (ms) ---\n");

        ArrayList<String> historial = a.getHistorialComparaciones();
        if (historial.isEmpty()) {
            info.append("Aún no se han registrado resultados de competencia para este atleta.\n");
        } else {
            for (int i = 0; i < historial.size(); i++) {
                info.append((i + 1)).append(". ").append(historial.get(i)).append("\n");
            }
        }
        return info.toString();
    }

    // ==================== PERSISTENCIA EN ARCHIVOS (.TXT Y .CSV) ====================

    public final void guardarNombreTorneo() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("nombre_torneo.txt"))) {
            writer.println(this.nombreTorneo);
        } catch (IOException e) {
            System.out.println("Error al guardar nombre_torneo.txt: " + e.getMessage());
        }
    }

    public static String cargarNombreTorneo() {
        File archivo = new File("nombre_torneo.txt");
        if (!archivo.exists() || !archivo.isFile() || !archivo.canRead()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea = reader.readLine();
            if (linea != null && linea.trim().length() >= 3) {
                return linea.replace(',', ' ').trim();
            }
        } catch (IOException e) {
            System.out.println("Aviso al leer nombre_torneo.txt: " + e.getMessage());
        }
        return null;
    }

    public void setNombreTorneo(String nuevoNombre) {
        if (nuevoNombre != null && nuevoNombre.trim().length() >= 3) {
            this.nombreTorneo = nuevoNombre.replace(',', ' ').trim().replaceAll("\\s+", " ");
            guardarNombreTorneo();
        }
    }

    // Guarda el padron de atletas en "atletas.csv" usando try-with-resources
    public final void guardarAtletasCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("atletas.csv"))) {
            writer.println("ID,Nombre,Apellido,Sexo,Oro,Plata,Bronce");
            for (int i = 0; i < listaAtletas.size(); i++) {
                Atleta a = listaAtletas.get(i);
                writer.println(a.getId() + "," + a.getNombre() + "," + a.getApellido() + "," + a.getSexo() + ","
                        + a.getMedallasOro() + "," + a.getMedallasPlata() + "," + a.getMedallasBronce());
            }
        } catch (IOException e) {
            System.out.println("Error al guardar atletas.csv: " + e.getMessage());
        }
    }

    // Carga los atletas desde "atletas.csv" protegiendo cada linea individualmente
    // Compatible tanto con el formato Sprint 4 (7 columnas) como con archivos previos de Sprint 3 (11 columnas)
    public final void cargarAtletasCSV() {
        File archivo = new File("atletas.csv");
        if (!archivo.exists() || !archivo.isFile() || !archivo.canRead()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            reader.readLine(); // Saltamos la fila de encabezados
            String linea;
            int maxContador = 0;

            while ((linea = reader.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] datos = linea.split(",");
                    if (datos.length >= 7) {
                        String id = datos[0].trim();
                        String nom = datos[1].trim();
                        String ape = datos[2].trim();
                        String sexoTxt = datos[3].trim().toUpperCase();

                        if (id.isEmpty() || nom.isEmpty() || ape.isEmpty() || sexoTxt.isEmpty()) {
                            continue;
                        }
                        char sexo = sexoTxt.charAt(0);
                        if (sexo != 'M' && sexo != 'F') {
                            continue;
                        }
                        if (getAtletaById(id) != null) {
                            continue;
                        }

                        Atleta a = new Atleta(id, nom, ape, sexo);
                        a.setMedallasOro(Integer.parseInt(datos[4].trim()));
                        a.setMedallasPlata(Integer.parseInt(datos[5].trim()));
                        a.setMedallasBronce(Integer.parseInt(datos[6].trim()));
                        listaAtletas.add(a);

                        // Recuperamos el numero consecutivo mas alto para no repetir IDs
                        if (id.length() >= 4) {
                            try {
                                int numId = Integer.parseInt(id.substring(3));
                                if (numId > maxContador) {
                                    maxContador = numId;
                                }
                            } catch (NumberFormatException ignored) {
                                // Si un ID tiene formato distinto, no interrumpe la carga
                            }
                        }
                    }
                } catch (NumberFormatException | IndexOutOfBoundsException exLinea) {
                    System.out.println("Aviso: Línea omitida en atletas.csv por formato inválido.");
                }
            }
            if (maxContador >= contadorRegistros) {
                contadorRegistros = maxContador + 1;
            }
        } catch (IOException e) {
            System.out.println("Aviso al cargar atletas.csv: " + e.getMessage());
        }
    }

    // Guarda todos los eventos, heats, carriles, tiempos base reales, marcas y estados DQ en "eventos.csv"
    public final void guardarEventosCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("eventos.csv"))) {
            for (int i = 0; i < listaEventos.size(); i++) {
                Evento ev = listaEventos.get(i);
                Heat[] heats = ev.getListaHeats();

                writer.println("EVENTO," + ev.getDistancia() + "," + ev.getEstilo() + ","
                        + ev.getSexoPermitido() + "," + heats.length + ","
                        + ev.getCarrilesPorHeat() + "," + ev.isPremiado());

                for (int h = 0; h < heats.length; h++) {
                    RegistroTiempo[] carriles = heats[h].getCarriles();
                    for (int c = 0; c < carriles.length; c++) {
                        if (carriles[c] != null) {
                            RegistroTiempo reg = carriles[c];
                            writer.println("CARRIL," + h + "," + c + ","
                                    + reg.getAtleta().getId() + ","
                                    + String.format(Locale.US, "%.2f", reg.getTiempoBase()) + ","
                                    + String.format(Locale.US, "%.2f", reg.getTiempoS()) + ","
                                    + reg.isDescalificado());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error al guardar eventos.csv: " + e.getMessage());
        }
    }

    // Carga los eventos desde "eventos.csv" con tolerancia a lineas danadas y compatibilidad con Sprint 3
    public final void cargarEventosCSV() {
        File archivo = new File("eventos.csv");
        if (!archivo.exists() || !archivo.isFile() || !archivo.canRead()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            Evento eventoActual = null;

            while ((linea = reader.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] datos = linea.split(",");
                    if (datos.length == 0) {
                        continue;
                    }

                    if (datos[0].equals("EVENTO") && datos.length == 7) {
                        String dist = datos[1].trim();
                        String est = datos[2].trim();
                        String sexoTxt = datos[3].trim().toUpperCase();
                        if (sexoTxt.isEmpty() || !Evento.esCombinacionValida(dist, est)) {
                            eventoActual = null;
                            continue;
                        }
                        char sexo = sexoTxt.charAt(0);
                        int cantHeats = Integer.parseInt(datos[4].trim());
                        int carrilesPorHeat = Integer.parseInt(datos[5].trim());
                        boolean fuePremiado = Boolean.parseBoolean(datos[6].trim());

                        if (cantHeats <= 0 || carrilesPorHeat < 2 || carrilesPorHeat > 10) {
                            eventoActual = null;
                            continue;
                        }

                        eventoActual = new Evento(dist, est, sexo, cantHeats, carrilesPorHeat);
                        eventoActual.setPremiado(fuePremiado);
                        listaEventos.add(eventoActual);
                    } else if (datos[0].equals("CARRIL") && datos.length == 7 && eventoActual != null) {
                        int idxHeat = Integer.parseInt(datos[1].trim());
                        int idxCarril = Integer.parseInt(datos[2].trim());
                        String idAtleta = datos[3].trim();
                        boolean descalificado = Boolean.parseBoolean(datos[6].trim());

                        // Compatibilidad: en Sprint 3 la columna 5 era boolean (usoEquipo); en Sprint 4 es tiempoCompetencia
                        double tiempoBase;
                        double tiempoCompetencia;
                        String col5 = datos[5].trim();
                        if (col5.equalsIgnoreCase("true") || col5.equalsIgnoreCase("false")) {
                            tiempoBase = 0.0;
                            tiempoCompetencia = Double.parseDouble(datos[4].trim());
                        } else {
                            tiempoBase = Double.parseDouble(datos[4].trim());
                            tiempoCompetencia = Double.parseDouble(col5);
                        }

                        Atleta atleta = getAtletaById(idAtleta);
                        if (atleta != null && idxHeat >= 0 && idxHeat < eventoActual.getListaHeats().length) {
                            String claveEvento = eventoActual.getClaveEvento();
                            if (tiempoBase > 0) {
                                atleta.setTiempoBaseEvento(claveEvento, tiempoBase);
                            }

                            Heat heat = eventoActual.getListaHeats()[idxHeat];
                            heat.asignarAtleta(atleta, idxCarril, tiempoBase);

                            if (descalificado) {
                                heat.capturarTiempo(idxCarril, 0.0, true);
                                atleta.registrarDescalificacionEnHistorial(claveEvento);
                            } else if (tiempoCompetencia > 0) {
                                if (heat.capturarTiempo(idxCarril, tiempoCompetencia, false)) {
                                    atleta.registrarComparacionTiempo(claveEvento, tiempoBase, tiempoCompetencia);
                                }
                            }
                        }
                    }
                } catch (NumberFormatException | IndexOutOfBoundsException exLinea) {
                    System.out.println("Aviso: Línea omitida en eventos.csv por formato inválido.");
                }
            }

            // Reconstruimos el reporte de podio y las referencias de ganadores de los eventos ya finalizados
            for (int i = 0; i < listaEventos.size(); i++) {
                Evento ev = listaEventos.get(i);
                if (ev.todosLosHeatsFinalizados()) {
                    ev.reconstruirPodioDesdeArchivo();
                }
            }
        } catch (IOException e) {
            System.out.println("Aviso al cargar eventos.csv: " + e.getMessage());
        }
    }

    // Exporta el medallero global y todas las matrices de resultados a "resultados_torneo.csv" (compatible con Excel)
    public String exportarResultadosCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("resultados_torneo.csv"))) {
            writer.println("REPORTE OFICIAL DEL TORNEO," + nombreTorneo);
            writer.println();
            writer.println("RANKING GLOBAL DE MEDALLAS (PONDERADO)");
            writer.println("Posicion,ID,Atleta,Sexo,Oro (3pts),Plata (2pts),Bronce (1pt),Total Medallas,Puntos Totales");

            ArrayList<Atleta> ranking = obtenerRankingOrdenadoPorPuntos();
            for (int i = 0; i < ranking.size(); i++) {
                Atleta a = ranking.get(i);
                writer.println((i + 1) + "," + a.getId() + "," + a.getNombre() + " " + a.getApellido() + ","
                        + a.getSexo() + "," + a.getMedallasOro() + "," + a.getMedallasPlata() + ","
                        + a.getMedallasBronce() + "," + a.getMedallasGanadas() + "," + a.getPuntosMedallas());
            }

            writer.println();
            writer.println("MATRICES DE RESULTADOS POR EVENTO");
            for (int i = 0; i < listaEventos.size(); i++) {
                Evento ev = listaEventos.get(i);
                writer.println("Evento:," + ev.getClaveEvento()
                        + ",Record Mundial:," + String.format(Locale.US, "%.2f", ev.getRecordMundial()) + "s"
                        + ",Estado:," + ev.getEstadoTexto());
                String[][] matriz = ev.genMtRests();
                for (int h = 0; h < matriz.length; h++) {
                    StringBuilder fila = new StringBuilder("Heat " + (h + 1));
                    for (int c = 0; c < matriz[h].length; c++) {
                        fila.append(",").append(matriz[h][c]);
                    }
                    fila.append(",Ganador: ").append(ev.getListaHeats()[h].obtenerResumenGanadorHeat());
                    writer.println(fila.toString());
                }
                writer.println();
            }
            return "Archivo 'resultados_torneo.csv' exportado con éxito.";
        } catch (IOException e) {
            return "Error al exportar resultados: " + e.getMessage();
        }
    }

    // Getters generales
    public String getNombreTorneo() {
        return nombreTorneo;
    }

    public ArrayList<Atleta> getListaAtletas() {
        return listaAtletas;
    }

    public ArrayList<Evento> getListaEventos() {
        return listaEventos;
    }
}