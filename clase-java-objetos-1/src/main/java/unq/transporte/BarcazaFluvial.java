package unq.transporte;

import unq.contenedor.Contenedor;
import unq.exception.TransporteException;

import java.util.HashSet;
import java.util.Set;

public class BarcazaFluvial implements UnidadTransporte{
    private  final double COSTO_POR_TONELADA = 20;
    private  final int TARIFA_BASE = 80000;
    final double TONELAJE_MAXIMO = 500;
    Set<Contenedor> carga;
    public BarcazaFluvial() {
        carga = new HashSet<>();
    }

    @Override
    public void cargar(Contenedor contenedor) {
        this.validarCarga(contenedor);
       carga.add(contenedor);
    }

    private void validarCarga(Contenedor contenedor) {
        if(superaPesoMaximo(contenedor)){
            throw new TransporteException.PesoExcedidoException("Supera tonelaje maximo");
        }
    }

    private boolean superaPesoMaximo(Contenedor contenedor) {
        return pesoTotal() + contenedor.pesoTotal() >= TONELAJE_MAXIMO;
    }


    private double pesoTotal() {
        return carga.stream().mapToDouble(Contenedor::pesoTotal).sum();

    }

    @Override
    public void descargar(Contenedor contenedor) {
        if(!carga.remove(contenedor)) {
            throw new TransporteException.CargaNoEncontradaException("No tengo cargado este conteiner");
        }
    }

    @Override
    public double costoTraslado(double kilometros) {
        return TARIFA_BASE + costoPorToneladas();
    }

    @Override
    public void viajar(double kilometros) {
        if(kilometros<0){
            throw new TransporteException.DistanciaInvalidaException("Distancia invalida");
        }
    }

    private double costoPorToneladas() {
        return pesoTotal() * COSTO_POR_TONELADA;
    }
}
