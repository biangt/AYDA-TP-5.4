import java.util.Arrays;
import java.util.Random;

/**
 * Solución completa para el Ejercicio 4 del Trabajo Práctico N.º 5.
 * Analiza un gran conjunto de datos de utilidad diaria para encontrar periodos
 * de máxima ganancia, los top-k periodos y percentiles clave.
 */
public class AnalisisDeUtilidad {

    private static final int NUM_DATOS = 1_000_000;

    /**
     * Clase auxiliar para almacenar los resultados de la búsqueda del sub-arreglo máximo.
     */
    static class ResultadoSubArreglo {
        int inicio;
        int fin;
        long suma; // Usamos long para evitar desbordamiento con sumas grandes

        ResultadoSubArreglo(int inicio, int fin, long suma) {
            this.inicio = inicio;
            this.fin = fin;
            this.suma = suma;
        }

        @Override
        public String toString() {
            return "Suma=" + suma + ", Periodo: [" + inicio + " a " + fin + "]";
        }
    }

    public static void main(String[] args) {
        // --- PREPARACIÓN: Generar los datos de utilidad ---
        int[] datosUtilidad = generarDatosDeUtilidad(NUM_DATOS);
        System.out.println("Se generaron " + NUM_DATOS + " datos de utilidad diaria.");
        System.out.println("==========================================================");


        // --- PARTE A: Sub-Arreglo Máximo (Mejor Periodo) ---
        System.out.println("\n--- Parte A: Sub-Arreglo Máximo (Mejor Periodo) ---");
        resolverSubArregloMaximo_DyV(datosUtilidad);
        resolverSubArregloMaximo_Kadane(datosUtilidad);
        System.out.println("==========================================================");


        // --- PARTE B: Top-k Periodos No Solapados ---
        System.out.println("\n--- Parte B: Top-10 Periodos No Solapados ---");
        encontrarTopKPeriodos(datosUtilidad, 10);
        System.out.println("==========================================================");


        // --- PARTE C: Percentiles y Mediana de la Utilidad ---
        System.out.println("\n--- Parte C: Percentiles y Mediana de la Utilidad ---");
        analizarPercentiles(datosUtilidad);
        System.out.println("==========================================================");
    }

    /**
     * Genera un arreglo de datos de utilidad aleatorios (positivos y negativos).
     */
    public static int[] generarDatosDeUtilidad(int n) {
        int[] datos = new int[n];
        Random rand = new Random();
        for (int i = 0; i < n; i++) {
            datos[i] = rand.nextInt(2001) - 1000; // Valores entre -1000 y 1000
        }
        return datos;
    }

    // --- MÉTODOS PARA LA PARTE A ---

    /**
     * Resuelve el problema del Sub-Arreglo Máximo usando Divide y Vencerás.
     */
    public static void resolverSubArregloMaximo_DyV(int[] datos) {
        System.out.println("\nBuscando con 'Divide y Vencerás'...");
        long startTime = System.currentTimeMillis();
        ResultadoSubArreglo resultado = maxSubArrayDyV(datos, 0, datos.length - 1);
        long endTime = System.currentTimeMillis();
        System.out.println("Resultado: " + resultado);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }

    private static ResultadoSubArreglo maxSubArrayDyV(int[] arr, int izq, int der) {
        if (izq == der) {
            return new ResultadoSubArreglo(izq, der, arr[izq]);
        }
        int medio = izq + (der - izq) / 2;

        ResultadoSubArreglo resIzquierdo = maxSubArrayDyV(arr, izq, medio);
        ResultadoSubArreglo resDerecho = maxSubArrayDyV(arr, medio + 1, der);
        ResultadoSubArreglo resCruce = maxSubArrayCruce(arr, izq, medio, der);

        if (resIzquierdo.suma >= resDerecho.suma && resIzquierdo.suma >= resCruce.suma) {
            return resIzquierdo;
        } else if (resDerecho.suma >= resIzquierdo.suma && resDerecho.suma >= resCruce.suma) {
            return resDerecho;
        } else {
            return resCruce;
        }
    }

    private static ResultadoSubArreglo maxSubArrayCruce(int[] arr, int izq, int medio, int der) {
        long sumaIzquierda = Long.MIN_VALUE;
        long sumaActual = 0;
        int maxIzqIndex = medio;
        for (int i = medio; i >= izq; i--) {
            sumaActual += arr[i];
            if (sumaActual > sumaIzquierda) {
                sumaIzquierda = sumaActual;
                maxIzqIndex = i;
            }
        }

        long sumaDerecha = Long.MIN_VALUE;
        sumaActual = 0;
        int maxDerIndex = medio + 1;
        for (int i = medio + 1; i <= der; i++) {
            sumaActual += arr[i];
            if (sumaActual > sumaDerecha) {
                sumaDerecha = sumaActual;
                maxDerIndex = i;
            }
        }
        return new ResultadoSubArreglo(maxIzqIndex, maxDerIndex, sumaIzquierda + sumaDerecha);
    }

    /**
     * Resuelve el problema del Sub-Arreglo Máximo usando el Algoritmo de Kadane.
     */
    public static void resolverSubArregloMaximo_Kadane(int[] datos) {
        System.out.println("\nBuscando con 'Algoritmo de Kadane'...");
        long startTime = System.currentTimeMillis();
        ResultadoSubArreglo resultado = kadaneParaTopK(datos);
        long endTime = System.currentTimeMillis();
        System.out.println("Resultado: " + resultado);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }

    // --- MÉTODOS PARA LA PARTE B ---

