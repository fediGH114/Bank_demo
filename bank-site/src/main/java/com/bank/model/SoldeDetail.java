package com.bank.model;

public class SoldeDetail {

    private double soldeActuel;
    private double montantManquant;

    public SoldeDetail() {
    }

    public SoldeDetail(double soldeActuel, double montantManquant) {
        this.soldeActuel = soldeActuel;
        this.montantManquant = montantManquant;
    }

    public double getSoldeActuel() {
        return soldeActuel;
    }

    public void setSoldeActuel(double soldeActuel) {
        this.soldeActuel = soldeActuel;
    }

    public double getMontantManquant() {
        return montantManquant;
    }

    public void setMontantManquant(double montantManquant) {
        this.montantManquant = montantManquant;
    }
}
