package com.antcapital.loan.portal.client;

import com.antcapital.loan.portal.config.PortalProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class RestClient {

    private static final Logger log = LoggerFactory.getLogger(RestClient.class);

    private final RestTemplate restTemplate;
    private final ThreadPoolTaskExecutor restTaskExecutor;
    private final PortalProperties properties;

    public RestClient(RestTemplate restTemplate,
                      @Qualifier("restTaskExecutor") ThreadPoolTaskExecutor restTaskExecutor,
                      PortalProperties properties) {
        this.restTemplate = restTemplate;
        this.restTaskExecutor = restTaskExecutor;
        this.properties = properties;
    }

    public Optional<Map<String, Object>> findCustomer(String name, String passcode) {
        final String url = properties.getRest().getBaseUrl() + "/api/login";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<String, String>();
        form.add("name", name);
        form.add("passcode", passcode);

        final HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(form, headers);
        final ParameterizedTypeReference<Map<String, Object>> bodyType =
                new ParameterizedTypeReference<Map<String, Object>>() { };

        CompletableFuture<ResponseEntity<Map<String, Object>>> future = CompletableFuture.supplyAsync(
                new java.util.function.Supplier<ResponseEntity<Map<String, Object>>>() {
                    @Override
                    public ResponseEntity<Map<String, Object>> get() {
                        return restTemplate.exchange(url, HttpMethod.POST, request, bodyType);
                    }
                },
                restTaskExecutor);

        try {
            ResponseEntity<Map<String, Object>> response = future.get(
                    properties.getRest().getTimeoutSeconds(), TimeUnit.SECONDS);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return Optional.of(response.getBody());
            }
            log.warn("Unexpected response from rest /api/login: status={}", response.getStatusCode());
            return Optional.empty();
        } catch (TimeoutException ex) {
            future.cancel(true);
            log.warn("rest /api/login timed out after {}s for name={}",
                    properties.getRest().getTimeoutSeconds(), name);
            return Optional.empty();
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof HttpClientErrorException) {
                HttpClientErrorException httpEx = (HttpClientErrorException) cause;
                if (httpEx.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                    log.info("rest /api/login rejected credentials for name={}", name);
                    return Optional.empty();
                }
                log.warn("rest /api/login failed: status={} body={}",
                        httpEx.getStatusCode(), httpEx.getResponseBodyAsString());
                return Optional.empty();
            }
            log.error("rest /api/login execution failed for name={}", name, cause != null ? cause : ex);
            return Optional.empty();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("rest /api/login interrupted for name={}", name);
            return Optional.empty();
        }
    }
}
