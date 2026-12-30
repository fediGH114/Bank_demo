package com.bank.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;

@XmlRootElement(name = "virement")
@XmlAccessorType(XmlAccessType.FIELD)
public class OrdreVirement {

    @XmlAttribute(name = "reference")
    private String reference;

    private String ibanSource;

    private String ibanDestinataire;

    private double montant;

    @XmlTransient
    private String codeSecretIntern;

    public OrdreVirement() {
    }

    public OrdreVirement(String reference, String ibanSource, String ibanDestinataire,
                         double montant, String codeSecretIntern) {
        this.reference = reference;
        this.ibanSource = ibanSource;
        this.ibanDestinataire = ibanDestinataire;
        this.montant = montant;
        this.codeSecretIntern = codeSecretIntern;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getIbanSource() {
        return ibanSource;
    }

    public void setIbanSource(String ibanSource) {
        this.ibanSource = ibanSource;
    }

    public String getIbanDestinataire() {
        return ibanDestinataire;
    }

    public void setIbanDestinataire(String ibanDestinataire) {
        this.ibanDestinataire = ibanDestinataire;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getCodeSecretIntern() {
        return codeSecretIntern;
    }

    public void setCodeSecretIntern(String codeSecretIntern) {
        this.codeSecretIntern = codeSecretIntern;
    }
}
