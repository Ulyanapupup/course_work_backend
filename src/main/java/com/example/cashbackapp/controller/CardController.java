package com.example.cashbackapp.controller;

import com.example.cashbackapp.model.Card;
import com.example.cashbackapp.model.Cashback;
import com.example.cashbackapp.model.Category;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.CardRepository;
import com.example.cashbackapp.repository.CashbackRepository;
import com.example.cashbackapp.repository.CategoryRepository;
import com.example.cashbackapp.security.user.SecurityUser;
import com.example.cashbackapp.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
public class CardController {

    private final CardRepository cardRepository;
    private final CashbackRepository cashbackRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    // GET /api/cards - получить ТОЛЬКО карты текущего пользователя
    @GetMapping
    public List<Card> getAllCards(@AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        return cardRepository.findByUserId(user.getId());
    }

    // POST /api/cards - создать карту для текущего пользователя
    @PostMapping
    public Card createCard(@Valid @RequestBody Card card,
                           @AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        card.setUser(user);
        return cardRepository.save(card);
    }

    // PUT /api/cards/{id} - обновить карту (с проверкой владельца)
    @PutMapping("/{id}")
    public Card updateCard(@PathVariable Long id,
                           @Valid @RequestBody Card updatedCard,
                           @AuthenticationPrincipal SecurityUser securityUser) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));

        // Проверка: карта принадлежит текущему пользователю
        if (!card.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этой карте");
        }

        card.setName(updatedCard.getName());
        return cardRepository.save(card);
    }

    // DELETE /api/cards/{id} - удалить карту
    @DeleteMapping("/{id}")
    public void deleteCard(@PathVariable Long id,
                           @AuthenticationPrincipal SecurityUser securityUser) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));

        if (!card.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этой карте");
        }

        cardRepository.deleteById(id);
    }

    // POST /api/cards/{id}/cashbacks - добавить кешбэк
    @PostMapping("/{id}/cashbacks")
    public Cashback addCashback(@PathVariable Long id,
                                @Valid @RequestBody Cashback cashbackData,
                                @AuthenticationPrincipal SecurityUser securityUser) {

        System.out.println("Card ID: " + id);
        System.out.println("Percent: " + cashbackData.getPercent());
        System.out.println("Category ID: " + (cashbackData.getCategory() != null ? cashbackData.getCategory().getId() : "null"));

        try {
            Card card = cardRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Карта не найдена"));

            if (!card.getUser().getId().equals(securityUser.getUser().getId())) {
                throw new RuntimeException("Нет доступа к этой карте");
            }

            Category category = categoryRepository.findById(cashbackData.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Категория не найдена"));

            Cashback cashback = new Cashback();
            cashback.setCard(card);
            cashback.setCategory(category);
            cashback.setPercent(cashbackData.getPercent());
            cashback.setType(cashbackData.getType());
            cashback.setConversionRate(cashbackData.getConversionRate());
            cashback.setWeekDay(cashbackData.getWeekDay());
            cashback.setStartDate(cashbackData.getStartDate());
            cashback.setEndDate(cashbackData.getEndDate());

            Cashback saved = cashbackRepository.save(cashback);
            System.out.println("Saved successfully: " + saved);
            return saved;
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PutMapping("/cashbacks/{cashbackId}")
    public Cashback updateCashback(@PathVariable Long cashbackId,
                                   @Valid @RequestBody Cashback cashbackData,
                                   @AuthenticationPrincipal SecurityUser securityUser) {
        Cashback cashback = cashbackRepository.findById(cashbackId)
                .orElseThrow(() -> new RuntimeException("Кешбэк не найден"));

        Card card = cashback.getCard();
        if (!card.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этой карте");
        }

        Category category = categoryRepository.findById(cashbackData.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        cashback.setPercent(cashbackData.getPercent());
        cashback.setCategory(category);
        cashback.setType(cashbackData.getType());
        cashback.setConversionRate(cashbackData.getConversionRate());
        cashback.setWeekDay(cashbackData.getWeekDay());
        cashback.setStartDate(cashbackData.getStartDate());
        cashback.setEndDate(cashbackData.getEndDate());

        return cashbackRepository.save(cashback);
    }

    @DeleteMapping("/cashbacks/{cashbackId}")
    public void deleteCashback(@PathVariable Long cashbackId,
                               @AuthenticationPrincipal SecurityUser securityUser) {
        Cashback cashback = cashbackRepository.findById(cashbackId)
                .orElseThrow(() -> new RuntimeException("Кешбэк не найден"));

        Card card = cashback.getCard();
        if (!card.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этой карте");
        }

        cashbackRepository.deleteById(cashbackId);
    }
}