package com.example.featuretoggle.controller;

import com.example.featuretoggle.dto.CreateFeatureFlagRequest;
import com.example.featuretoggle.dto.FeatureFlagResponse;
import com.example.featuretoggle.dto.FlagEvaluationResponse;
import com.example.featuretoggle.dto.UpdateFeatureFlagRequest;
import com.example.featuretoggle.service.FeatureFlagService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flags")
public class FeatureFlagController {

    private final FeatureFlagService service;

    public FeatureFlagController(FeatureFlagService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeatureFlagResponse create(@Valid @RequestBody CreateFeatureFlagRequest request) {
        return service.create(request);
    }

    @GetMapping
    public PagedModel<FeatureFlagResponse> list(Pageable pageable) {
        return new PagedModel<>(service.list(pageable));
    }

    @GetMapping("/{key}")
    public FeatureFlagResponse get(@PathVariable String key) {
        return service.getByKey(key);
    }

    @PutMapping("/{key}")
    public FeatureFlagResponse update(@PathVariable String key, @Valid @RequestBody UpdateFeatureFlagRequest request) {
        return service.update(key, request);
    }

    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String key) {
        service.delete(key);
    }

    @PatchMapping("/{key}/toggle")
    public FeatureFlagResponse toggle(@PathVariable String key) {
        return service.toggle(key);
    }

    @GetMapping("/{key}/evaluate")
    public FlagEvaluationResponse evaluate(@PathVariable String key, @RequestParam(required = false) String userId) {
        return service.evaluate(key, userId);
    }
}
