open class Libro(
    val titulo: String,
    val autor: String,
    val precioBase: Int,
    val diasPrestamo: Int
) {
    init {
        require(precioBase >= 0) { "El precio del libro no puede ser negativo." }
        require(diasPrestamo >= 0) { "Los días de prestamo no pueden ser negativos." }
    }
    open fun obtenerDescripcion(): String {
        return ""
    }
}

class LibroFisico(
    titulo: String,
    autor: String,
    precioBase: Int,
    diasPrestamo: Int,
    val esReferencia: Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun obtenerDescripcion(): String {
        return if (esReferencia) "(Fisico • Referencia: NO SE PRESTA)" else "(Fisico)"
    }
}
class LibroDigital(
    titulo: String,
    autor: String,
    precioBase: Int,
    diasPrestamo: Int,
    val drm: Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun obtenerDescripcion(): String {
        return if (drm) "(Digital • DRM)" else "(Digital)"
    }
}