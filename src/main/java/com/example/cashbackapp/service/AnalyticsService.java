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

    private final ShoppingListRepository shoppingListRepository; // Списки покупок и товары
    private final CardRepository cardRepository; // карты и кешбэки
    private final CategoryMappingRepository categoryMappingRepository; // Связь категорий

    public AnalyticsService(ShoppingListRepository shoppingListRepository,
                            CardRepository cardRepository,
                            CategoryMappingRepository categoryMappingRepository) {
        this.shoppingListRepository = shoppingListRepository;
        this.cardRepository = cardRepository;
        this.categoryMappingRepository = categoryMappingRepository;
    }

    public List<AnalysisResult> analyze(List<Long> listIds, Long userId) {

        // Загружаем все товары из выбранных списков
        List<Item> items = getAllItems(listIds, userId);

        // Определяем дату покупки
        LocalDate purchaseDate = getPurchaseDateFromLists(listIds, userId);
        // День недели: 1=понедельник, 2=вторник, ...
        Integer weekDay = purchaseDate != null ? purchaseDate.getDayOfWeek().getValue() : null;

        // Результаты анализа (для каждого товара)
        List<AnalysisResult> results = new ArrayList<>();

        // Анализируем каждый товар по отдельности
        for (Item item : items) {

            // Находим все связи категории этого товара с категориями кешбэка
            List<CategoryMapping> mappings = categoryMappingRepository.findByProductCategoryId(item.getCategory().getId());
            // Загружаем все карты пользователя с их кешбэками
            List<Card> cards = cardRepository.findByUserId(userId);

            double bestPercent = 0; // Максимальный процент
            String bestCardName = "Нет подходящей карты"; // Лучшая карта
            String bestConditionDesc = null; // Комментарии для особых кешбэков и баллов
            boolean bestIsSpecialActive = false; // Выбранный особый кешбэк активен?

            // Будущие особые кешбэки - только те, которые НЕ активны сейчас
            List<FutureSpecialOffer> futureSpecialOffers = new ArrayList<>();

            // Перебираем все карты и все кешбэки на них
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
                        continue; // Переходим к следующему кешбэку
                    }

                    // Ищем кешбэк по категории
                    for (CategoryMapping mapping : mappings) {
                        // Проверяем, совпадают ли категории
                        if (cashback.getCategory().getId().equals(mapping.getCashbackCategory().getId())) {
                            // Вычисляем эффективный процент (с учётом типа кешбэка)
                            double effectivePercent = calculateEffectivePercent(cashback, purchaseDate, weekDay);
                            // Проверяем, активен ли особый кешбэк сейчас
                            boolean isActiveNow = isSpecialActiveNow(cashback, purchaseDate, weekDay);
                            // Проверяем, будет ли особый кешбэк активен в будущем (относительно даты покупки)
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

                                // Формируем пояснение в зависимости от типа кешбэка
                                if (bestIsSpecialActive) {
                                    // Активный особый кешбэк
                                    bestConditionDesc = getSpecialOfferInfo(cashback, effectivePercent, true);
                                } else if (cashback.getType() == CashbackType.POINTS) {
                                    // Баллы - показываем конвертацию
                                    bestConditionDesc = getPointsDescription(cashback, effectivePercent);
                                } else {
                                    // Обычный кешбэк или будущий особый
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

            // Если выбрали активный особый кешбэк — удаляем будущие советы
            // (Незачем показывать совет, если уже есть активный выгодный кешбэк)
            if (bestIsSpecialActive) {
                futureSpecialOffers.clear();
            }

            // Создаём объект результата для этого товара
            AnalysisResult result = new AnalysisResult(
                    item.getName(),
                    item.getCategory().getName(),
                    bestCardName,
                    bestPercent,
                    bestConditionDesc, // Пояснение (если есть)
                    purchaseDate       // Дата покупки
            );

            // Советы по будущим особым кешбэкам - только если не активен сейчас
            String futureAdvice = getFutureSpecialAdvice(futureSpecialOffers, bestPercent);
            result.setFutureSpecialAdvice(futureAdvice);

            // Добавляем результат в общий список
            results.add(result);
        }
        return results;
    }

    // ==================================================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ (логика анализа)
    // ==================================================================

    // Проверка, активен ли SPECIAL кешбэк в текущую дату
    private boolean isSpecialActiveNow(Cashback cashback, LocalDate purchaseDate, Integer weekDay) {
        // Только для SPECIAL кешбэков
        if (cashback.getType() != CashbackType.SPECIAL) return false;
        // Если дата не указана — особый кешбэк не может быть активен
        if (purchaseDate == null) return false;

        // Кешбэк по дням недели
        if (cashback.getWeekDay() != null) {
            return cashback.getWeekDay().equals(weekDay);
        }
        // Кешбэк по периоду дат
        if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
            return !purchaseDate.isBefore(cashback.getStartDate()) && !purchaseDate.isAfter(cashback.getEndDate());
        }
        // Кешбэк на конкретную дату
        if (cashback.getStartDate() != null && cashback.getEndDate() == null) {
            return purchaseDate.equals(cashback.getStartDate());
        }
        return false;
    }

    // Проверка, будет ли SPECIAL кешбэк активен в будущем (относительно даты списка покупок)
    private boolean isSpecialOfferFuture(Cashback cashback, LocalDate purchaseDate) {
        if (purchaseDate == null) return false;

        // Для дневных кешбэков
        if (cashback.getWeekDay() != null) {
            int currentWeekDay = purchaseDate.getDayOfWeek().getValue();
            // Если день недели кешбэка не сегодня - он будет в будущем (на этой или следующей неделе)
            return cashback.getWeekDay() != currentWeekDay;
        }

        // Для периодов и конкретных дат: если startDate в будущем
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

        // Формируем советы (только те, у которых процент >= текущего лучшего)
        List<String> advices = new ArrayList<>();

        for (FutureSpecialOffer offer : uniqueOffers) {
            if (offer.percent < currentBestPercent) continue;

            advices.add(String.format("%s: можно получить %s",
                    offer.cardName, offer.info));
        }

        return advices.isEmpty() ? null : String.join(" | ", advices);
    }

    // Информация об особом кешбэке
    private String getSpecialOfferInfo(Cashback cashback, double percent, boolean isActive) {
        // По дням недели
        if (cashback.getWeekDay() != null) {
            String[] dayNames = {"", "понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"};
            if (isActive) {
                return String.format("%.1f%% по %s (особый кешбэк)", percent, dayNames[cashback.getWeekDay()]);
            } else {
                return String.format("%.1f%% по %s", percent, dayNames[cashback.getWeekDay()]);
            }
        }
        // Период дат
        if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
            if (isActive) {
                return String.format("%.1f%% в период %s — %s (особый кешбэк)", percent, cashback.getStartDate(), cashback.getEndDate());
            } else {
                return String.format("%.1f%% в период %s — %s", percent, cashback.getStartDate(), cashback.getEndDate());
            }
        }
        // Конкретная дата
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

    // Вычисление эффективного процента
    private double calculateEffectivePercent(Cashback cashback, LocalDate purchaseDate, Integer weekDay) {
        double basePercent = cashback.getPercent();

        // Обычный кешбэк — возвращаем процент как есть
        if (cashback.getType() == CashbackType.REGULAR) {
            return basePercent;
        }

        // Баллы — умножаем процент на курс конвертации
        if (cashback.getType() == CashbackType.POINTS) {
            Double conversion = cashback.getConversionRate();
            if (conversion == null) conversion = 1.0;
            return basePercent * conversion;
        }

        // Особый кешбэк — проверяем активность по дате
        if (cashback.getType() == CashbackType.SPECIAL) {
            // Дата не указана — особый не работает
            if (purchaseDate == null) return 0;
            // Проверка по дню недели
            if (cashback.getWeekDay() != null && cashback.getWeekDay().equals(weekDay)) {
                return basePercent;
            }
            // Проверка по периоду дат
            if (cashback.getStartDate() != null && cashback.getEndDate() != null) {
                if (!purchaseDate.isBefore(cashback.getStartDate()) && !purchaseDate.isAfter(cashback.getEndDate())) {
                    return basePercent;
                }
            }
            // Проверка по конкретной дате
            if (cashback.getStartDate() != null && cashback.getEndDate() == null) {
                if (purchaseDate.equals(cashback.getStartDate())) {
                    return basePercent;
                }
            }
            return 0; // Условия не выполнены
        }
        return basePercent;
    }

    // Получить дату списка покупок
    private LocalDate getPurchaseDateFromLists(List<Long> listIds, Long userId) {
        for (Long id : listIds) {
            ShoppingList list = shoppingListRepository.findById(id).orElse(null);
            if (list != null && list.getPurchaseDate() != null && list.getUser().getId().equals(userId)) {
                return list.getPurchaseDate();
            }
        }
        return null;
    }

    // Получить все товары из выбранного списка покупок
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

    // Преобразовать результат анализа в сущность ReportItem (сохраняется в БД)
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
        private String conditionDesc;        // Пояснение
        private LocalDate purchaseDate;      // Дата списка
        private String futureSpecialAdvice;  // Совет о будущих особых кешбэках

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