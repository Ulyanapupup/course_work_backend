-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Хост: 127.0.0.1
-- Время создания: Май 25 2026 г., 13:21
-- Версия сервера: 10.4.32-MariaDB
-- Версия PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- База данных: `course_work`
--

-- --------------------------------------------------------

--
-- Структура таблицы `analytics_report`
--

CREATE TABLE `analytics_report` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `list_name` varchar(255) DEFAULT NULL,
  `purchase_date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `analytics_report`
--

INSERT INTO `analytics_report` (`id`, `created_at`, `name`, `user_id`, `list_name`, `purchase_date`) VALUES
(2, '2026-05-22 23:42:21.000000', 'Анализ от 22.05.2026 23:41:48', NULL, NULL, NULL),
(30, '2026-05-25 17:35:15.000000', 'Список 1 (дата похода: 5 июня 2026 г.) — 25 мая 2026 г.', 5, 'Список 1', '2026-06-05');

-- --------------------------------------------------------

--
-- Структура таблицы `analytics_report_results`
--

CREATE TABLE `analytics_report_results` (
  `analytics_report_id` bigint(20) NOT NULL,
  `results_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `analytics_report_results`
--

INSERT INTO `analytics_report_results` (`analytics_report_id`, `results_id`) VALUES
(2, 6),
(2, 7),
(2, 8),
(2, 9),
(2, 10),
(30, 83),
(30, 84),
(30, 85);

-- --------------------------------------------------------

--
-- Структура таблицы `analytics_report_selected_list_ids`
--

