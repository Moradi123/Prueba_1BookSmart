import kotlinx.coroutines.delay
object GestorPrestamos {

    fun inicializarCatalogo(): List<Libro> {
        return listOf(
            LibroFisico("Estructuras de Datos", "Goodrich", 12990, diasPrestamo = 7, esReferencia = false),
            LibroFisico("Diccionario Enciclopedico", "Varios", 15990, diasPrestamo = 0, esReferencia = true),
            LibroDigital("Programacion en Kotlin", "JetBrains", 9990, diasPrestamo = 10, drm = true),
            LibroDigital("Algoritmos Basicos", "Cormen", 11990, diasPrestamo = 10, drm = false)
        )
    }
    suspend fun procesarSolicitudPrestamo(): EstadoPrestamo {
        println("\nProcesando prestamo...")
        delay(3000)
        return EstadoPrestamo.EnPrestamo
    }
    fun aplicarDescuento(subtotal: Int, tipoUsuario: String): Double {
        return when (tipoUsuario.lowercase()) {
            "estudiante" -> subtotal * 0.10
            "docente" -> subtotal * 0.15
            else -> 0.0
        }
    }
    fun calcularMulta(diasDeRetraso: Int): Double {
        return if (diasDeRetraso > 0) (diasDeRetraso * 500).toDouble() else 0.0
    }
}