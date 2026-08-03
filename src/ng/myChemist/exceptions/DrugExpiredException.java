package ng.myChemist.exceptions;

public class DrugExpiredException extends RuntimeException {
    public DrugExpiredException(String message) {
        super(message);
    }
}
