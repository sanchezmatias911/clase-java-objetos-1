package unq.transporte;

import unq.contenedor.Contenedor;
import unq.contenedor.ContenedorReefeer;

public class CamionRefrigerado extends TransporteTerrestre{
    public CamionRefrigerado() {
        super();
        CARGA_MAXIMA = 3;
        TONELAJE_MAXIMO = 60;
        COSTO_POR_KM_RECORRIDO = 1800;
        COSTO_POR_TONELADA = 40;
    }

    @Override
    public boolean admitoContenedor(Contenedor contenedor) {
        return true;
    }

    @Override
    public double cargoPorRefrigerado() {
        return tengoRefrigerado() ? 15000 : 0;
    }

    private boolean tengoRefrigerado(){
        return carga.stream().anyMatch( contenedor -> contenedor instanceof ContenedorReefeer);
    }


}
