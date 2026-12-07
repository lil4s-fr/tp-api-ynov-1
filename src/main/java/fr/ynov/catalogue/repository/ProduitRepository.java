package fr.ynov.catalogue.repository;

import fr.ynov.catalogue.model.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    @Query("""
            select p from Produit p
            where (:categorie is null or lower(p.categorie) = lower(:categorie))
              and (:motCle is null or lower(p.nomProduit) like lower(concat('%', :motCle, '%')))
            """)
    Page<Produit> rechercher(@Param("categorie") String categorie,
                             @Param("motCle") String motCle,
                             Pageable pageable);

    @Query("select coalesce(sum(p.prixAchat * p.stock), 0) from Produit p")
    BigDecimal valeurStockAuPrixAchat();
}
