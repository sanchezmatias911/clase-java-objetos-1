package unq.transporte;

import unq.contenedor.Contenedor;
import unq.contenedor.ContenedorReefer;
import unq.exception.TransporteException;

import java.util.HashSet;
import java.util.Set;

public class CamionSemiRemolque implements UnidadTransporte{

    private  final double COSTO_TONELADA = 50;
    protected final double CAPACIDAD_MAXIMA = 2;
    protected final double TONELAJE_MAXIMO=45;
    protected final double COSTO_KILOMETRO = 1200;

    EstadoTransporte estadoTransporte;
    double kilometrosAcumulados;

    Set<Contenedor> carga;

    public CamionSemiRemolque() {
        carga = new HashSet<>();
        estadoTransporte= new Operativo();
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
        return estadoTransporte.costoTraslado(this,kilometros);
    }

    public double costoBaseTraslado(double kilometros){
        return costoPorKilometros(kilometros) + costoPorToneladas();
    }

    @Override
    public void viajar(double kilometros) {
        if(kilometros<=0){
            throw new TransporteException.DistanciaInvalidaException("Distancia invalida");
        }
        estadoTransporte.viajar(this,kilometros);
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

    public void sumarKilometros(double kilometros) {
        kilometrosAcumulados+=kilometros;
    }

    public double kilometrosAcumulados() {
        return this.kilometrosAcumulados;
    }

    public void requerirRevision() {
        estadoTransporte = new RequiereRevision();
    }

    public void irATaller() {
        kilometrosAcumulados=0;
        estadoTransporte = new Operativo();
    }
}
