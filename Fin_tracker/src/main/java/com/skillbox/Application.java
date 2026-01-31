package com.skillbox;

import com.skillbox.controller.MainMenuController;
import com.skillbox.controller.AggregateMenuController;
import com.skillbox.controller.GroupMenuController;
import com.skillbox.data.repository.FileAccountRepository;
import com.skillbox.data.repository.FileTransactionRepository;
import com.skillbox.data.repository.JsonAnalyticRepository;
import com.skillbox.data.repository.AccountRepository;
import com.skillbox.data.repository.TransactionRepository;
import com.skillbox.data.repository.AnalyticRepository;
import com.skillbox.service.TransactionService;
import com.skillbox.service.TransactionServiceImpl;

import java.nio.file.Path;

public class Application {

    public static void main(String[] args) {

        if (args.length < 3) {
            throw new IllegalArgumentException(
                    "Необходимо указать имена файлов для входных данных аккаунтов и транзакций, а также для выходного файла.");
        }

        String accountFilename = args[0];
        String transactionFilename = args[1];
        String outputFilename = args[2];

        try {
            Path accountsPath = Path.of(accountFilename);
            Path transactionsPath = Path.of(transactionFilename);
            Path outputPath = Path.of(outputFilename);

            AccountRepository accountRepo = new FileAccountRepository(accountsPath);
            TransactionRepository txRepo = new FileTransactionRepository(transactionsPath);
            AnalyticRepository analyticRepo = new JsonAnalyticRepository();

            TransactionService transactionService = new TransactionServiceImpl(txRepo, accountRepo, analyticRepo);

            GroupMenuController groupMenuController = new GroupMenuController();
            AggregateMenuController aggregateMenuController = new AggregateMenuController();

            MainMenuController controller = new MainMenuController(
                    transactionService,
                    analyticRepo,
                    outputPath,
                    groupMenuController,
                    aggregateMenuController
            );

            controller.start();
        } catch (Exception e) {
            System.err.println("Ошибка при инициализации приложения: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

    }

}