    /**
     * Encuentra los k mejores periodos no solapados usando Kadane de forma iterativa.
     */
    public static void encontrarTopKPeriodos(int[] datosOriginales, int k) {
        int[] datos = Arrays.copyOf(datosOriginales, datosOriginales.length);

        System.out.println("Buscando los " + k + " mejores periodos no solapados...");
        for (int i = 1; i <= k; i++) {
            ResultadoSubArreglo mejorPeriodo = kadaneParaTopK(datos);
            if (mejorPeriodo.suma <= 0) {
                System.out.println("No se encontraron más periodos con ganancia.");
                break;
            }
            System.out.println("Top " + i + ": " + mejorPeriodo);

            // Anulamos el periodo encontrado para que no vuelva a ser seleccionado.
            for (int j = mejorPeriodo.inicio; j <= mejorPeriodo.fin; j++) {
                datos[j] = Integer.MIN_VALUE;
            }
        }
    }
    
    /**
     * Versión de Kadane que devuelve un objeto ResultadoSubArreglo.
     */
    public static ResultadoSubArreglo kadaneParaTopK(int[] datos) {
        long maxTotal = Long.MIN_VALUE;
        long maxActual = 0;
        int inicio = 0, fin = -1, temp_start = 0;

        for (int i = 0; i < datos.length; i++) {
            maxActual += datos[i];
            if (maxActual > maxTotal) {
                maxTotal = maxActual;
                inicio = temp_start;
                fin = i;
            }
            if (maxActual < 0) {
                maxActual = 0;
                temp_start = i + 1;
            }
        }
        return new ResultadoSubArreglo(inicio, fin, maxTotal);
    }

    // --- MÉTODOS PARA LA PARTE C ---

    /**
     * Orquesta el análisis de percentiles usando diferentes algoritmos.
     */
    public static void analizarPercentiles(int[] datos) {
        int[] k_indices = { (NUM_DATOS - 1) / 2, (int)((NUM_DATOS - 1) * 0.90), (int)((NUM_DATOS - 1) * 0.95) };
        String[] nombres = {"Mediana (p50)", "Percentil 90", "Percentil 95"};

        // 1. Línea Base: Ordenamiento completo con Merge Sort
        System.out.println("\nCalculando con Merge Sort (línea de base)...");
        int[] datosCopia = Arrays.copyOf(datos, datos.length);
        long startTime = System.currentTimeMillis();
        mergeSort(datosCopia, 0, datosCopia.length - 1);
        long endTime = System.currentTimeMillis();
        System.out.println("Tiempo de ordenamiento: " + (endTime - startTime) + " ms");
        for (int i = 0; i < k_indices.length; i++) {
            System.out.println(nombres[i] + ": " + datosCopia[k_indices[i]]);
        }
        
        // 2. QuickSelect con Lomuto
        System.out.println("\nCalculando con QuickSelect + Partición de Lomuto...");
        for (int i = 0; i < k_indices.length; i++) {
            datosCopia = Arrays.copyOf(datos, datos.length);
            startTime = System.currentTimeMillis();
            int resultado = quickSelect(datosCopia, k_indices[i], "lomuto");
            endTime = System.currentTimeMillis();
            System.out.println(nombres[i] + ": " + resultado + " (Tiempo: " + (endTime - startTime) + " ms)");
        }
        
        // 3. QuickSelect con Hoare
        System.out.println("\nCalculando con QuickSelect + Partición de Hoare...");
        for (int i = 0; i < k_indices.length; i++) {
            datosCopia = Arrays.copyOf(datos, datos.length);
            startTime = System.currentTimeMillis();
            int resultado = quickSelect(datosCopia, k_indices[i], "hoare");
            endTime = System.currentTimeMillis();
            System.out.println(nombres[i] + ": " + resultado + " (Tiempo: " + (endTime - startTime) + " ms)");
        }
    }
    
    /**
     * Algoritmo QuickSelect para encontrar el k-ésimo elemento más pequeño.
     */
    public static int quickSelect(int[] arr, int k, String partitionType) {
        int low = 0, high = arr.length - 1;
        while (low <= high) {
            int pivotIndex;
            if (partitionType.equals("lomuto")) {
                pivotIndex = partitionLomuto(arr, low, high);
            } else { // hoare
                pivotIndex = partitionHoare(arr, low, high);
            }

            if (pivotIndex == k) {
                return arr[k];
            } else if (pivotIndex < k) {
                low = pivotIndex + 1;
            } else {
                high = pivotIndex - 1;
            }
        }
        return -1; // No debería ocurrir
    }

    private static int partitionLomuto(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private static int partitionHoare(int[] arr, int low, int high) {
        int pivot = arr[low + (high - low) / 2];
        int i = low - 1;
        int j = high + 1;
        while (true) {
            do { i++; } while (arr[i] < pivot);
            do { j--; } while (arr[j] > pivot);
            if (i >= j) return j;
            swap(arr, i, j);
        }
    }
    
    /**
     * Implementación de Merge Sort.
     */
    public static void mergeSort(int[] arr, int l, int r) {
        if (l < r) {
            int m = l + (r - l) / 2;
            mergeSort(arr, l, m);
            mergeSort(arr, m + 1, r);
            merge(arr, l, m, r);
        }
    }

    private static void merge(int[] arr, int l, int m, int r) {
        int n1 = m - l + 1;
        int n2 = r - m;
        int[] L = new int[n1];
        int[] R = new int[n2];
        for (int i = 0; i < n1; ++i) L[i] = arr[l + i];
        for (int j = 0; j < n2; ++j) R[j] = arr[m + 1 + j];
        
        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            if (L[i] <= R[j]) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }
        while (i < n1) { arr[k] = L[i]; i++; k++; }
        while (j < n2) { arr[k] = R[j]; j++; k++; }
    }
    
    /**
     * Función de utilidad para intercambiar elementos en un arreglo.
     */
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}