package com.bank.soap;

import com.bank.service.VirementServiceImpl;
import jakarta.annotation.PreDestroy;
import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class SoapEndpointPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(SoapEndpointPublisher.class);

    private final VirementServiceImpl service;
    private final String url;
    private Endpoint endpoint;

    public SoapEndpointPublisher(VirementServiceImpl service, @Value("${bank.soap.url}") String url) {
        this.service = service;
        this.url = url;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void publish() {
        endpoint = Endpoint.publish(url, service);
        LOG.info("Service SOAP publie : {}?wsdl", url);
    }

    @PreDestroy
    public void stop() {
        if (endpoint != null) {
            endpoint.stop();
        }
    }
}
