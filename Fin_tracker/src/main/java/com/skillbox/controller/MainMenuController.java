package com.skillbox.controller;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;
import com.skillbox.controller.option.MainMenuOption;
import com.skillbox.data.repository.AnalyticRepository;
import com.skillbox.service.TransactionService;

import java.nio.file.Path;
import java.util.Map;

public class MainMenuController extends AbstractMenuController<MainMenuOption> {

    private final TransactionService transactionService;
    private final AnalyticRepository saver;
    private final Path outputPath;
    private final SearchMenuController searchMenuController;
    private final GroupMenuController groupMenuController;
    private final AggregateMenuController aggregateMenuController;

    public MainMenuController(TransactionService transactionService,
                              AnalyticRepository saver,
                              Path outputPath,
                              GroupMenuController groupMenuController,
                              AggregateMenuController aggregateMenuController) {
        super(MainMenuOption.class, "Анализ финансов");
        this.transactionService = transactionService;
        this.saver = saver;
        this.outputPath = outputPath;
        this.searchMenuController = new SearchMenuController();
        this.groupMenuController = groupMenuController;
        this.aggregateMenuController = aggregateMenuController;
    }

    public void start() {
        goMainMenu();
    }

    private void goMainMenu() {
        TransactionFilterDto transactionFilter = new TransactionFilterDto();
        GroupOption groupOption = GroupOption.NONE;
        AggregateOption aggregateOption = AggregateOption.SUM;
        Map<String, Object> analytics = null;

        while (true) {
            MainMenuOption i = selectMenu();
            switch (i) {
                case SEARCH_CRITERIA:
                    transactionFilter = searchMenuController.getTransactionFilter();
                    break;
                case GROUP_OPTION:
                    groupOption = groupMenuController.selectGroupOption();
                    break;
                case AGGREGATION_METHOD:
                    aggregateOption = aggregateMenuController.selectAggregateOption();
                    break;
                case CALCULATE_ANALYTICS:
                    analytics = transactionService.analyze(transactionFilter, groupOption, aggregateOption);
                    System.out.println("Аналитика рассчитана:");
                    analytics.forEach((k, v) -> System.out.println(k + ": " + v));
                    break;
                case SAVE_ANALYTICS:
                    if (analytics == null) {
                        System.err.println("Необходимо сначала рассчитать аналитику");
                        break;
                    }

                    transactionService.saveAnalysis(analytics, transactionFilter, groupOption, aggregateOption, outputPath);
                    System.out.println("Аналитика сохранена в " + outputPath);
                    break;
                case EXIT:
                    return;
            }
        }
    }
}
