package phone;

import java.math.BigDecimal;
import java.util.Scanner;

public class PhoneConsoleFacade {

    private static final String STUDENT_PHONE_NUMBER = "+7-900-111-22-33";
    private static final String BUSINESS_PHONE_NUMBER = "+7-900-444-55-66";
    private static final String DEFAULT_TARGET_PHONE_NUMBER = "+7-900-777-88-99";
    private static final BigDecimal DEFAULT_STUDENT_BALANCE = new BigDecimal("10.00");
    private static final BigDecimal DEFAULT_BUSINESS_BALANCE = new BigDecimal("100.00");
    private static final double DEFAULT_INCOMING_CALL_PROBABILITY = 1.0;
    private static final String STUDENT_PHONE_NAME = "студенческий телефон";
    private static final String BUSINESS_PHONE_NAME = "рабочий телефон";
    private static final String SEPARATOR = "--------------------------------------------------";
    private static final String EXIT_COMMAND = "0";

    private final PhoneActionService phoneActionService = new RealPhoneActionService();
    private final Scanner scanner = new Scanner(System.in);

    public void runDemo() {
        printHeader();

        Phone studentPhone = createStudentPhone();
        Phone businessPhone = createBusinessPhone();

        printPhoneInfo("Создан студенческий телефон", studentPhone);
        printPhoneInfo("Создан рабочий телефон", businessPhone);

        runConsoleMenu(studentPhone, businessPhone);
    }

    private Phone createStudentPhone() {
        BigDecimal startBalance = readBigDecimal("Введите начальный баланс студенческого телефона", DEFAULT_STUDENT_BALANCE);
        double incomingCallProbability = readProbability("Введите вероятность входящего звонка студенческого телефона", DEFAULT_INCOMING_CALL_PROBABILITY);
        PhoneFactory studentPhoneFactory = new StudentPhoneFactory(startBalance, incomingCallProbability);
        return studentPhoneFactory.createPhone(STUDENT_PHONE_NUMBER);
    }

    private Phone createBusinessPhone() {
        BigDecimal startBalance = readBigDecimal("Введите начальный баланс рабочего телефона", DEFAULT_BUSINESS_BALANCE);
        double incomingCallProbability = readProbability("Введите вероятность входящего звонка рабочего телефона", DEFAULT_INCOMING_CALL_PROBABILITY);
        PhoneFactory businessPhoneFactory = new BusinessPhoneFactory(startBalance, incomingCallProbability);
        return businessPhoneFactory.createPhone(BUSINESS_PHONE_NUMBER);
    }

    private void runConsoleMenu(Phone studentPhone, Phone businessPhone) {
        String commandNumber = readMenuCommand();
        while (!EXIT_COMMAND.equals(commandNumber)) {
            executeMenuCommand(commandNumber, studentPhone, businessPhone);
            commandNumber = readMenuCommand();
        }
        printPhoneInfo("Итоговое состояние студенческого телефона", studentPhone);
        printPhoneInfo("Итоговое состояние рабочего телефона", businessPhone);
    }

    private String readMenuCommand() {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("Выберите действие:");
        System.out.println("1 - Позвонить со студенческого телефона");
        System.out.println("2 - Смоделировать входящий звонок на студенческий телефон");
        System.out.println("3 - Ответить со студенческого телефона");
        System.out.println("4 - Завершить разговор на студенческом телефоне");
        System.out.println("5 - Пополнить баланс студенческого телефона");
        System.out.println("6 - Изменить вероятность звонка студенческого телефона");
        System.out.println("7 - Позвонить с рабочего телефона");
        System.out.println("8 - Смоделировать входящий звонок на рабочий телефон");
        System.out.println("9 - Ответить с рабочего телефона");
        System.out.println("10 - Завершить разговор на рабочем телефоне");
        System.out.println("11 - Пополнить баланс рабочего телефона");
        System.out.println("12 - Изменить вероятность звонка рабочего телефона");
        System.out.println("13 - Показать информацию о телефонах");
        System.out.println("0 - Завершить программу");
        System.out.print("Команда: ");
        return scanner.nextLine().trim();
    }

