package com.example.star.rule;

import com.example.star.model.DTO;
import com.example.star.repository.RecommendationsRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class TopSaving implements RecommendationRuleSet {

    private static final UUID TOP_SAVING =
            UUID.fromString("59efc529-2fff-41af-baff-90ccd7402925");

    private static final String NAME = "Top Saving";

    private static final String TEXT = """
            Откройте свою собственную «Копилку» с нашим банком! «Копилка» — это уникальный банковский инструмент, который поможет вам легко и удобно накапливать деньги на важные цели. Больше никаких забытых чеков и потерянных квитанций — всё под контролем!
            Преимущества «Копилки»:
            Накопление средств на конкретные цели. Установите лимит и срок накопления, и банк будет автоматически переводить определенную сумму на ваш счет.
            Прозрачность и контроль. Отслеживайте свои доходы и расходы, контролируйте процесс накопления и корректируйте стратегию при необходимости.
            Безопасность и надежность. Ваши средства находятся под защитой банка, а доступ к ним возможен только через мобильное приложение или интернет-банкинг.
            Начните использовать «Копилку» уже сегодня и станьте ближе к своим финансовым целям!
             """;

    private final RecommendationsRepository repository;

    public TopSaving(RecommendationsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<DTO> evaluate(UUID userId) {
        boolean hasDebit = repository.hasProductTransactions(userId, "DEBIT");
        BigDecimal debitDeposits = repository.sumByUserAndTypes(userId, "DEBIT", "DEPOSIT");
        BigDecimal debitWithdraws = repository.sumByUserAndTypes(userId, "DEBIT", "WITHDRAW");
        BigDecimal savingDeposits = repository.sumByUserAndTypes(userId, "SAVING", "DEPOSIT");

        BigDecimal fiftyThousand = BigDecimal.valueOf(50000);

        boolean enoughDeposits = debitDeposits.compareTo(fiftyThousand) >= 0
                || savingDeposits.compareTo(fiftyThousand) >= 0;
        boolean positiveDebitBalance = debitDeposits.compareTo(debitWithdraws) > 0;

        if (hasDebit && enoughDeposits && positiveDebitBalance) {
            return Optional.of(new DTO(TOP_SAVING, NAME, TEXT));
        }

        return Optional.empty();
    }
}
