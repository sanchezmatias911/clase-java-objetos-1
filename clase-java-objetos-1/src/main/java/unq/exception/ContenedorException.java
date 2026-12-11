package unq.exception;

public abstract class ContenedorException extends RuntimeException {
    public ContenedorException(String message) {
        super(message);
    }

    public static class CodigoException extends ContenedorException{

        public CodigoException(String message) {
            super(message);
        }
    }
    public static class PesoException extends ContenedorException{

        public PesoException(String message) {
            super(message);
        }
    }

    public static class PesoExcedidoException extends ContenedorException{

        public PesoExcedidoException(String message) {
            super(message);
        }
    }


}
