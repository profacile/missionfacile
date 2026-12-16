package be.smc.education.profacile.consultingservice.core.exception;

/**
 * Exception thrown when timesheet is not found
 */
public class TimesheetNotFoundException extends RuntimeException {
    public TimesheetNotFoundException(String message) {
        super(message);
    }

    public TimesheetNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
