package lab3.car.input;

public class InvalidCarException extends Exception {
    public InvalidCarException(String reason) {
        super(reason);
    }
}
