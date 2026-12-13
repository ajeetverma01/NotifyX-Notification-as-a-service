package notifyx_backend.exception;

public class ApiKeyNotFoundException extends RuntimeException{
    public ApiKeyNotFoundException(String msg){
        super(msg);
    }
}
