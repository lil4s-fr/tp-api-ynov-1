package fr.ynov.catalogue.dto;

import fr.ynov.catalogue.model.Produit;
import fr.ynov.catalogue.model.StatutProduit;

import java.math.BigDecimal;
import java.time.Instant;

public record ProduitResponse(
        Long id,
        String nomProduit,
        String reference,
        BigDecimal prixUnitaire,
        BigDecimal prixAchat,
        int stock,
        String categorie,
        Instant dateCreation,
        StatutProduit statut
) {
    public static ProduitResponse from(Produit produit) {
        return new ProduitResponse(
                produit.getId(),
                produit.getNomProduit(),
                produit.getReference(),
                produit.getPrixUnitaire(),
                produit.getPrixAchat(),
                produit.getStock(),
                produit.getCategorie(),
                produit.getDateCreation(),
                produit.getStatut()
        );
    }
}
