package exception;

// Excepción de la aplicación que conserva la causa del error.
public class AppException extends Exception
{

    public AppException(String mensaje, Throwable causa)
    {
        super(mensaje, causa);
    }

    public AppException(String mensaje)
    {
        super(mensaje);
    }
}
