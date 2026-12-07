package fr.ynov.catalogue.controller;

import fr.ynov.catalogue.dto.ProduitRequest;
import fr.ynov.catalogue.dto.ProduitResponse;
import fr.ynov.catalogue.dto.StatistiquesProduit;
import fr.ynov.catalogue.dto.StockDecrementRequest;
import fr.ynov.catalogue.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService service;

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    @GetMapping
    public PagedModel<ProduitResponse> listProducts(
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) String motCle,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        Page<ProduitResponse> produits = service.rechercher(categorie, motCle, pageable);
        return new PagedModel<>(produits);
    }

    @GetMapping("/{id}")
    public ProduitResponse getProduct(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    public ResponseEntity<ProduitResponse> createProduct(@Valid @RequestBody ProduitRequest request) {
        ProduitResponse produit = service.creer(request);
        return ResponseEntity.created(URI.create("/api/produits/" + produit.id())).body(produit);
    }

    @PutMapping("/{id}")
    public ProduitResponse replaceProduct(@PathVariable Long id, @Valid @RequestBody ProduitRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/decrementer-stock")
    public ProduitResponse decrementProductStock(@PathVariable Long id,
                                                  @Valid @RequestBody StockDecrementRequest request) {
        return service.decrementerStock(id, request.quantite());
    }

    @GetMapping("/statistiques")
    public StatistiquesProduit getProductStatistics() {
        return service.statistiques();
    }
}
