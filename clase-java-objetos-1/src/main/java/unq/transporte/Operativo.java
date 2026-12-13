package unq.transporte;

public class Operativo implements EstadoTransporte{

    private static final double LIMITE_KM = 1000.0;

    @Override
    public void viajar(CamionSemiRemolque camion, double kilometros) {
        camion.sumarKilometros(kilometros);
        if(camion.kilometrosAcumulados()>LIMITE_KM){
            camion.requerirRevision();
        }

    }

    @Override
    public double costoTraslado(CamionSemiRemolque transporte, double kilometros) {
        return transporte.costoBaseTraslado(kilometros);
    }
}
