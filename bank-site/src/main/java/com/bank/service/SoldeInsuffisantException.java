package com.bank.service;

import com.bank.model.SoldeDetail;
import jakarta.xml.ws.WebFault;


@WebFault(name = "SoldeInsuffisantFault", targetNamespace = "http://virement.bank.com/")
public class SoldeInsuffisantException extends Exception {

    private static final long serialVersionUID = 1L;

    private final SoldeDetail faultInfo;

    public SoldeInsuffisantException(String message, SoldeDetail faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public SoldeInsuffisantException(String message, SoldeDetail faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public SoldeDetail getFaultInfo() {
        return faultInfo;
    }
}
