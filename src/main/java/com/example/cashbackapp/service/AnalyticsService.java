package com.example.cashbackapp.service;

import com.example.cashbackapp.model.*;
import com.example.cashbackapp.repository.CardRepository;
import com.example.cashbackapp.repository.CategoryMappingRepository;
import com.example.cashbackapp.repository.ShoppingListRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnalyticsService {

    private final ShoppingListRepository shoppingListRepository;
    private final CardRepository cardRepository;
    private final CategoryMappingRepository categoryMappingRepository;

    public AnalyticsService(ShoppingListRepository shoppingListRepository,
                            CardRepository cardRepository,
                            CategoryMappingRepository categoryMappingRepository) {
        this.shoppingListRepository = shoppingListRepository;
        this.cardRepository = cardRepository;
        this.categoryMappingRepository = categoryMappingRepository;
    }

    public List<AnalysisResult> analyze(List<Long> listIds, Long userId) {

        List<Item> items = getAllItems(listIds, userId);

        LocalDate purchaseDate = getPurchaseDateFromLists(listIds, userId);
        Integer weekDay = purchaseDate != null ? purchaseDate.getDayOfWeek().getValue() : null;

        List<AnalysisResult> results = new ArrayList<>();

        for (Item item : items) {

            List<CategoryMapping> mappings = categoryMappingRepository.findByProductCategoryId(item.getCategory().getId());
            List<Card> cards = cardRepository.findByUserId(userId);

            double bestPercent = 0;
            String bestCardName = "Нет подходящей карты";
            String bestConditionDesc = null;
            boolean bestIsSpecialActive = false;

            // Будущие особые кешбэки - только те, которые НЕ активны сейчас
            List<FutureSpecialOffer> futureSpecialOffers = new ArrayList<>();

            for (Card card : cards) {
                for (Cashback cashback : card.getCashbacks()) {

                    // "Кешбэк на всё"
                    if (cashback.getCategory().getName().equals("Кешбэк на всё")) {
                        double percent = cashback.getPercent();
                        if (percent > bestPercent) {
                            bestPercent = percent;
                            bestCardName = card.getName();
                            bestConditionDesc = null;
                            bestIsSpecialActive = false;
                        }
                        continue;
                    }

                    for (CategoryMapping mapping : mappings) {
                        if (cashback.getCategory().getId().equals(mapping.getCashbackCategory().getId())) {
                            double effectivePercent = calculateEffectivePercent(cashback, purchaseDate, weekDay);
                            boolean isActiveNow = isSpecialActiveNow(cashback, purchaseDate, weekDay);
                            boolean willBeActiveInFuture = isSpecialOfferFuture(cashback, purchaseDate);

                            // Запоминаем будущие особые кешбэки - только если НЕ активны сейчас
                            if (cashback.getType() == CashbackType.SPECIAL && !isActiveNow && willBeActiveInFuture && cashback.getPercent() > 0) {
                                futureSpecialOffers.add(new FutureSpecialOffer(
                                        card.getName(),
                                        cashback.getPercent(),
                                        getSpecialOfferInfo(cashback, cashback.getPercent(), false)
                                ));
                            }

                            // Выбираем лучший кешбэк
                            if (effectivePercent > bestPercent) {
                                bestPercent = effectivePercent;
                                bestCardName = card.getName();
                                bestIsSpecialActive = (cashback.getType() == CashbackType.SPECIAL && isActiveNow);

                                if (bestIsSpecialActive) {
                                    // Активный особый кешбэк
                                    bestConditionDesc = getSpecialOfferInfo(cashback, effectivePercent, true);
                                } else if (cashback.getType() == CashbackType.POINTS) {
                                    // Баллы - показываем пояснение
                                    bestConditionDesc = getPointsDescription(cashback, effectivePercent);
                                } else {
                                    // Обычный кешбэк или будущий особый - НИКАКОГО ОПИСАНИЯ
                                    bestConditionDesc = null;
                                }
                            }
                        }
                    }
                }
            }

            // Если не нашли - ищем "Кешбэк на всё"
            if (bestPercent == 0) {
                for (Card card : cards) {
                    for (Cashback cashback : card.getCashbacks()) {
                        if (cashback.getCategory().getName().equals("Кешбэк на всё")) {
                            bestPercent = cashback.getPercent();
                            bestCardName = card.getName();
                            bestConditionDesc = null;
                            bestIsSpecialActive = false;
                            break;
                        }
                    }
                }
            }

            // Если выбранный кешбэк - активный особый, удаляем его из будущих советов
            if (bestIsSpecialActive) {
                futureSpecialOffers.clear();
            }

            AnalysisResult result = new AnalysisResult(
                    item.getName(),
                    item.getCategory().getName(),
                    bestCardName,
                    bestPercent,
                    bestConditionDesc,
                    purchaseDate
            );

            // Советы по будущим особым кешбэкам - только если не активен сейчас
            String futureAdvice = getFutureSpecialAdvice(futureSpecialOffers, bestPercent);
            result.setFutureSpecialAdvice(futureAdvice);

            results.add(result);
        }
        return results;
    }

    // Проверка, активен ли SPECIAL кешбэк в текущую дату
    private boolean isSpecialActiveNow(Cashback cashback, LocalDate purchaseDate, Integer weekDay) {
        if (cashback.getType() != CashbackType.SPECIAL) return false;
        if (purchaseDate == null) return false;

        if (cashback.getWeekDay() != null) {
            return cashback.getWeekDay().equals(weekDay);
        }
        if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
            return !purchaseDate.isBefore(cashback.getStartDate()) && !purchaseDate.isAfter(cashback.getEndDate());
        }
        if (cashback.getStartDate() != null && cashback.getEndDate() == null) {
            return purchaseDate.equals(cashback.getStartDate());
        }
        return false;
    }

    // Проверка, будет ли SPECIAL кешбэк активен в будущем (относительно ДАТЫ ПОКУПКИ)
    private boolean isSpecialOfferFuture(Cashback cashback, LocalDate purchaseDate) {
        if (purchaseDate == null) return false;

        // Для дневных кешбэков
        if (cashback.getWeekDay() != null) {
            int currentWeekDay = purchaseDate.getDayOfWeek().getValue();
            // Если день недели кешбэка не сегодня - он будет в будущем (на этой или следующей неделе)
            return cashback.getWeekDay() != currentWeekDay;
        }

        // Для периодов и конкретных дат
        if (cashback.getStartDate() != null) {
            return purchaseDate.isBefore(cashback.getStartDate());
        }
        return false;
    }

    // Советы по будущим особым кешбэкам
    private String getFutureSpecialAdvice(List<FutureSpecialOffer> offers, double currentBestPercent) {
        // Убираем дубликаты по названию карты
        List<FutureSpecialOffer> uniqueOffers = new ArrayList<>();
        for (FutureSpecialOffer offer : offers) {
            boolean exists = false;
            for (FutureSpecialOffer existing : uniqueOffers) {
                if (existing.cardName.equals(offer.cardName)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                uniqueOffers.add(offer);
            }
        }

        List<String> advices = new ArrayList<>();

        for (FutureSpecialOffer offer : uniqueOffers) {
            if (offer.percent < currentBestPercent) continue;

            // Просто добавляем совет без сравнения процентов и без повторения процента
            advices.add(String.format("%s: можно получить %s",
                    offer.cardName, offer.info));
        }

        return advices.isEmpty() ? null : String.join(" | ", advices);
    }

    // Информация об особом кешбэке (только для активных, для будущих - без огонька)
    private String getSpecialOfferInfo(Cashback cashback, double percent, boolean isActive) {
        if (cashback.getWeekDay() != null) {
            String[] dayNames = {"", "понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"};
            if (isActive) {
                return String.format("%.1f%% по %s (особый кешбэк)", percent, dayNames[cashback.getWeekDay()]);
            } else {
                return String.format("%.1f%% по %s", percent, dayNames[cashback.getWeekDay()]);
            }
        }
        if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
            if (isActive) {
                return String.format("%.1f%% в период %s — %s (особый кешбэк)", percent, cashback.getStartDate(), cashback.getEndDate());
            } else {
                return String.format("%.1f%% в период %s — %s", percent, cashback.getStartDate(), cashback.getEndDate());
            }
        }
        if (cashback.getStartDate() != null) {
            if (isActive) {
                return String.format("%.1f%% %s (особый кешбэк)", percent, cashback.getStartDate());
            } else {
                return String.format("%.1f%% %s", percent, cashback.getStartDate());
            }
        }
        return String.format("%.1f%% (особый кешбэк)", percent);
    }

    // Описание для баллов
    private String getPointsDescription(Cashback cashback, double effectivePercent) {
        double conversionRate = cashback.getConversionRate() != null ? cashback.getConversionRate() : 1.0;
        return String.format("%.0f%% баллов × курсу %.1f = %.1f%% кешбэка",
                cashback.getPercent(), conversionRate, effectivePercent);
    }

    private double calculateEffectivePercent(Cashback cashback, LocalDate purchaseDate, Integer weekDay) {
        double basePercent = cashback.getPercent();

        if (cashback.getType() == CashbackType.REGULAR) {
            return basePercent;
        }

        if (cashback.getType() == CashbackType.POINTS) {
            Double conversion = cashback.getConversionRate();
            if (conversion == null) conversion = 1.0;
            return basePercent * conversion;
        }

        if (cashback.getType() == CashbackType.SPECIAL) {
            if (purchaseDate == null) return 0;
            if (cashback.getWeekDay() != null && cashback.getWeekDay().equals(weekDay)) {
                return basePercent;
            }
            if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
                if (!purchaseDate.isBefore(cashback.getStartDate()) && !purchaseDate.isAfter(cashback.getEndDate())) {
                    return basePercent;
                }
            }
            if (cashback.getStartDate() != null && cashback.getEndDate() == null) {
                if (purchaseDate.equals(cashback.getStartDate())) {
                    return basePercent;
                }
            }
            return 0;
        }
        return basePercent;
    }

    private LocalDate getPurchaseDateFromLists(List<Long> listIds, Long userId) {
        for (Long id : listIds) {
            ShoppingList list = shoppingListRepository.findById(id).orElse(null);
            if (list != null && list.getPurchaseDate() != null && list.getUser().getId().equals(userId)) {
                return list.getPurchaseDate();
            }
        }
        return null;
    }

    private List<Item> getAllItems(List<Long> listIds, Long userId) {
        List<Item> items = new ArrayList<>();
        for (Long id : listIds) {
            ShoppingList list = shoppingListRepository.findById(id).orElse(null);
            if (list != null && list.getUser().getId().equals(userId)) {
                items.addAll(list.getItems());
            }
        }
        return items;
    }

    public ReportItem convertToReportItem(AnalysisResult result) {
        ReportItem item = new ReportItem();
        item.setItemName(result.getItemName());
        item.setCategoryName(result.getCategoryName());
        item.setCardName(result.getCardName());
        item.setPercent(result.getPercent());
        item.setConditionDesc(result.getConditionDesc());
        item.setFutureSpecialAdvice(result.getFutureSpecialAdvice());
        return item;
    }

    // Вспомогательный класс для будущих особых предложений
    private static class FutureSpecialOffer {
        String cardName;
        double percent;
        String info;
        FutureSpecialOffer(String cardName, double percent, String info) {
            this.cardName = cardName;
            this.percent = percent;
            this.info = info;
        }
    }

    // DTO
    public static class AnalysisResult {
        private String itemName;
        private String categoryName;
        private String cardName;
        private Double percent;
        private String conditionDesc;
        private LocalDate purchaseDate;
        private String futureSpecialAdvice;

        public AnalysisResult(String itemName, String categoryName, String cardName,
                              Double percent, String conditionDesc, LocalDate purchaseDate) {
            this.itemName = itemName;
            this.categoryName = categoryName;
            this.cardName = cardName;
            this.percent = percent;
            this.conditionDesc = conditionDesc;
            this.purchaseDate = purchaseDate;
        }

        public String getItemName() { return itemName; }
        public String getCategoryName() { return categoryName; }
        public String getCardName() { return cardName; }
        public Double getPercent() { return percent; }
        public String getConditionDesc() { return conditionDesc; }
        public LocalDate getPurchaseDate() { return purchaseDate; }
        public String getFutureSpecialAdvice() { return futureSpecialAdvice; }
        public void setConditionDesc(String desc) { this.conditionDesc = desc; }
        public void setFutureSpecialAdvice(String advice) { this.futureSpecialAdvice = advice; }
    }
}