package com.example.star.rule;

import com.example.star.model.DTO;
import com.example.star.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class Invest500 implements RecommendationRuleSet {

    private static final UUID INVEST_500_ID =
            UUID.fromString("147f6a0f-3b91-413b-ab99-87f081d60d5a");

    private static final String NAME = "Invest 500";

    private static final String TEXT = """
            Откройте свой путь к успеху с индивидуальным инвестиционным счетом (ИИС) от нашего банка! Воспользуйтесь налоговыми льготами и начните инвестировать с умом. Пополните счет до конца года и получите выгоду в виде вычета на взнос в следующем налоговом периоде. Не упустите возможность разнообразить свой портфель, снизить риски и следить за актуальными рыночными тенденциями. Откройте ИИС сегодня и станьте ближе к финансовой независимости!
            """;

    private final RecommendationsRepository repository;

    public Invest500(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<DTO> evaluate(UUID userId) {
        boolean hasDebit = repository.hasProductTransactions(userId, "DEBIT");
        boolean hasInvest = repository.hasProductTransactions(userId, "INVEST");
        BigDecimal savingDeposits = repository.sumByUserAndTypes(userId, "SAVING", "DEPOSIT");

        if (hasDebit && !hasInvest && savingDeposits.compareTo(BigDecimal.valueOf(1000)) > 0) {
            return Optional.of(new DTO(INVEST_500_ID, NAME, TEXT));
        }

        return Optional.empty();
    }
}
