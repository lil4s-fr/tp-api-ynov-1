package fr.ynov.catalogue.service;

import fr.ynov.catalogue.dto.ProduitRequest;
import fr.ynov.catalogue.dto.ProduitResponse;
import fr.ynov.catalogue.dto.StatistiquesProduit;
import fr.ynov.catalogue.model.Produit;
import fr.ynov.catalogue.model.StatutProduit;
import fr.ynov.catalogue.repository.ProduitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProduitService {

    private final ProduitRepository repo;

    public ProduitService(ProduitRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Page<ProduitResponse> rechercher(String categorie, String motCle, Pageable pageable) {
        return repo.rechercher(categorie, motCle, pageable).map(ProduitResponse::from);
    }

    @Transactional(readOnly = true)
    public ProduitResponse trouver(Long id) {
        return ProduitResponse.from(trouverEntite(id));
    }

    @Transactional
    public ProduitResponse creer(ProduitRequest request) {
        Produit produit = new Produit(
                request.nomProduit(),
                request.reference(),
                request.prixUnitaire(),
                request.prixAchat(),
                request.stock(),
                request.categorie(),
                request.statut()
        );
        return ProduitResponse.from(repo.save(produit));
    }

    @Transactional
    public ProduitResponse modifier(Long id, ProduitRequest request) {
        Produit produit = trouverEntite(id);
        produit.setNomProduit(request.nomProduit());
        produit.setReference(request.reference());
        produit.setPrixUnitaire(request.prixUnitaire());
        produit.setPrixAchat(request.prixAchat());
        produit.setStock(request.stock());
        produit.setCategorie(request.categorie());
        produit.setStatut(request.statut());
        return ProduitResponse.from(repo.save(produit));
    }

    @Transactional
    public void supprimer(Long id) {
        repo.delete(trouverEntite(id));
    }

    @Transactional
    public ProduitResponse decrementerStock(Long id, int quantite) {
        Produit produit = trouverEntite(id);
        if (produit.getStock() < quantite) {
            throw new StockInsuffisantException();
        }
        produit.decrementerStock(quantite);
        return ProduitResponse.from(repo.save(produit));
    }

    @Transactional(readOnly = true)
    public StatistiquesProduit statistiques() {
        return new StatistiquesProduit(repo.count(), repo.valeurStockAuPrixAchat());
    }

    private Produit trouverEntite(Long id) {
        return repo.findById(id).orElseThrow(() -> new ProduitNotFoundException(id));
    }
}
