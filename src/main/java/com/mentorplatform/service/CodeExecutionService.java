
package com.mentorplatform.service;

import com.mentorplatform.dto.execution.CodeExecutionRequest;
import com.mentorplatform.dto.execution.CodeExecutionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CodeExecutionService {

    private final RestClient restClient;
    private final String apiKey;
    private final String runEndpoint;

    public CodeExecutionService(
            @Value("${onlinecompiler.api.base-url}") String baseUrl,
            @Value("${onlinecompiler.api.run-endpoint}") String runEndpoint,
            @Value("${onlinecompiler.api.key}") String apiKey
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.runEndpoint = runEndpoint;
        this.apiKey = apiKey;
    }

    public CodeExecutionResponse executeCode(
            CodeExecutionRequest request
    ) {

        String compiler = getCompilerId(request.language());

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("compiler", compiler);
        requestBody.put("code", request.code());
        requestBody.put(
                "input",
                request.input() == null ? "" : request.input()
        );

        // Limit each execution to 10 seconds.
        requestBody.put("time_limit", 10);

        try {

            CodeExecutionResponse response = restClient.post()
                    .uri(runEndpoint)
                    .header(HttpHeaders.AUTHORIZATION, apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(CodeExecutionResponse.class);

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Empty response from code execution service."
                );
            }

            return response;

        } catch (RestClientException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Code execution service is unavailable. Please try again."
            );
        }
    }

    private String getCompilerId(String language) {

        return switch (language.trim().toLowerCase()) {

            case "java" -> "openjdk-25";

            case "javascript" -> "nodejs-24";

            case "typescript" -> "typescript-deno";

            case "python" -> "python-3.14";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported programming language: " + language
            );
        };
    }
}
