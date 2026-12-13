package unq.transporte;

import unq.contenedor.Contenedor;

public interface UnidadTransporte {
    void cargar(Contenedor contenedor);
    void descargar(Contenedor contenedor);
    double costoTraslado(double kilometros);
    void viajar(double kilometros);
}