CREATE TABLE `analytics_report_selected_list_ids` (
  `analytics_report_id` bigint(20) NOT NULL,
  `selected_list_ids` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `analytics_report_selected_list_ids`
--

INSERT INTO `analytics_report_selected_list_ids` (`analytics_report_id`, `selected_list_ids`) VALUES
(30, 20),
(30, 20);

-- --------------------------------------------------------

--
-- Структура таблицы `card`
--

CREATE TABLE `card` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `card`
--

INSERT INTO `card` (`id`, `name`, `user_id`) VALUES
(16, 'Особый кешбэк', 4),
(20, 'Обычный', 4),
(21, 'Баллы', 4),
(25, 'Т-Банк', 5),
(26, 'Сбер', 5),
(45, 'ВТБ', 5),
(46, 'Карта 4', 5);

-- --------------------------------------------------------

--
-- Структура таблицы `cashback`
--

CREATE TABLE `cashback` (
  `id` bigint(20) NOT NULL,
  `category` varchar(255) DEFAULT NULL,
  `percent` double NOT NULL,
  `card_id` bigint(20) DEFAULT NULL,
  `category_id` bigint(20) NOT NULL,
  `conversion_rate` double DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `type` enum('POINTS','REGULAR','SPECIAL') DEFAULT NULL,
  `week_day` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `cashback`
--

INSERT INTO `cashback` (`id`, `category`, `percent`, `card_id`, `category_id`, `conversion_rate`, `end_date`, `start_date`, `type`, `week_day`) VALUES
(38, NULL, 7, 16, 6, NULL, NULL, NULL, 'SPECIAL', 5),
(39, NULL, 7, 16, 9, NULL, '2026-06-07', '2026-06-01', 'SPECIAL', NULL),
(40, NULL, 7, 16, 14, NULL, NULL, '2026-05-31', 'SPECIAL', NULL),
(44, NULL, 5, 21, 17, 0.6, NULL, NULL, 'POINTS', NULL),
(45, NULL, 5, 20, 2, NULL, NULL, NULL, 'REGULAR', NULL),
(46, NULL, 10, 21, 2, 0.3, NULL, NULL, 'POINTS', NULL),
(49, NULL, 5, 20, 10, NULL, NULL, NULL, 'REGULAR', NULL),
(50, NULL, 3, 21, 10, 2, NULL, NULL, 'POINTS', NULL),
(69, NULL, 2, 20, 17, NULL, NULL, NULL, 'REGULAR', NULL),
(70, NULL, 6, 16, 17, NULL, NULL, '2026-05-31', 'SPECIAL', NULL),
(71, NULL, 5, 25, 2, NULL, NULL, NULL, 'REGULAR', NULL),
(72, NULL, 5, 25, 17, 0.6, NULL, NULL, 'POINTS', NULL),
(75, NULL, 5, 25, 10, NULL, NULL, NULL, 'REGULAR', NULL),
(76, NULL, 3, 26, 10, 2, NULL, NULL, 'POINTS', NULL),
(78, NULL, 7, 26, 9, NULL, '2026-06-07', '2026-06-01', 'SPECIAL', NULL),
(79, NULL, 7, 26, 14, NULL, NULL, '2026-05-31', 'SPECIAL', NULL),
(117, NULL, 2, 45, 17, NULL, NULL, NULL, 'REGULAR', NULL),
(118, NULL, 10, 45, 2, 0.3, NULL, NULL, 'POINTS', NULL),
(119, NULL, 7, 45, 6, NULL, NULL, NULL, 'SPECIAL', 5),
(120, NULL, 1, 45, 63, NULL, NULL, NULL, 'REGULAR', NULL);

-- --------------------------------------------------------

--
-- Структура таблицы `category`
--

CREATE TABLE `category` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `type` enum('CASHBACK','PRODUCT') DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `category`
--

INSERT INTO `category` (`id`, `name`, `type`, `image`) VALUES
(0, 'АЗС', 'CASHBACK', '0.png'),
(1, 'Зоотовары', 'CASHBACK', '1.png'),
(2, 'Аптека', 'CASHBACK', '2.png'),
(3, 'Здоровье', 'CASHBACK', '3.png'),
(4, 'Транспорт', 'CASHBACK', '4.png'),
(5, 'Детские товары', 'CASHBACK', '5.png'),
(6, 'Кафе и рестораны', 'CASHBACK', '6.png'),
(7, 'Фастфуд', 'CASHBACK', '7.png'),
(8, 'Театр и кино', 'CASHBACK', '8.png'),
(9, 'Хобби и развлечения', 'CASHBACK', '9.png'),
(10, 'Дом и ремонт', 'CASHBACK', '10.png'),
(11, 'Образование', 'CASHBACK', '11.png'),
(12, 'Спортивные товары', 'CASHBACK', '12.png'),
(13, 'Фитнес', 'CASHBACK', '13.png'),
(14, 'Техника и электроника', 'CASHBACK', '14.png'),
(15, 'Красота', 'CASHBACK', '15.png'),
(16, 'Одежда и обувь', 'CASHBACK', '16.png'),
(17, 'Супермаркеты', 'CASHBACK', '17.png'),
(18, 'Такси', 'CASHBACK', '18.png'),
(19, 'Аренда авто', 'CASHBACK', '19.png'),
(20, 'Цветы', 'CASHBACK', '20.png'),
(21, 'Автоуслуги', 'CASHBACK', '21.png'),
(22, 'Услуги связи', 'CASHBACK', '22.png'),
(23, 'Отели', 'CASHBACK', '23.png'),
(24, 'Украшения', 'CASHBACK', '24.png'),
(25, 'Цифровой контент', 'CASHBACK', '25.png'),
(26, 'Авиабилеты', 'CASHBACK', '26.png'),
(27, 'Туризм', 'CASHBACK', '27.png'),
(28, 'Топливо', 'PRODUCT', '28.png'),
(29, 'Животные', 'PRODUCT', '29.png'),
(30, 'Аптеки', 'PRODUCT', '30.png'),
(31, 'Медицинские услуги', 'PRODUCT', '31.png'),
(32, 'Железнодорожные билеты', 'PRODUCT', '32.png'),
(33, 'Детские товары', 'PRODUCT', '33.png'),
(34, 'Рестораны', 'PRODUCT', '34.png'),
(35, 'Кафе', 'PRODUCT', '35.png'),
(36, 'Фастфуд', 'PRODUCT', '36.png'),
(37, 'Кино', 'PRODUCT', '37.png'),
(38, 'Развлечения', 'PRODUCT', '38.png'),
(39, 'Музыка', 'PRODUCT', '39.png'),
(40, 'Сувениры', 'PRODUCT', '40.png'),
(41, 'Книги', 'PRODUCT', '41.png'),
(42, 'Фото/видео', 'PRODUCT', '42.png'),
(43, 'Дом и ремонт', 'PRODUCT', '43.png'),
(44, 'Искусство', 'PRODUCT', '44.png'),
(45, 'Образование', 'PRODUCT', '45.png'),
(46, 'Спорттовары', 'PRODUCT', '46.png'),
(47, 'Фитнес', 'PRODUCT', '47.png'),
(48, 'Красота', 'PRODUCT', '48.png'),
(49, 'Одежда и обувь', 'PRODUCT', '49.png'),
(50, 'Продукты', 'PRODUCT', '50.png'),
(51, 'Такси', 'PRODUCT', '51.png'),
(52, 'Цветы', 'PRODUCT', '52.png'),
(53, 'Автоуслуги', 'PRODUCT', '53.png'),
(54, 'Связь, телеком', 'PRODUCT', '54.png'),
(55, 'Отели', 'PRODUCT', '55.png'),
(56, 'Украшения', 'PRODUCT', '56.png'),
(57, 'Авиабилеты', 'PRODUCT', '57.png'),
(58, 'Турагентства', 'PRODUCT', '58.png'),
(59, 'Подписки', 'PRODUCT', '59.png'),
(60, 'Цифровые товары', 'PRODUCT', '60.png'),
(61, 'Бытовая техника', 'PRODUCT', '61.png'),
(62, 'Гаджеты', 'PRODUCT', '62.png'),
(63, 'Кешбэк на всё', 'CASHBACK', '63.png');

-- --------------------------------------------------------

--
-- Структура таблицы `category_mapping`
--

CREATE TABLE `category_mapping` (
  `id` bigint(20) NOT NULL,
  `cashback_category_id` bigint(20) DEFAULT NULL,
  `product_category_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `category_mapping`
--

INSERT INTO `category_mapping` (`id`, `cashback_category_id`, `product_category_id`) VALUES
(63, 0, 28),
(64, 1, 29),
(65, 2, 30),
(66, 3, 31),
(67, 4, 32),
(68, 5, 33),
(69, 6, 34),
(70, 6, 35),
(71, 7, 36),
(72, 8, 37),
(73, 9, 38),
(74, 9, 39),
(75, 9, 40),
(76, 9, 41),
(77, 9, 42),
(78, 10, 43),
(79, 10, 44),
(80, 11, 45),
(81, 12, 46),
(82, 13, 47),
(83, 15, 48),
(84, 16, 49),
(85, 17, 50),
(86, 18, 51),
(87, 20, 52),
(88, 21, 53),
(89, 22, 54),
(90, 23, 55),
(91, 24, 56),
(92, 26, 57),
(93, 27, 58),
(94, 25, 59),
(95, 25, 60),
(96, 14, 61),
(97, 14, 62);

-- --------------------------------------------------------

--
-- Структура таблицы `category_mapping_seq`
--

CREATE TABLE `category_mapping_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `category_mapping_seq`
--

INSERT INTO `category_mapping_seq` (`next_val`) VALUES
(1),
(1);

-- --------------------------------------------------------

--
-- Структура таблицы `category_seq`
--

CREATE TABLE `category_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `category_seq`
--

INSERT INTO `category_seq` (`next_val`) VALUES
(1),
(1);

-- --------------------------------------------------------

--
-- Структура таблицы `item`
--

CREATE TABLE `item` (
  `id` bigint(20) NOT NULL,
  `category` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `shopping_list_id` bigint(20) DEFAULT NULL,
  `category_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `item`
--

INSERT INTO `item` (`id`, `category`, `name`, `shopping_list_id`, `category_id`) VALUES
(1, NULL, 'Молоко', 1, 50),
(2, NULL, 'Заправить машину', 1, 28),
(3, NULL, 'Хлеб', 1, 50),
(4, NULL, 'Браслет', 1, 56),
(6, NULL, 'Комбо в кфс', 1, 36),
(8, NULL, 'm', 5, 32),
(10, NULL, 'т', 5, 29),
(13, NULL, 'хлеб', 8, 30),
(19, NULL, 'Булочка', 17, 35),
(20, NULL, 'брелок', 17, 40),
(21, NULL, 'Пылесос', 17, 61),
(22, NULL, '1', 18, 50),
(23, NULL, '2', 18, 30),
(25, NULL, '4', 18, 43),
(31, NULL, 'Пылесос', 20, 61),
(32, NULL, 'Брелок', 20, 40),
(33, NULL, 'Лекарства', 21, 30),
(34, NULL, 'Обои', 21, 43),
(36, NULL, 'Хлеб', 21, 50),
(45, NULL, 'Булочка', 20, 35);

-- --------------------------------------------------------

--
-- Структура таблицы `report_item`
--

CREATE TABLE `report_item` (
  `id` bigint(20) NOT NULL,
  `card_name` varchar(255) DEFAULT NULL,
  `category_name` varchar(255) DEFAULT NULL,
  `item_name` varchar(255) DEFAULT NULL,
  `percent` double DEFAULT NULL,
  `condition_desc` varchar(1000) DEFAULT NULL,
  `date_advice` varchar(1000) DEFAULT NULL,
  `points_alternative_advice` varchar(1000) DEFAULT NULL,
  `special_advice` varchar(1000) DEFAULT NULL,
  `future_special_advice` varchar(1000) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `report_item`
--

INSERT INTO `report_item` (`id`, `card_name`, `category_name`, `item_name`, `percent`, `condition_desc`, `date_advice`, `points_alternative_advice`, `special_advice`, `future_special_advice`) VALUES
(6, 'Сбербанк', 'Продукты', 'Молоко', 7, NULL, NULL, NULL, NULL, NULL),
(7, 'ВТБ', 'Топливо', 'Заправить машину', 5, NULL, NULL, NULL, NULL, NULL),
(8, 'Сбербанк', 'Продукты', 'Хлеб', 7, NULL, NULL, NULL, NULL, NULL),
(9, 'Сбербанк', 'Украшения', 'Браслет', 1, NULL, NULL, NULL, NULL, NULL),
(10, 'Сбербанк', 'Фастфуд', 'Комбо в кфс', 1, NULL, NULL, NULL, NULL, NULL),
(83, 'ВТБ', 'Бытовая техника', 'Пылесос', 1, NULL, NULL, NULL, NULL, NULL),
(84, 'Сбер', 'Сувениры', 'Брелок', 7, '7,0% в период 2026-06-01 — 2026-06-07 (особый кешбэк)', NULL, NULL, NULL, NULL),
(85, 'ВТБ', 'Кафе', 'Булочка', 7, '7,0% по пятница (особый кешбэк)', NULL, NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Структура таблицы `shopping_list`
--

CREATE TABLE `shopping_list` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `purchase_date` date DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `shopping_list`
--

INSERT INTO `shopping_list` (`id`, `name`, `purchase_date`, `user_id`) VALUES
(1, 'Продукты', NULL, NULL),
(5, 'Подарки друзьям', NULL, NULL),
(8, 'В поездку', NULL, NULL),
(9, 'Для учебы', NULL, NULL),
(13, 'Список покупок 5', NULL, NULL),
(14, 'Список покупок 6', NULL, NULL),
(15, 'Список покупок 7', NULL, NULL),
(16, 'Список покупок 8', NULL, NULL),
(17, 'Продукты', '2026-05-31', 4),
(18, 'Список покупок 2', NULL, 4),
(20, 'Список 1', '2026-06-05', 5),
(21, 'Список 2', '2026-05-30', 5);

-- --------------------------------------------------------

--
-- Структура таблицы `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','USER') NOT NULL,
  `username` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Дамп данных таблицы `users`
--

INSERT INTO `users` (`id`, `password`, `role`, `username`) VALUES
(4, '$2a$10$5qHJiAg45GZRQf0eVLm7hu1J1xgEq89sXb.gJ25q7Qsisz14HzWb2', 'USER', 'Ulyana'),
(5, '$2a$10$3ItpiNIn7PpN1.AycJDkv.b5o7YTMMkWWPt1sNEsG/IDhQYkSmRs6', 'USER', 'Ульяна');

--
-- Индексы сохранённых таблиц
--

--
-- Индексы таблицы `analytics_report`
--
ALTER TABLE `analytics_report`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKo9ipxk09j74d21tm141to0d9o` (`user_id`);

--
-- Индексы таблицы `analytics_report_results`
--
ALTER TABLE `analytics_report_results`
  ADD UNIQUE KEY `UKcewb3jitcg5cihrfx5yndhcu` (`results_id`),
  ADD KEY `FKlmfsgvpf6y0fjdkhysc0dk62j` (`analytics_report_id`);

--
-- Индексы таблицы `analytics_report_selected_list_ids`
--
ALTER TABLE `analytics_report_selected_list_ids`
  ADD KEY `FK1wtt2xhfj3sdlc1qo1gdysfef` (`analytics_report_id`);

--
-- Индексы таблицы `card`
--
ALTER TABLE `card`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKq5apcc4ddrab8t48q2uqvyquq` (`user_id`);

--
-- Индексы таблицы `cashback`
--
ALTER TABLE `cashback`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKjit52j93iw322wkweuf735p4v` (`card_id`),
  ADD KEY `FK8h13edjspatiw85sah2mi2vo` (`category_id`);

--
-- Индексы таблицы `category`
--
ALTER TABLE `category`
  ADD PRIMARY KEY (`id`);

--
-- Индексы таблицы `category_mapping`
--
ALTER TABLE `category_mapping`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKiykyhkm0t25lqqlbutl08doch` (`cashback_category_id`),
  ADD KEY `FK4xn3mrp0md1x5chmmcxkhb4g2` (`product_category_id`);

--
-- Индексы таблицы `item`
--
ALTER TABLE `item`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKqkk0snemlo1jwc1w76db8hn60` (`shopping_list_id`),
  ADD KEY `FK2n9w8d0dp4bsfra9dcg0046l4` (`category_id`);

--
-- Индексы таблицы `report_item`
--
ALTER TABLE `report_item`
  ADD PRIMARY KEY (`id`);

--
-- Индексы таблицы `shopping_list`
--
ALTER TABLE `shopping_list`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKhk61ln2s2kbmuwpf7y0ww67ks` (`user_id`);

--
-- Индексы таблицы `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`);

--
-- AUTO_INCREMENT для сохранённых таблиц
--

--
-- AUTO_INCREMENT для таблицы `analytics_report`
--
ALTER TABLE `analytics_report`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- AUTO_INCREMENT для таблицы `card`
--
ALTER TABLE `card`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=47;

--
-- AUTO_INCREMENT для таблицы `cashback`
--
ALTER TABLE `cashback`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=121;

--
-- AUTO_INCREMENT для таблицы `item`
--
ALTER TABLE `item`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=46;

--
-- AUTO_INCREMENT для таблицы `report_item`
--
ALTER TABLE `report_item`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=86;

--
-- AUTO_INCREMENT для таблицы `shopping_list`
--
ALTER TABLE `shopping_list`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=35;

--
-- AUTO_INCREMENT для таблицы `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Ограничения внешнего ключа сохраненных таблиц
--

--
-- Ограничения внешнего ключа таблицы `analytics_report`
--
ALTER TABLE `analytics_report`
  ADD CONSTRAINT `FKo9ipxk09j74d21tm141to0d9o` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Ограничения внешнего ключа таблицы `analytics_report_results`
--
ALTER TABLE `analytics_report_results`
  ADD CONSTRAINT `FK81ojsbaxksqvgbmtcwgorpswa` FOREIGN KEY (`results_id`) REFERENCES `report_item` (`id`),
  ADD CONSTRAINT `FKlmfsgvpf6y0fjdkhysc0dk62j` FOREIGN KEY (`analytics_report_id`) REFERENCES `analytics_report` (`id`);

--
-- Ограничения внешнего ключа таблицы `analytics_report_selected_list_ids`
--
ALTER TABLE `analytics_report_selected_list_ids`
  ADD CONSTRAINT `FK1wtt2xhfj3sdlc1qo1gdysfef` FOREIGN KEY (`analytics_report_id`) REFERENCES `analytics_report` (`id`);

--
-- Ограничения внешнего ключа таблицы `card`
--
ALTER TABLE `card`
  ADD CONSTRAINT `FKq5apcc4ddrab8t48q2uqvyquq` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Ограничения внешнего ключа таблицы `cashback`
--
ALTER TABLE `cashback`
  ADD CONSTRAINT `FK8h13edjspatiw85sah2mi2vo` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
  ADD CONSTRAINT `FKjit52j93iw322wkweuf735p4v` FOREIGN KEY (`card_id`) REFERENCES `card` (`id`);

--
-- Ограничения внешнего ключа таблицы `category_mapping`
--
ALTER TABLE `category_mapping`
  ADD CONSTRAINT `FK4xn3mrp0md1x5chmmcxkhb4g2` FOREIGN KEY (`product_category_id`) REFERENCES `category` (`id`),
  ADD CONSTRAINT `FKiykyhkm0t25lqqlbutl08doch` FOREIGN KEY (`cashback_category_id`) REFERENCES `category` (`id`);

--
-- Ограничения внешнего ключа таблицы `item`
--
ALTER TABLE `item`
  ADD CONSTRAINT `FK2n9w8d0dp4bsfra9dcg0046l4` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
  ADD CONSTRAINT `FKqkk0snemlo1jwc1w76db8hn60` FOREIGN KEY (`shopping_list_id`) REFERENCES `shopping_list` (`id`);

--
-- Ограничения внешнего ключа таблицы `shopping_list`
--
ALTER TABLE `shopping_list`
  ADD CONSTRAINT `FKhk61ln2s2kbmuwpf7y0ww67ks` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
