package com.sazakimaeda.selsup.client;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;


public class CrptApi {

    @Min(value = 1, message = "Request not <= 0")
    private final int requestLimit;
    private final long intervalMiliseconds;
    private final Deque<Long> timestamps;

    private final String CREATE_DOC_URL = "https://ismp.crpt.ru/api/v3";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;


    public CrptApi(TimeUnit timeUnit, int requestLimit, long interval) {
        this.requestLimit = requestLimit;
        this.intervalMiliseconds = timeUnit.toMillis(interval);
        this.timestamps = new ArrayDeque<>();
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public void create(CreateDocument request, String authToken) throws IOException, InterruptedException {
        checkRateLimit();

        String jsonRequest = objectMapper.writeValueAsString(request);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(CREATE_DOC_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken)
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequest))
                .build();


        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Unexpected response code: " + response.statusCode());
        }

        String responseBody = response.body();
        if (responseBody == null || responseBody.isBlank()) {
            throw new IOException("Empty response body");
        }

        DocumentResponse documentResponse = objectMapper.readValue(responseBody, DocumentResponse.class);
        if (documentResponse.getErrorMessage() != null) {
            throw new IOException("API Error: " + documentResponse.getErrorMessage());
        }
    }

    private synchronized void checkRateLimit() throws InterruptedException {
        long now = System.currentTimeMillis();

        while (timestamps.size() >= requestLimit) {
            long earliest = timestamps.peekFirst();
            long waitTime = earliest + intervalMiliseconds - now;

            if (waitTime <= 0) {
                timestamps.pollFirst();
            } else {
                wait(waitTime);
                now = System.currentTimeMillis();
            }
        }

        timestamps.addLast(now);
        notifyAll();
    }


    @Data
    public static class Description {
        @JsonProperty("participantInn")
        private String participantInn;
    }

    @Data
    public static class CreateDocument {

        @NotNull
        @JsonProperty("product_document")
        private String productDocument;

        @NotNull
        @JsonProperty("document_format")
        private DocumentFormat documentFormat;

        @NotNull
        @JsonProperty("signature")
        @Value("${authorization.token}")
        private String signature;

        @NotNull
        @JsonProperty("type")
        private DocumentType documentType;
    }

    @Data
    public static class IntroduceGoodsDocument {

        @JsonProperty("descriptions")
        private Description descriptions = new Description();

        @JsonProperty("doc_id")
        private String docId;

        @JsonProperty("doc_status")
        private String docStatus;

        @JsonProperty("doc_type")
        private final DocumentType documentType;

        @JsonProperty("importRequest")
        private boolean importRequest;

        @JsonProperty("owner_inn")
        private String ownerInn;

        @JsonProperty("participant_inn")
        private String participantInn;

        @JsonProperty("producer_inn")
        private String producerInn;

        @JsonProperty("production_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;

        @JsonProperty("production_type")
        private String productionType;

        @JsonProperty("products")
        private List<Products> products = new ArrayList<>();

    }

    @Data
    public static class Products {

        @JsonProperty("certificate_document")
        private String certificateDocument;

        @JsonProperty("certificate_document_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate certificateDocumentDate;

        @JsonProperty("certificate_document_number")
        private String certificateDocumentNumber;

        @JsonProperty("owner_inn")
        private String ownerInn;

        @JsonProperty("producer_inn")
        private String producerInn;

        @JsonProperty("production_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;

        @JsonProperty("tnved_code")
        private String tnvedCode;

        @JsonProperty("uit_code")
        private String uitCode;

        @JsonProperty("uitu_code")
        private String uituCode;
    }

    @Data
    public static class DocumentResponse {
        @JsonProperty("value")
        String value;
        @JsonProperty("code")
        String code;
        @JsonProperty("error_message")
        String errorMessage;
        @JsonProperty("description")
        String description;
    }

    public enum DocumentFormat {
        CSV,
        MANUAL,
        XML;
    }

    public enum DocumentType {
        LP_INTRODUCE_GOODS,
        LP_INTRODUCE_GOODS_CSV,
        LP_INTRODUCE_GOODS_XML;
    }

    public enum ProductGroup {
        CLOTHES,
        SHOES,
        TOBACCO,
        TIERS,
        ELECTRONICS,
        PHARMA,
        MILK,
        BICYCLE,
        WHEELCHAIRS;
    }
}
