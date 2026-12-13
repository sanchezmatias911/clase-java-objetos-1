package unq.transporte;

import unq.contenedor.Contenedor;
import unq.exception.TransporteException;

import java.util.HashSet;
import java.util.Set;

public abstract class TransporteTerrestre implements UnidadDeTransporte{

    protected double CARGA_MAXIMA;
    protected double TONELAJE_MAXIMO;
    protected double COSTO_POR_KM_RECORRIDO;
    protected double COSTO_POR_TONELADA;

    Set<Contenedor> carga;

    public TransporteTerrestre() {

        this.carga = new HashSet<>();

    }

    public void cargar(Contenedor contenedor){
        this.validarCarga(contenedor);
        carga.add(contenedor);
    }

    private void validarCarga(Contenedor contenedor) {
        if (this.superaCapacidad(contenedor)){
            throw new TransporteException.CapacidadException("Se supera la capacidad permitida");
        }

        if(superaPesoMaximo(contenedor)){
            throw new TransporteException.PesoException("SE supera el peso permitido");

        }
        if(!admitoContenedor(contenedor)){
            throw new TransporteException.RefrigeradoException("No admito refrigerados");
        }
    }

    public abstract boolean admitoContenedor(Contenedor contenedor);


    private boolean superaPesoMaximo(Contenedor contenedor) {
        return (pesoCargaTotal() + contenedor.pesoTotal()) > TONELAJE_MAXIMO;
    }

    private double pesoCargaTotal() {

        return carga.stream().mapToDouble(Contenedor::pesoTotal).sum();
    }

    private boolean superaCapacidad(Contenedor contenedor) {
        return carga.size() + 1 > CARGA_MAXIMA;
    }

    @Override
    public void descargar(Contenedor contenedor){
        if (!carga.remove(contenedor)) {
            throw new TransporteException.CargaNoEncontradaException("El contenedor no se encuentra en la carga.");
        }
    }

    public double costoTraslado(double kilometros){
        return costoPorKMRecorrido(kilometros)
                + costoPorToneladaTransportada(kilometros)
                + cargoPorRefrigerado()
                ;
    }

    protected double costoPorToneladaTransportada(double kilometros){
        return COSTO_POR_TONELADA * pesoCargaTotal() * kilometros;
    }

    protected double costoPorKMRecorrido(double kilometros){
        return COSTO_POR_KM_RECORRIDO * kilometros;
    }

    public abstract double cargoPorRefrigerado();
}
