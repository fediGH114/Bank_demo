package com.bank.soap;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import javax.xml.namespace.QName;

import com.bank.handler.ApiKeyClientHandler;
import com.bank.model.OrdreVirement;
import com.bank.service.SoldeInsuffisantException;
import com.bank.service.VirementService;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.handler.Handler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VirementSoapClient {

    private final String url;
    private final String apiKey;
    private volatile VirementService port;

    public VirementSoapClient(@Value("${bank.soap.url}") String url,
                              @Value("${bank.soap.api-key}") String apiKey) {
        this.url = url;
        this.apiKey = apiKey;
    }

    public String executerVirement(OrdreVirement ordre) throws SoldeInsuffisantException {
        return port().executerVirement(ordre);
    }

    @SuppressWarnings("rawtypes")
    private VirementService port() {
        VirementService local = port;
        if (local == null) {
            synchronized (this) {
                local = port;
                if (local == null) {
                    try {
                        Service service = Service.create(
                                URI.create(url + "?wsdl").toURL(),
                                new QName("http://virement.bank.com/", "VirementService"));
                        local = service.getPort(VirementService.class);
                    } catch (MalformedURLException e) {
                        throw new IllegalStateException("URL du service SOAP invalide : " + url, e);
                    }
                    List<Handler> chaine = new ArrayList<>();
                    chaine.add(new ApiKeyClientHandler(apiKey));
                    ((BindingProvider) local).getBinding().setHandlerChain(chaine);
                    port = local;
                }
            }
        }
        return local;
    }
}
