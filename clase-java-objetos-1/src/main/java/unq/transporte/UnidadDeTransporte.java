package unq.transporte;

import unq.contenedor.Contenedor;

public interface UnidadDeTransporte {

    void cargar(Contenedor contenedor);
    void descargar(Contenedor contenedor);
    double costoTraslado(double kilometros);
}
