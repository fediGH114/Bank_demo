package com.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.bank.core.TransferService;
import com.bank.model.OrdreVirement;
import jakarta.jws.HandlerChain;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

@Component
@WebService(
        endpointInterface = "com.bank.service.VirementService",
        targetNamespace = "http://virement.bank.com/",
        serviceName = "VirementService")
@HandlerChain(file = "handler-chain.xml")
public class VirementServiceImpl implements VirementService {

    private final TransferService transferService;

    public VirementServiceImpl(TransferService transferService) {
        this.transferService = transferService;
    }

    @Override
    public String executerVirement(OrdreVirement ordre) throws SoldeInsuffisantException {
        BigDecimal montant = BigDecimal.valueOf(ordre.getMontant()).setScale(2, RoundingMode.HALF_UP);
        transferService.execute(
                ordre.getReference(), ordre.getIbanSource(), ordre.getIbanDestinataire(), montant);
        return "VIREMENT_ACCEPTE_" + ordre.getReference();
    }
}
