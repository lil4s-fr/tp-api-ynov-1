package fr.ynov.catalogue.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomProduit;
    private String reference;
    private BigDecimal prixUnitaire;
    private BigDecimal prixAchat;
    private int stock;
    private String categorie;
    private Instant dateCreation;

    @Enumerated(EnumType.STRING)
    private StatutProduit statut;

    @Version
    private Long version;

    public Produit() {
    }

    public Produit(String nomProduit, String reference, BigDecimal prixUnitaire, BigDecimal prixAchat,
                   int stock, String categorie, StatutProduit statut) {
        this.nomProduit = nomProduit;
        this.reference = reference;
        this.prixUnitaire = prixUnitaire;
        this.prixAchat = prixAchat;
        this.stock = stock;
        this.categorie = categorie;
        this.statut = statut;
    }

    @PrePersist
    void initialiserDateCreation() {
        if (dateCreation == null) {
            dateCreation = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getNomProduit() {
        return nomProduit;
    }

    public void setNomProduit(String nomProduit) {
        this.nomProduit = nomProduit;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public StatutProduit getStatut() {
        return statut;
    }

    public void setStatut(StatutProduit statut) {
        this.statut = statut;
    }

    public void decrementerStock(int quantite) {
        stock -= quantite;
        if (stock == 0) {
            statut = StatutProduit.EPUISE;
        }
    }
}
