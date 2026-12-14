package unq.transporte;

 public interface  EstadoTransporte {
    void viajar(CamionSemiRemolque transporte, double kilometros);
    double costoTraslado(CamionSemiRemolque transporte,double kilometros);
 }

