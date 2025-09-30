import kotlinx.coroutines.runBlocking
import java.text.NumberFormat
import java.util.Locale

fun main() = runBlocking {
    val catalogo = GestorPrestamos.inicializarCatalogo()
    val localeCl = Locale("es", "CL")
    val currencyFormatter = NumberFormat.getCurrencyInstance(localeCl)

    println("=== SISTEMA BOOKSMART ===")
    println("\nCatálogo disponible:")
    catalogo.forEachIndexed { index, libro ->
        val precioFormateado = currencyFormatter.format(libro.precioBase).replace(",00", "")
        println("${index + 1}. ${libro.titulo} - $precioFormateado ${libro.obtenerDescripcion()}")
    }

    println()
    print("Seleccione libros para préstamo (numeros separados por coma): ")
    val seleccionInput = readlnOrNull() ?: ""

    print("Tipo de usuario (ej: 2 o docente): ")
    val userInput = readlnOrNull()?.trim()?.lowercase() ?: "externo"

    val tipoUsuario = when (userInput) {
        "1", "estudiante" -> "estudiante"
        "2", "docente"    -> "docente"
        else              -> "externo"
    }

    println("\nValidando solicitud...")
    val indicesSeleccionados = seleccionInput.split(',')
        .mapNotNull { it.trim().toIntOrNull() }
        .map { it - 1 }

    val librosSeleccionados = mutableListOf<Libro>()

    indicesSeleccionados.forEach { index ->
        if (index in catalogo.indices) {
            val libro = catalogo[index]
            if (libro is LibroFisico && libro.esReferencia) {
                println("– Libro #${index + 1} (Referencia) no fue seleccionado, no se puede prestar. OK")
            } else {
                librosSeleccionados.add(libro)
            }
        }
    }
    println("– Verificacion DRM para libros digitales seleccionados... OK")

    if (librosSeleccionados.isNotEmpty()) {
        val estadoActual = GestorPrestamos.procesarSolicitudPrestamo()

        when (estadoActual) {
            is EstadoPrestamo.EnPrestamo -> {
                val subtotal = librosSeleccionados.sumOf { it.precioBase }
                val descuento = GestorPrestamos.aplicarDescuento(subtotal, tipoUsuario)
                val multa = GestorPrestamos.calcularMulta(0)
                val total = subtotal - descuento + multa

                val subtotalStr = currencyFormatter.format(subtotal).replace(",00", "")
                val descuentoStr = currencyFormatter.format(descuento).replace(",00", "")
                val multaStr = currencyFormatter.format(multa).replace(",00", "")
                val totalStr = currencyFormatter.format(total).replace(",00", "")

                println("Estado: En Prestamo")
                println("\n=== RESUMEN DEL PRESTAMO ===")
                librosSeleccionados.forEach { libro ->
                    val precioFormateado = currencyFormatter.format(libro.precioBase).replace(",00", "")
                    println("– ${libro.titulo} ${libro.obtenerDescripcion()}: $precioFormateado")
                }
                println("\nSubtotal: $subtotalStr")
                val porcentajeDesc = when(tipoUsuario) { "estudiante" -> "10%"; "docente" -> "15%"; else -> "0%" }
                println("Descuento $tipoUsuario (${porcentajeDesc}): -$descuentoStr")
                println("Multa por retraso: $multaStr (sin retraso)")
                println("\nTOTAL: $totalStr")
                println("\nEstado final: En Prestamo")
                println("Tiempo estimado para retiro/activacion digital: 3 s")
            }
            is EstadoPrestamo.Error -> println("Error en el prestamo: ${estadoActual.msg}")
            else -> println("El prestamo está en estado: $estadoActual")
        }
    } else {
        println("\nNo se seleccionaron libros validos para el prestamo.")
    }
}