package fr.ynov.catalogue.dto;

import fr.ynov.catalogue.model.StatutProduit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProduitRequest(
        @NotBlank String nomProduit,
        @NotBlank String reference,
        @NotNull @DecimalMin("0.0") @Digits(integer = 10, fraction = 2) BigDecimal prixUnitaire,
        @NotNull @DecimalMin("0.0") @Digits(integer = 10, fraction = 2) BigDecimal prixAchat,
        @NotNull @PositiveOrZero Integer stock,
        @NotBlank String categorie,
        @NotNull StatutProduit statut
) {
}
