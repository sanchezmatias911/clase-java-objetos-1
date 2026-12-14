package unq.contenedor;

import unq.exception.ContenedorException;

public abstract class Contenedor {
    private String codigo;
    private double tara;
    private double pesoCarga;

    private final double TARIFA_BASE = 10000;
    private final double PESO_POR_TONELADA = 1500;
    private final double TONELAJE_MAXIMO = 30;
    
    public Contenedor(String codigo, double tara, double pesoCarga) {
        validarContenedor(tara,pesoCarga);
        this.codigo = codigo;
        this.tara = tara;
        this.pesoCarga = pesoCarga;
    }

    private void validarContenedor(double tara, double pesoCarga) {
        if(superaPesoMaximo(tara,pesoCarga)){
            throw new ContenedorException.PesoExcedidoException("Excede el peso permitido");
        }
        if(pesoInvalido()){
            throw new ContenedorException.PesoInvalidoException("Peso invalido");
        }
    }

    private boolean pesoInvalido() {
        return tara < 0 || pesoCarga < 0;
    }

    private boolean superaPesoMaximo(double tara, double pesoCarga) {
        return (tara + pesoCarga) > TONELAJE_MAXIMO;
    }

    public final double costoDiario(){
       return TARIFA_BASE + this.costoPorPeso() + this.adicionalEspecifico();
    }

    public abstract double adicionalEspecifico();


    private double costoPorPeso() {
        return PESO_POR_TONELADA * pesoTotal();
    }

    public double pesoTotal() {
        return tara + pesoCarga;
    }
}
