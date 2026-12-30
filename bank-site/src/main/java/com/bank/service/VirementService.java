package com.bank.service;

import com.bank.model.OrdreVirement;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;


@WebService(name = "VirementService", targetNamespace = "http://virement.bank.com/")
public interface VirementService {

    @WebMethod
    @WebResult(name = "statutTransaction")
    String executerVirement(@WebParam(name = "demandeVirement") OrdreVirement ordre)
            throws SoldeInsuffisantException;
}
