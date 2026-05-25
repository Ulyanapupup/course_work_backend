package com.example.cashbackapp.controller;

import com.example.cashbackapp.model.ShoppingList;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.ShoppingListRepository;
import com.example.cashbackapp.security.user.SecurityUser;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/lists")
@CrossOrigin(origins = "http://localhost:5173")
@AllArgsConstructor
public class ShoppingListController {

    private final ShoppingListRepository shoppingListRepository;

    @GetMapping
    public List<ShoppingList> getAllLists(@AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        return shoppingListRepository.findByUserId(user.getId());
    }

    @GetMapping("/{id}")
    public ShoppingList getListById(@PathVariable Long id,
                                    @AuthenticationPrincipal SecurityUser securityUser) {
        ShoppingList list = shoppingListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Список не найден"));

        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому списку");
        }

        return list;
    }

    @PostMapping
    public ShoppingList createList(@Valid @RequestBody ShoppingList list,
                                   @AuthenticationPrincipal SecurityUser securityUser) {
        User user = securityUser.getUser();
        list.setUser(user);
        return shoppingListRepository.save(list);
    }

    @PutMapping("/{id}")
    public ShoppingList updateList(@PathVariable Long id,
                                   @Valid @RequestBody ShoppingList updatedList,
                                   @AuthenticationPrincipal SecurityUser securityUser) {
        ShoppingList list = shoppingListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Список не найден"));

        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому списку");
        }

        list.setName(updatedList.getName());
        list.setPurchaseDate(updatedList.getPurchaseDate());
        return shoppingListRepository.save(list);
    }

    @DeleteMapping("/{id}")
    public void deleteList(@PathVariable Long id,
                           @AuthenticationPrincipal SecurityUser securityUser) {
        ShoppingList list = shoppingListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Список не найден"));

        if (!list.getUser().getId().equals(securityUser.getUser().getId())) {
            throw new RuntimeException("Нет доступа к этому списку");
        }

        shoppingListRepository.deleteById(id);
    }
}