package com.example.star.bot;

import com.example.star.model.ApiResult;
import com.example.star.model.DTO;
import com.example.star.model.UserInfo;
import com.example.star.repository.UsersRepository;
import com.example.star.service.RecommendationService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Компонент интеграции с Telegram Bot API.
 * Обрабатывает команду приветствия и выдаёт персональные рекомендации пользователям по их логину.
 */

@Component
public class RecommendationTelegramBot {

    private final String token;
    private final UsersRepository usersRepository;
    private final RecommendationService recommendationService;
    private TelegramBot bot;

    public RecommendationTelegramBot(
            @Value("${telegram.bot.token:}") String token,
            UsersRepository usersRepository,
            RecommendationService recommendationService) {
        this.token = token;
        this.usersRepository = usersRepository;
        this.recommendationService = recommendationService;
    }

    /**
     * Инициализирует подключение к Telegram Bot API и регистрирует обработчик входящих сообщений.
     */
    @PostConstruct
    public void init() {
        if (token == null || token.isBlank()) {
            return;
        }
        bot = new TelegramBot(token);
        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if (update.message() != null && update.message().text() != null) {
                    handleMessage(update.message().chat().id(), update.message().text().trim());
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

    /**
     * Корректно завершает работу слушателя обновлений Telegram при остановке приложения.
     */
    @PreDestroy
    public void shutdown() {
        if (bot != null) {
            bot.shutdown();
        }
    }

    private void handleMessage(long chatId, String text) {
        if (text.startsWith("/recommend ")) {
            String username = text.substring("/recommend ".length()).trim();
            if (username.isEmpty()) {
                sendText(chatId, "Пользователь не найден");
                return;
            }
            sendRecommendations(chatId, username);
        } else {
            sendHelp(chatId);
        }
    }

    private void sendHelp(long chatId) {
        String helpText = """
                Добро пожаловать в сервис персональных рекомендаций банка «Стар»!
                Чтобы получить подборку продуктов, отправьте команду:
                /recommend <username>
                """;
        sendText(chatId, helpText);
    }

    private void sendRecommendations(long chatId, String username) {
        Optional<UserInfo> userOpt = usersRepository.findUniqueUserByUsername(username);
        if (userOpt.isEmpty()) {
            sendText(chatId, "Пользователь не найден");
            return;
        }

        UserInfo user = userOpt.get();
        ApiResult<DTO> result = recommendationService.getRecommendations(user.id());

        StringBuilder sb = new StringBuilder();
        sb.append("Здравствуйте ")
                .append(user.firstName())
                .append(" ")
                .append(user.lastName())
                .append("\nНовые продукты для вас:\n");

        if (result.recommendations().isEmpty()) {
            sb.append("Подходящих продуктов пока нет.");
        } else {
            for (DTO product : result.recommendations()) {
                sb.append("\n• ")
                        .append(product.getName())
                        .append("\n")
                        .append(product.getText())
                        .append("\n");
            }
        }

        sendText(chatId, sb.toString());
    }

    private void sendText(long chatId, String text) {
        if (bot != null) {
            bot.execute(new SendMessage(chatId, text));
        }
    }
}
