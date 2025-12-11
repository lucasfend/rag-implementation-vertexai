package com.rag.prjct.domain.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rag.prjct.domain.dto.RequestDTO;
import com.rag.prjct.domain.service.PayloadService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class RequestController {

    private final PayloadService payloadService;

    @PostMapping("request")
    public ResponseEntity<String> chat(@RequestBody RequestDTO request) {
        try {
            String answer = payloadService.getAnswer(request.message());

            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
