package com.skillbox.controller;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.SearchOption;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SearchMenuController extends AbstractMenuController<SearchOption> {

    public SearchMenuController() {
        super(SearchOption.class, "Выберите способ поиска транзакции:");
    }

    public TransactionFilterDto getTransactionFilter() {
        TransactionFilterDto filter = new TransactionFilterDto();
        while (true) {
            SearchOption option = selectMenu();
            switch (option) {
                case EXIT:
                    return filter;
                case ALL_TRANSACTION:
                    return new TransactionFilterDto();
                case SEARCH_BY_CATEGORY:
                    filter = inputCategory(filter);
                    break;
                case SEARCH_BY_DATES:
                    filter = inputDates(filter);
                    break;
                case SEARCH_BY_AMOUNT:
                    filter = inputAmount(filter);
                    break;
                case SEARCH_BY_COMMENT:
                    filter = inputComment(filter);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + option);
            }
        }
    }

    private TransactionFilterDto inputCategory(TransactionFilterDto filter) {
        System.out.print("Введите категорию (Enter — все категории): ");
        String line = scanner.nextLine();
        if (line == null || line.isBlank()) {
            filter.setCategory(null);
        } else {
            filter.setCategory(line.trim());
        }
        return filter;
    }

    private TransactionFilterDto inputDates(TransactionFilterDto filter) {
        System.out.print("Введите начальную дату (ГГГГ-ММ-ДД) (Enter — не ограничивать): ");
        String from = scanner.nextLine().trim();
        if (!from.isEmpty()) {
            try {
                LocalDate d = LocalDate.parse(from);
                filter.setStartDate(d);
            } catch (DateTimeParseException e) {
                System.err.println("Неверный формат даты. Ожидается ГГГГ-ММ-ДД. Попробуйте ещё раз.");
            }
        } else {
            filter.setStartDate(null);
        }

        System.out.print("Введите конечную дату (ГГГГ-ММ-ДД) (Enter — не ограничивать): ");
        String to = scanner.nextLine().trim();
        if (!to.isEmpty()) {
            try {
                LocalDate d2 = LocalDate.parse(to);
                filter.setEndDate(d2);
            } catch (DateTimeParseException e) {
                System.err.println("Неверный формат даты. Ожидается ГГГГ-ММ-ДД. Попробуйте ещё раз.");
            }
        } else {
            filter.setEndDate(null);
        }

        return filter;
    }

    private TransactionFilterDto inputAmount(TransactionFilterDto filter) {
        System.out.print("Введите минимальную сумму транзакции (Enter — не ограничивать): ");
        String min = scanner.nextLine().trim();
        if (!min.isEmpty()) {
            try {
                filter.setMinAmount(new BigDecimal(min));
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат числа. Попробуйте вновь.");
            }
        } else {
            filter.setMinAmount(null);
        }

        System.out.print("Введите максимальную сумму транзакции (Enter — не ограничивать): ");
        String max = scanner.nextLine().trim();
        if (!max.isEmpty()) {
            try {
                filter.setMaxAmount(new BigDecimal(max));
            } catch (NumberFormatException e) {
                System.err.println("Неверный формат числа. Попробуйте вновь.");
            }
        } else {
            filter.setMaxAmount(null);
        }

        return filter;
    }

    private TransactionFilterDto inputComment(TransactionFilterDto filter) {
        System.out.print("Введите комментарий или его часть (Enter — для поиска всех комментариев): ");
        String s = scanner.nextLine();
        if (s == null || s.isBlank()) {
            filter.setCommentSubstring(null);
        } else {
            filter.setCommentSubstring(s.trim());
        }
        return filter;
    }
}
