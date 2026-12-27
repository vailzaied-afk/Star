package com.example.star.controller;
import com.example.star.model.DynamicRuleDto;
import com.example.star.model.DynamicRuleListResponse;
import com.example.star.model.RuleStatsResponse;
import com.example.star.repository.RecommendationsRepository;
import com.example.star.service.DynamicRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/rule")
public class DynamicRuleController {
    private final DynamicRuleService service;

    public DynamicRuleController(DynamicRuleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<DynamicRuleDto> create(@RequestBody DynamicRuleDto rule) {
        DynamicRuleDto created = service.create(rule);
        return ResponseEntity.status(HttpStatus.valueOf(200)).body(created);
    }

    @GetMapping
    public DynamicRuleListResponse getAll() {
        return new DynamicRuleListResponse(service.getAll());
    }

    @DeleteMapping("/{product_id}")
    public ResponseEntity<Void> delete(@PathVariable("product_id") UUID id) {
        service.deleteByProductId(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/stats")
    public RuleStatsResponse getStats() {
        return service.getStats();
    }


}
