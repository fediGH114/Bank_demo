package com.bank.handler;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

import javax.xml.namespace.QName;

import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPConstants;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;
import jakarta.xml.ws.soap.SOAPFaultException;
import org.w3c.dom.NodeList;

public class AuditSecurityHandler implements SOAPHandler<SOAPMessageContext> {

    public static final String SEC_NS = "http://security.bank.com/";
    public static final String MSG_PLAFOND =
            "Plafond réglementaire de 10 000 EUR dépassé : validation manuelle requise";
    public static final String CODE_UNAUTHORIZED = "Client.Unauthorized";

    private static final String API_KEY_PAR_DEFAUT = "BANK-TOKEN-999";
    private static final double PLAFOND_REGLEMENTAIRE = 10000.0;

    private final String apiKeyAttendue;

    public AuditSecurityHandler() {
        String env = System.getenv("BANK_SOAP_APIKEY");
        this.apiKeyAttendue = (env == null || env.isBlank()) ? API_KEY_PAR_DEFAUT : env;
    }

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean sortant = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (sortant != null && sortant) {
            return true;
        }

        try {
            SOAPMessage message = context.getMessage();
            verifierApiKey(message);
            verifierPlafond(message);
        } catch (SOAPException e) {
            throw new RuntimeException("Erreur de lecture du message SOAP", e);
        }
        return true;
    }

    private void verifierApiKey(SOAPMessage message) throws SOAPException {
        String valeur = null;

        SOAPHeader header = message.getSOAPHeader();
        if (header != null) {
            Iterator<?> it = header.getChildElements(new QName(SEC_NS, "ApiKey"));
            if (it.hasNext()) {
                SOAPElement apiKey = (SOAPElement) it.next();
                valeur = apiKey.getTextContent();
            }
        }

        if (valeur == null || !apiKeyAttendue.equals(valeur.trim())) {
            throw faute(
                    new QName(SOAPConstants.URI_NS_SOAP_1_1_ENVELOPE, CODE_UNAUTHORIZED),
                    "ApiKey absente ou invalide");
        }
    }

    private void verifierPlafond(SOAPMessage message) throws SOAPException {
        SOAPBody body = message.getSOAPBody();
        NodeList noeuds = body.getElementsByTagNameNS("*", "montant");
        if (noeuds.getLength() == 0) {
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(noeuds.item(0).getTextContent().trim());
        } catch (NumberFormatException e) {
            return;
        }

        if (montant > PLAFOND_REGLEMENTAIRE) {
            throw faute(
                    new QName(SOAPConstants.URI_NS_SOAP_1_1_ENVELOPE, "Client"),
                    MSG_PLAFOND);
        }
    }

    private SOAPFaultException faute(QName code, String message) {
        try {
            SOAPFault fault = SOAPFactory.newInstance().createFault(message, code);
            return new SOAPFaultException(fault);
        } catch (SOAPException e) {
            throw new RuntimeException("Impossible de creer le SOAP Fault", e);
        }
    }

    @Override
    public Set<QName> getHeaders() {
        return Collections.emptySet();
    }

    @Override
    public boolean handleFault(SOAPMessageContext context) {
        return true;
    }

    @Override
    public void close(MessageContext context) {
        // rien a liberer
    }
}
