package com.bank.handler;

import java.util.Collections;
import java.util.Set;

import javax.xml.namespace.QName;

import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

public class ApiKeyClientHandler implements SOAPHandler<SOAPMessageContext> {

    private final String apiKey;

    public ApiKeyClientHandler(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean sortant = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (sortant != null && sortant) {
            try {
                SOAPMessage message = context.getMessage();
                SOAPEnvelope envelope = message.getSOAPPart().getEnvelope();
                SOAPHeader header = envelope.getHeader();
                if (header == null) {
                    header = envelope.addHeader();
                }
                SOAPElement element = header.addChildElement("ApiKey", "sec", AuditSecurityHandler.SEC_NS);
                element.addTextNode(apiKey);
                message.saveChanges();
            } catch (SOAPException e) {
                throw new RuntimeException("Impossible d'ajouter l'ApiKey a la requete", e);
            }
        }
        return true;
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
    }
}
