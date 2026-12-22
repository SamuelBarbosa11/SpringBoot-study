package com.example.foxrescue.fox.api;

import com.example.foxrescue.fox.dto.CreateFoxRequest;
import com.example.foxrescue.fox.dto.FoxResponse;
import com.example.foxrescue.fox.service.FoxService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/foxes")
public class FoxController {

    private final FoxService foxService;

    public FoxController(FoxService foxService) {
        this.foxService = foxService;
    }

    @PostMapping
    public ResponseEntity<FoxResponse> register(@Valid @RequestBody CreateFoxRequest request) {
        FoxResponse created = foxService.register(request);
        return ResponseEntity.created(URI.create("/api/foxes/" + created.id())).body(created);
    }

    @GetMapping
    public List<FoxResponse> findAll() {
        return foxService.findAll();
    }

    @GetMapping("/{id}")
    public FoxResponse findById(@PathVariable Long id) {
        return foxService.findById(id);
    }
}
