package unq.transporte;

import unq.contenedor.Contenedor;
import unq.contenedor.ContenedorReefer;
import unq.exception.TransporteException;

import java.util.HashSet;
import java.util.Set;

public class CamionSemiRemolque implements UnidadTransporte{

    private  final double COSTO_TONELADA = 50;
    final double CAPACIDAD_MAXIMA = 2;
    final double TONELAJE_MAXIMO=45;
    final double COSTO_KILOMETRO = 1200;

    Set<Contenedor> carga;

    public CamionSemiRemolque() {
        carga = new HashSet<>();
    }

    public void cargar(Contenedor contenedor){
       validarContenedor(contenedor);
        carga.add(contenedor);
    }

    private void validarContenedor(Contenedor contenedor) {
        if(esRegrigerado(contenedor)){
            throw new TransporteException.RefrigeradoException("Nop admito refrigerados");
        }
        if(superaCapacidad(contenedor)){
            throw  new TransporteException.CapacidadException("Supera la capacidad ");
        }
    }

    private boolean superaCapacidad(Contenedor contenedor) {
        return (cantidadContenedores() + 1) > CAPACIDAD_MAXIMA;
    }

    private double cantidadContenedores() {
        return carga.size();
    }

    private boolean esRegrigerado(Contenedor contenedor) {
        return contenedor instanceof ContenedorReefer;
    }

    public void descargar(Contenedor contenedor){
        if(!carga.remove(contenedor)) {
            throw new TransporteException.CargaNoEncontradaException("No tengo cargado este conteiner");
        }


    }


    public double costoTraslado(double kilometros){
        return costoPorKilometros(kilometros) + costoPorToneladas();
    }

    private double costoPorToneladas() {
        return COSTO_TONELADA * pesoTotal();
    }

    private double costoPorKilometros(double kilometros) {
        return kilometros * COSTO_KILOMETRO;
    }


    private double pesoTotal() {
        return carga.stream().mapToDouble(Contenedor::pesoTotal).sum();

    }
}
