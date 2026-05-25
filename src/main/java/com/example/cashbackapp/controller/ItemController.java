package com.example.cashbackapp.controller;

import com.example.cashbackapp.model.Category;
import com.example.cashbackapp.model.Item;
import com.example.cashbackapp.model.ShoppingList;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.CategoryRepository;
import com.example.cashbackapp.repository.ItemRepository;
import com.example.cashbackapp.repository.ShoppingListRepository;
import com.example.cashbackapp.security.user.SecurityUser;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
public class ItemController {

    private final ShoppingListRepository shoppingListRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @PostMapping("/{listId}")
    public Item addItem(@PathVariable Long listId,
                        @Valid @RequestBody ItemRequest itemRequest,
                        @AuthenticationPrincipal SecurityUser securityUser) {
        System.out.println("=== ADD ITEM ===");
        System.out.println("listId: " + listId);
        System.out.println("name: " + itemRequest.getName());
        System.out.println("categoryId: " + itemRequest.getCategoryId());

        ShoppingList list = shoppingListRepository.findById(listId)
                .orElseThrow(() -> new RuntimeException("Список не найден"));

        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому списку");
        }

        Category category = categoryRepository.findById(itemRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Категория не найдена: " + itemRequest.getCategoryId()));

        Item item = new Item();
        item.setName(itemRequest.getName());
        item.setShoppingList(list);
        item.setCategory(category);

        return itemRepository.save(item);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable Long id,
                           @AuthenticationPrincipal SecurityUser securityUser) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        ShoppingList list = item.getShoppingList();
        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому товару");
        }

        itemRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public Item updateItem(@PathVariable Long id,
                           @Valid @RequestBody ItemRequest itemRequest,
                           @AuthenticationPrincipal SecurityUser securityUser) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        ShoppingList list = item.getShoppingList();
        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому товару");
        }

        Category category = categoryRepository.findById(itemRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        item.setName(itemRequest.getName());
        item.setCategory(category);

        return itemRepository.save(item);
    }

    // ВНУТРЕННИЙ КЛАСС С АННОТАЦИЕЙ @Data
    @Data
    static class ItemRequest {
        @jakarta.validation.constraints.NotBlank(message = "Название товара обязательно")
        private String name;

        @jakarta.validation.constraints.NotNull(message = "ID категории обязателен")
        private Long categoryId;
    }
}