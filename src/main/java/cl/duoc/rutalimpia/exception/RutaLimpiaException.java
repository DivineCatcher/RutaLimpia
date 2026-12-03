package cl.duoc.rutalimpia.exception;

public class RutaLimpiaException extends Exception{
    public RutaLimpiaException(String message) {
        super(message);
    }

    public RutaLimpiaException(String message, Throwable cause){
        super(message, cause);
    }
}
