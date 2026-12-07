package fr.ynov.catalogue.service;

public class StockInsuffisantException extends RuntimeException {

    public StockInsuffisantException() {
        super("Stock insuffisant pour cette opération");
    }
}
