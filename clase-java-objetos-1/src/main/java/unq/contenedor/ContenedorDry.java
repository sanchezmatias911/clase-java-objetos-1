package unq.contenedor;

public class ContenedorDry extends Contenedor{


    public ContenedorDry(String codigo, double tara, double pesoCarga) {
        super(codigo, tara, pesoCarga);
    }

    @Override
    public double adicionalEspecifico() {
        return 0;
    }
}
