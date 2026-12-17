package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.rest.dto.request.*;

import jakarta.validation.*;

import org.junit.jupiter.api.*;

class ContratsDtoTest {
    static ValidatorFactory factory;
    static Validator validator;

    @BeforeAll
    static void validation() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fermer() {
        factory.close();
    }

    @Test
    void creationOffreExigeUneDureeEtUnMontantValides() {
        var r =
                new CreationOffreRequest(
                        "",
                        "Description",
                        "Ville",
                        0,
                        new java.math.BigDecimal("-1"),
                        java.util.Set.of());
        assertFalse(validator.validate(r).isEmpty());
    }
}
