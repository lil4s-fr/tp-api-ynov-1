package fr.ynov.catalogue.service;

public class ProduitNotFoundException extends RuntimeException {

    public ProduitNotFoundException(Long id) {
        super("Produit introuvable : " + id);
    }
}
