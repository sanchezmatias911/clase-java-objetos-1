package unq.contenedor;

public class ContenedorReefer extends Contenedor{

    private double temperaturaObjetivo;
    private double consumoELectrico;
    private final double PRECIO_POR_CONSUMO= 400;
    private final double CARGO_POR_MANTENIMIENTO= 5000;

    public ContenedorReefer(String codigo, double tara, double pesoCarga,double temperaturaObjetivo,double consumoELectrico) {
        super(codigo, tara, pesoCarga);
        this.temperaturaObjetivo=temperaturaObjetivo;
        this.consumoELectrico=consumoELectrico;
    }

    @Override
    public double adicionalEspecifico() {
        return (PRECIO_POR_CONSUMO * consumoELectrico) + adicionalPorTemperatura();
    }

    private double adicionalPorTemperatura() {
       return estaFrio() ? CARGO_POR_MANTENIMIENTO : 0;
    }



    private boolean estaFrio(){
        return  temperaturaObjetivo < 0;
    }


}
