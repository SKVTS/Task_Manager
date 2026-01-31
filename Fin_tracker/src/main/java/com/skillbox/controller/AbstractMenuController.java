package com.skillbox.controller;

import com.skillbox.controller.option.MenuOption;
import com.skillbox.controller.option.OptionUtils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractMenuController<E extends Enum<E> & MenuOption> {

    protected final Scanner scanner;
    private final Set<Integer> numOptions;
    private final String description;
    private final String menu;
    private final Class<E> options;

    protected AbstractMenuController(Class<E> options, String description) {
        this.options = options;
        this.menu = toMenu(options);
        this.numOptions = Arrays.stream(options.getEnumConstants())
                .map(MenuOption::getOption)
                .collect(Collectors.toSet());
        this.description = description;
        this.scanner = new Scanner(System.in);
    }

    protected E selectMenu() {
        while (true) {
            System.out.println(description);
            System.out.println(menu);
            System.out.print("Введите нужную опцию и нажмите Enter: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.err.println("Пустой ввод. Попробуйте ещё раз.");
                continue;
            }
            int option;
            try {
                option = Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.err.println("Нужно ввести число. Попробуйте ещё раз.");
                continue;
            }
            if (!numOptions.contains(option)) {
                System.err.println("Выбрана неверная опция!\nПопробуйте заново.\n");
                continue;
            }
            return OptionUtils.of(options, option);
        }
    }

    private String toMenu(Class<E> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .sorted(Comparator.comparingInt(MenuOption::getOption))
                .map(MenuOption::toStringRepresentation)
                .collect(Collectors.joining(System.lineSeparator(), System.lineSeparator(), System.lineSeparator()));
    }
}
