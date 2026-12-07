package fr.ynov.catalogue.dto;

import java.math.BigDecimal;

public record StatistiquesProduit(long nombreProduits, BigDecimal valeurStockAuPrixAchat) {
}
