package unq.contenedor;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import unq.exception.ContenedorException;

import java.util.regex.Pattern;

public abstract class Contenedor {

    private static final Pattern FORMATO = Pattern.compile("[A-Z]{3}-\\d{3}");

    @Getter
    private final String codigo;
    @Getter
    private final double pesoTara;
    @Getter
    private final double pesoCarga;
    private final double TARIFA_BASE=10000;
    private final double COSTO_PESO_BASE=1500;

    // CONSTRUCTOR
    public Contenedor(@NotNull String codigo, double pesoTara, double pesoCarga) {
        this.validarContenedor(codigo, pesoTara,pesoCarga);
        this.codigo = codigo;
        this.pesoTara = pesoTara;
        this.pesoCarga = pesoCarga;
    }

    // VALIDADOR DE CONSTRUCCION
    private void validarContenedor(String codigo,double pesoTara, double pesoCarga){
        if(!FORMATO.matcher(codigo).matches()){
            throw new ContenedorException.CodigoException("Codigo invalido");
        }
        if(pesoCarga<0 || pesoTara<0){
            throw  new ContenedorException.PesoException("Los pesos de tara o carga son invalidos");
        }
        if (superaPesoMaximo(pesoCarga,pesoTara)){
            throw new ContenedorException.PesoExcedidoException("La carga supera lo permitido");
        }
    }

    private boolean superaPesoMaximo(double pesoCarga, double pesoTara) {
        return (pesoCarga + pesoTara) > 30;
    }

    //TEMPLATE METHOD: COSTO DIARIO Y REQUERIMIENTOS 1
    public final double costoDiario(){
        return TARIFA_BASE + this.costoPorPeso() + this.adicionalEspecifico();
    }

    public abstract double adicionalEspecifico();

    private double costoPorPeso() {
        return COSTO_PESO_BASE * (pesoTara + pesoCarga);
    }

    public double pesoTotal(){
        return pesoCarga + pesoTara;
    }

}
