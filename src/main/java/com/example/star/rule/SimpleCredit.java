package com.example.star.rule;

import com.example.star.model.DTO;
import com.example.star.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class SimpleCredit implements RecommendationRuleSet {

    private static final UUID SIMPLE_CREDIT_ID =
            UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f");

    private static final String NAME = "Простой кредит";

    private static final String TEXT = """
            Откройте мир выгодных кредитов с нами! Ищете способ быстро и без лишних хлопот получить нужную сумму? 
            Тогда наш выгодный кредит — именно то, что вам нужно! 
            Мы предлагаем низкие процентные ставки, гибкие условия и индивидуальный подход к каждому клиенту. 
            Почему выбирают нас: Быстрое рассмотрение заявки. 
            Мы ценим ваше время, поэтому процесс рассмотрения заявки занимает всего несколько часов. 
            Удобное оформление. Подать заявку на кредит можно онлайн на нашем сайте или в мобильном приложении. 
            Широкий выбор кредитных продуктов. Мы предлагаем кредиты на различные цели: покупку недвижимости, автомобиля, образование, лечение и многое другое.
            Не упустите возможность воспользоваться выгодными условиями кредитования от нашей компании!
            """;

    private final RecommendationsRepository repository;

    public SimpleCredit(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<DTO> evaluate(UUID userId) {
        boolean hasCredit = repository.hasProductTransactions(userId, "CREDIT");
        BigDecimal debitDeposits = repository.sumByUserAndTypes(userId, "DEBIT", "DEPOSIT");
        BigDecimal debitWithdraws = repository.sumByUserAndTypes(userId, "DEBIT", "WITHDRAW");

        boolean positiveDebitBalance = debitDeposits.compareTo(debitWithdraws) > 0;
        boolean bigWithdraws = debitWithdraws.compareTo(BigDecimal.valueOf(100000)) > 0;

        if (!hasCredit && positiveDebitBalance && bigWithdraws) {
            return Optional.of(new DTO(SIMPLE_CREDIT_ID, NAME, TEXT));
        }

        return Optional.empty();
    }
}
