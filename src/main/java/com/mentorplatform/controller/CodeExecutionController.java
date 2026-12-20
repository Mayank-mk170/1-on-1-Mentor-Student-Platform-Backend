
package com.mentorplatform.controller;

import com.mentorplatform.dto.execution.CodeExecutionRequest;
import com.mentorplatform.dto.execution.CodeExecutionResponse;
import com.mentorplatform.service.CodeExecutionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/code")
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;

    public CodeExecutionController(
            CodeExecutionService codeExecutionService
    ) {
        this.codeExecutionService = codeExecutionService;
    }

    @PostMapping("/execute")
    public ResponseEntity<CodeExecutionResponse> executeCode(
            @Valid @RequestBody CodeExecutionRequest request
    ) {

        CodeExecutionResponse response =
                codeExecutionService.executeCode(request);

        return ResponseEntity.ok(response);
    }
}
