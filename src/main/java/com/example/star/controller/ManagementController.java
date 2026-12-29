package com.example.star.controller;

import com.example.star.model.ServiceInfoResponse;
import com.example.star.repository.RecommendationsRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Служебный REST-контроллер для управления кешем и получения метаданных сборки сервиса.
 */
@RestController
@RequestMapping("/management")
public class ManagementController {

    private final BuildProperties buildProperties;
    private final RecommendationsRepository recommendationsRepository;

    public ManagementController(
            ObjectProvider<BuildProperties> buildPropertiesProvider,
            RecommendationsRepository recommendationsRepository
    ) {
        this.buildProperties = buildPropertiesProvider.getIfAvailable();
        this.recommendationsRepository = recommendationsRepository;
    }

    /**
     * Возвращает название и версию сервиса из метаданных сборки pom.xml.
     *
     * @return информация о сервисе
     */


    @GetMapping("/info")
    public ServiceInfoResponse getInfo() {
        if (buildProperties == null) {
            return new ServiceInfoResponse("star", "unknown");
        }
        return new ServiceInfoResponse(
                buildProperties.getName(),
                buildProperties.getVersion()
        );
    }

    /**
     * Принудительно очищает все закешированные результаты запросов по транзакциям.
     */

    @PostMapping("/clear-caches")
    public void clearCaches() {
        recommendationsRepository.clearCaches();
    }
}