    private void executeMenuCommand(String commandNumber, Phone studentPhone, Phone businessPhone) {
        switch (commandNumber) {
            case "1" -> executeCommand(new CallPhoneCommand(phoneActionService, studentPhone, readTargetPhoneNumber()));
            case "2" -> executeCommand(new ReceiveIncomingCallCommand(phoneActionService, studentPhone));
            case "3" -> executeCommand(new AnswerPhoneCommand(phoneActionService, studentPhone));
            case "4" -> executeCommand(new EndCallPhoneCommand(phoneActionService, studentPhone));
            case "5" -> executeCommand(new TopUpBalanceCommand(phoneActionService, studentPhone, readTopUpAmount(STUDENT_PHONE_NAME)));
            case "6" -> changeIncomingCallProbability(studentPhone, STUDENT_PHONE_NAME);
            case "7" -> executeCommand(new CallPhoneCommand(phoneActionService, businessPhone, readTargetPhoneNumber()));
            case "8" -> executeCommand(new ReceiveIncomingCallCommand(phoneActionService, businessPhone));
            case "9" -> executeCommand(new AnswerPhoneCommand(phoneActionService, businessPhone));
            case "10" -> executeCommand(new EndCallPhoneCommand(phoneActionService, businessPhone));
            case "11" -> executeCommand(new TopUpBalanceCommand(phoneActionService, businessPhone, readTopUpAmount(BUSINESS_PHONE_NAME)));
            case "12" -> changeIncomingCallProbability(businessPhone, BUSINESS_PHONE_NAME);
            case "13" -> printPhoneListInfo(studentPhone, businessPhone);
            default -> System.out.println("Неизвестная команда");
        }
    }

    private String readTargetPhoneNumber() {
        System.out.print("Введите номер вызываемого абонента или нажмите Enter для значения по умолчанию: ");
        String targetPhoneNumber = scanner.nextLine().trim();
        if (targetPhoneNumber.isBlank()) {
            return DEFAULT_TARGET_PHONE_NUMBER;
        }
        return targetPhoneNumber;
    }

    private BigDecimal readTopUpAmount(String phoneName) {
        return readBigDecimal("Введите сумму пополнения для телефона: " + phoneName, BigDecimal.ZERO);
    }

    private void changeIncomingCallProbability(Phone phone, String phoneName) {
        double incomingCallProbability = readProbability("Введите новую вероятность звонка для телефона: " + phoneName, phone.getIncomingCallProbability());
        phone.changeIncomingCallProbability(incomingCallProbability);
    }

    private BigDecimal readBigDecimal(String message, BigDecimal defaultValue) {
        while (true) {
            System.out.print(message + " [по умолчанию " + defaultValue + "]: ");
            String inputValue = scanner.nextLine().trim();
            if (inputValue.isBlank()) {
                return defaultValue;
            }
            try {
                return new BigDecimal(inputValue);
            } catch (NumberFormatException e) {
                System.out.println("Некорректное число. Используйте формат 10.50");
            }
        }
    }

    private double readProbability(String message, double defaultValue) {
        while (true) {
            System.out.print(message + " [по умолчанию " + defaultValue + "]: ");
            String inputValue = scanner.nextLine().trim();
            if (inputValue.isBlank()) {
                return defaultValue;
            }
            try {
                return parseProbability(inputValue);
            } catch (NumberFormatException e) {
                System.out.println("Некорректное число. Используйте значение от 0 до 1");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private double parseProbability(String inputValue) {
        double incomingCallProbability = Double.parseDouble(inputValue);
        if (incomingCallProbability < 0.0 || incomingCallProbability > 1.0) {
            throw new IllegalArgumentException("Вероятность входящего звонка должна быть в диапазоне от 0 до 1");
        }
        return incomingCallProbability;
    }

    private void executeCommand(PhoneCommand phoneCommand) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("Команда: " + phoneCommand.getName());
        phoneCommand.execute();
    }

    private void printHeader() {
        System.out.println("ЛР1 ДОЛГОВ КИРИЛЛ ВИКТОРОИЧ 24-ИВТ-2. Вариант 8. Модель телефона с паттернами");
        System.out.println(SEPARATOR);
        System.out.println("Паттерны: Builder, Factory Method, Facade, State, Command");
    }

    private void printPhoneListInfo(Phone studentPhone, Phone businessPhone) {
        printPhoneInfo("Студенческий телефон", studentPhone);
        printPhoneInfo("Рабочий телефон", businessPhone);
    }

    private void printPhoneInfo(String title, Phone phone) {
        System.out.println();
        System.out.println(title);
        System.out.println("Номер: " + phone.getPhoneNumber());
        System.out.println("Баланс: " + phone.getFormattedBalance());
        System.out.println("Вероятность входящего звонка: " + phone.getIncomingCallProbability());
        System.out.println("Состояние: " + phone.getFormattedStateName());
    }
}
