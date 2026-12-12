package unq.transporte;

import unq.contenedor.Contenedor;
import unq.exception.TransporteException;

import java.util.HashSet;
import java.util.Set;

public class TransporteFluvial implements UnidadDeTransporte{

    final double CAPACIDAD_MAXIMA_TONELADAS = 500;
    final double TARIFA_BASE= 80000;
    private Set<Contenedor> carga;

    public TransporteFluvial() {
        this.carga = new HashSet<>();
    }

    @Override
    public void cargar(Contenedor contenedor) {
        this.validarCarga(contenedor);
        carga.add(contenedor);
    }

    private void validarCarga(Contenedor contenedor) {
        if(superaPesoMaximo(contenedor)){
            throw new TransporteException.PesoException("Se supera el peso permitido");

        }

    }

    private double pesoCargaTotal() {
        return carga.stream().mapToDouble(Contenedor::pesoTotal).sum();
    }

    private boolean superaPesoMaximo(Contenedor contenedor) {
        return (pesoCargaTotal() + contenedor.pesoTotal()) > CAPACIDAD_MAXIMA_TONELADAS;
    }

    @Override
    public void descargar(Contenedor contenedor) {
        if (!carga.remove(contenedor)) {
            throw new TransporteException.CargaNoEncontradaException("El contenedor no se encuentra en la carga.");
        }
    }

    @Override
    public double costoTraslado(double kilometros) {
        return TARIFA_BASE + (pesoCargaTotal() * 20);
    }
}
