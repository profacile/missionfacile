package be.profacile.missionfacile.rest.error;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.AuthentificationException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail routeAbsente(NoResourceFoundException e) {
        return problem(404, "Route introuvable");
    }

    @ExceptionHandler(AuthentificationException.class)
    public ProblemDetail authentification(AuthentificationException e) {
        return problem(401, "Identifiants invalides");
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail absent(RessourceIntrouvableException e) {
        return problem(404, e.getMessage());
    }

    @ExceptionHandler(AccesInterditException.class)
    public ProblemDetail interdit(AccesInterditException e) {
        return problem(403, e.getMessage());
    }

    @ExceptionHandler(ConflitMetierException.class)
    public ProblemDetail conflit(ConflitMetierException e) {
        return problem(409, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrite(DataIntegrityViolationException e) {
        return problem(409, "Conflit avec les données existantes");
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        IllegalArgumentException.class
    })
    public ProblemDetail invalide(Exception e) {
        return problem(400, "Requête invalide : vérifier les champs et leur format");
    }

    private ProblemDetail problem(int status, String detail) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail);
    }
}
