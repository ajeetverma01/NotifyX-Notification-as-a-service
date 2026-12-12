package notifyx_backend.exception;

public class ApplicationAlreadyExistsException extends RuntimeException{
    public ApplicationAlreadyExistsException(String msg){
        super(msg);
    }
}
