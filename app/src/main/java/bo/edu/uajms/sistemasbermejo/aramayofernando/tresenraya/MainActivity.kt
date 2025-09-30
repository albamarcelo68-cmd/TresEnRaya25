package bo.edu.uajms.sistemasbermejo.aramayofernando.tresenraya

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Vistas
    private lateinit var tvStatus: TextView
    private lateinit var btnShuffle: Button
    private lateinit var btnReset: Button

    // Botones del tablero (4 filas x 4 columnas)
    private lateinit var botones: Array<Array<Button>>

    // Matriz del tablero con números 1..15 y 0 (el 0 es el espacio vacío)
    private lateinit var tablero: Array<IntArray>

    // Tamaño del tablero (4x4)
    private val TAM = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarVistas()        // Vincular las vistas del layout
        crearTableroOrdenado()     // Llenar 1..15 y 0
        dibujarTablero()           // Mostrar en pantalla
        configurarEventos()        // Clicks de botones

        tvStatus.text = getString(R.string.status_ready)
    }

    /** Vincula las vistas del XML con variables de Kotlin */
    private fun inicializarVistas() {
        tvStatus   = findViewById(R.id.tv_status)
        btnShuffle = findViewById(R.id.btn_shuffle)
        btnReset   = findViewById(R.id.btn_reset)

        // IDs de los 16 botones del grid (en el mismo orden que aparecen visualmente)
        val ids = arrayOf(
            intArrayOf(R.id.btn_00, R.id.btn_01, R.id.btn_02, R.id.btn_03),
            intArrayOf(R.id.btn_10, R.id.btn_11, R.id.btn_12, R.id.btn_13),
            intArrayOf(R.id.btn_20, R.id.btn_21, R.id.btn_22, R.id.btn_23),
            intArrayOf(R.id.btn_30, R.id.btn_31, R.id.btn_32, R.id.btn_33)
        )

        // Crear la matriz de botones y buscar cada uno por su id
        botones = Array(TAM) { fila ->
            Array(TAM) { col ->
                findViewById(ids[fila][col])
            }
        }
    }

    /** Pone el tablero en estado ordenado: del 1 al 15 y el 0 en la última casilla */
    private fun crearTableroOrdenado() {
        tablero = Array(TAM) { IntArray(TAM) }
        var numero = 1
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                val ultimaFila = (fila == TAM - 1)
                val ultimaCol  = (col == TAM - 1)
                if (ultimaFila && ultimaCol) {
                    tablero[fila][col] = 0   // espacio vacío
                } else {
                    tablero[fila][col] = numero
                    numero = numero + 1
                }
            }
        }
    }

    /** Muestra los valores del tablero dentro de los botones */
    private fun dibujarTablero() {
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                val valor = tablero[fila][col]
                val boton = botones[fila][col]
                if (valor == 0) {
                    boton.text = ""         // el vacío no muestra texto
                } else {
                    boton.text = valor.toString()
                }
            }
        }
    }

    /** Habilita o deshabilita todos los botones del tablero */
    private fun habilitarTablero(habilitar: Boolean) {
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                botones[fila][col].isEnabled = habilitar
            }
        }
    }

    /** Configura qué pasa cuando tocamos cada botón */
    private fun configurarEventos() {
        // Cuando toco un botón del tablero, intento mover ese número
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                botones[fila][col].setOnClickListener {
                    intentarMover(fila, col)
                }
            }
        }

        // Botón Reiniciar: vuelve a 1..15 y 0
        btnReset.setOnClickListener {
            crearTableroOrdenado()
            dibujarTablero()
            habilitarTablero(true)
            tvStatus.text = getString(R.string.status_ready)
            verificarVictoria() // debería estar ganado ya
        }

        // Botón Desordenar: mezcla el tablero en una posición que sí se puede resolver
        btnShuffle.setOnClickListener {
            mezclarTableroSoluble()
            habilitarTablero(true)
            tvStatus.text = "Tablero desordenado"
        }
    }

    /** Intenta mover el número de la posición (fila, col) si al lado hay un 0 */
    private fun intentarMover(fila: Int, col: Int) {
        // Revisamos las 4 direcciones con if simples (arriba, abajo, izquierda, derecha)
        // 1) Arriba
        if (fila - 1 >= 0) {
            if (tablero[fila - 1][col] == 0) {
                intercambiar(fila, col, fila - 1, col)
                return
            }
        }
        // 2) Abajo
        if (fila + 1 < TAM) {
            if (tablero[fila + 1][col] == 0) {
                intercambiar(fila, col, fila + 1, col)
                return
            }
        }
        // 3) Izquierda
        if (col - 1 >= 0) {
            if (tablero[fila][col - 1] == 0) {
                intercambiar(fila, col, fila, col - 1)
                return
            }
        }
        // 4) Derecha
        if (col + 1 < TAM) {
            if (tablero[fila][col + 1] == 0) {
                intercambiar(fila, col, fila, col + 1)
                return
            }
        }
        // Si no hay 0 al lado, no hace nada.
    }

    /** Intercambia el número con el 0 y luego redibuja y verifica si ganaste */
    private fun intercambiar(fila1: Int, col1: Int, fila2: Int, col2: Int) {
        val temp = tablero[fila1][col1]
        tablero[fila1][col1] = tablero[fila2][col2]
        tablero[fila2][col2] = temp

        dibujarTablero()
        verificarVictoria()
    }

    /** Verifica si el tablero está ordenado (1..15 y 0) */
    private fun estaOrdenado(): Boolean {
        var esperado = 1
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                val valor = tablero[fila][col]
                val esUltima = (fila == TAM - 1 && col == TAM - 1)
                if (esUltima) {
                    if (valor != 0) {
                        return false
                    }
                } else {
                    if (valor != esperado) {
                        return false
                    }
                    esperado = esperado + 1
                }
            }
        }
        return true
    }

    /** Si ya ganaste, muestra un mensaje y bloquea el tablero para no mover más */
    private fun verificarVictoria() {
        if (estaOrdenado()) {
            tvStatus.text = "¡Felicidades! Puzzle resuelto"
            habilitarTablero(false)
        }
    }

    /** Mezcla el tablero hasta obtener una posición que sí se puede resolver */
    private fun mezclarTableroSoluble() {
        var lista: MutableList<Int>
        do {
            // Creamos la lista 1..15 y 0, y barajamos
            lista = (1..15).toMutableList()
            lista.add(0)
            lista.shuffle()
        } while (!isSolvable(lista))

        // Pasamos la lista a la matriz tablero
        tablero = Array(TAM) { IntArray(TAM) }
        var indice = 0
        for (fila in 0 until TAM) {
            for (col in 0 until TAM) {
                tablero[fila][col] = lista[indice]
                indice = indice + 1
            }
        }

        dibujarTablero()
        tvStatus.text = "Tablero desordenado"
    }

    /**
     * Reglas para saber si una mezcla es "soluble" (se puede resolver):
     * - Contamos las "inversiones" (cuando un número grande aparece antes que uno pequeño).
     * - En un tablero 4x4 (par), la mezcla es soluble si:
     *   (inversiones + filaDelCeroDesdeAbajo) es par.
     */
    /** Verifica si un tablero 4x4 es resoluble (regla correcta) */
    private fun isSolvable(list: List<Int>): Boolean {
        var inversions = 0
        for (i in list.indices) {
            for (j in i + 1 until list.size) {
                val a = list[i]
                val b = list[j]
                if (a != 0 && b != 0 && a > b) {
                    inversions++
                }
            }
        }
        val n = 4
        val zeroIndex = list.indexOf(0)          // 0..15
        val rowFromTop = zeroIndex / n           // 0..3
        val rowFromBottom = n - rowFromTop       // 1..4

        // Para 4x4, la suma debe ser IMPAR
        return ((inversions + rowFromBottom) % 2 == 1)
    }
}
