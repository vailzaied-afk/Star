package com.example.star.controller;

import com.example.star.model.DynamicRuleDto;
import com.example.star.model.DynamicRuleListResponse;
import com.example.star.model.RuleStatsResponse;
import com.example.star.service.DynamicRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST-контроллер для создания, просмотра, удаления динамических правил
 * и получения статистики их срабатываний.
 */
@RestController
@RequestMapping("/rule")
public class DynamicRuleController {
    private final DynamicRuleService service;

    public DynamicRuleController(DynamicRuleService service) {
        this.service = service;
    }

    /**
     * Создаёт новое динамическое правило рекомендаций.
     *
     * @param rule данные нового правила
     * @return созданное правило со статусом 200 OK
     */

    @PostMapping
    public ResponseEntity<DynamicRuleDto> create(@RequestBody DynamicRuleDto rule) {
        DynamicRuleDto created = service.create(rule);
        return ResponseEntity.status(HttpStatus.valueOf(200)).body(created);
    }

    /**
     * Возвращает все сохранённые динамические правила.
     *
     * @return обёртка со списком всех правил
     */

    @GetMapping
    public DynamicRuleListResponse getAll() {
        return new DynamicRuleListResponse(service.getAll());
    }

    /**
     * Удаляет динамическое правило по идентификатору продукта.
     *
     * @param id идентификатор продукта (product_id)
     * @return пустой ответ со статусом 204 No Content
     */
    @DeleteMapping("/{product_id}")
    public ResponseEntity<Void> delete(@PathVariable("product_id") UUID id) {
        service.deleteByProductId(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Возвращает статистику срабатываний всех динамических правил.
     *
     * @return список правил с количеством их срабатываний
     */

    @GetMapping("/stats")
    public RuleStatsResponse getStats() {
        return service.getStats();
    }


}
