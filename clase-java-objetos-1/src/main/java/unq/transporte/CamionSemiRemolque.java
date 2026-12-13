package unq.transporte;

import unq.contenedor.Contenedor;
import unq.contenedor.ContenedorReefeer;

public class CamionSemiRemolque extends  TransporteTerrestre{
    public CamionSemiRemolque() {
        super();
        CARGA_MAXIMA = 2;
        TONELAJE_MAXIMO = 45;
        COSTO_POR_KM_RECORRIDO = 1200;
        COSTO_POR_TONELADA = 50;
    }

    @Override
    public boolean admitoContenedor(Contenedor contenedor) {
        return !(contenedor instanceof ContenedorReefeer);
    }


    @Override
    public double cargoPorRefrigerado() {
        return 0;
    }
}
