package be.profacile.missionfacile.rest.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ConsultantResponse(
        Long id,
        String email,
        String nom,
        String prenom,
        BigDecimal tjm,
        LocalDate disponibleLe,
        List<String> competences
) {}
