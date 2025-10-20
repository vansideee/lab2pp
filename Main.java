import java.util.*;
import java.text.*;
import java.util.regex.*;
import java.io.*;

// Пункт 2: Обработка строки в отдельном классе (не загрузочном)
class  StringProcessor {
    private String inputString;
    private String delimiters;

    public StringProcessor(String inputString, String delimiters) {
        this.inputString = inputString;
        this.delimiters = delimiters;
    }

    public void process() throws IOException {
        // Пункт 3: StringTokenizer используем, так как между лексемами стоит >1 разделителя и разные разделители
        StringTokenizer tokenizer = new StringTokenizer(inputString, delimiters);
        List<String> tokens = new ArrayList<>();
        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (!token.isEmpty()) {
                tokens.add(token);
            }
        }

        // Пункт 10: Разбить первую строку на лексемы, определить вещественные числа
        List<Double> realNumbers = new ArrayList<>();
        List<Date> dateObjects = new ArrayList<>();
        List<String> nonNumberTokens = new ArrayList<>();

        // Пункт 7: Обработку дат осуществлять при помощи регулярных выражений
        Pattern datePattern = Pattern.compile("(\\d{1,2})[/.-](\\d{1,2})[/.-](\\d{2})");

        for (String token : tokens) {
            boolean isDate = false;

            // Пункт 7: Проверяем формат даты с разделителями с помощью регулярного выражения
            Matcher matcher = datePattern.matcher(token);
            if (matcher.matches()) {
                try {
                    String day = matcher.group(1);
                    String month = matcher.group(2);
                    String year = matcher.group(3);

                    // Форматируем в строку ДДММГГ для парсинга
                    String normalizedDate = String.format("%02d%02d%s",
                            Integer.parseInt(day),
                            Integer.parseInt(month),
                            year);

                    // Пункт 8: Для валидации дат использовать SimpleDateFormat с setLenient
                    SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyy");
                    dateFormat.setLenient(false);
                    Date date = dateFormat.parse(normalizedDate);
                    dateObjects.add(date);
                    isDate = true;
                } catch (ParseException | NumberFormatException e) {
                    // Не валидная дата, продолжаем проверку
                }
            }

            if (!isDate) {
                // Пункт 10: Определить вещественные числа (только с десятичной точкой)
                if (token.matches("-?\\d*\\.\\d+") || token.matches("-?\\d+\\.\\d*")) {
                    try {
                        double num = Double.parseDouble(token);
                        realNumbers.add(num);
                    } catch (NumberFormatException e) {
                        nonNumberTokens.add(token);
                    }
                } else {
                    nonNumberTokens.add(token);
                }
            }
        }

        // Пункт 9: Отсортировать список дат с помощью Comparator

        Comparator<Date> dateComparator = new Comparator<Date>() {
            @Override
            public int compare(Date date1, Date date2) {
                return date1.compareTo(date2);
            }
        };
        Collections.sort(dateObjects, dateComparator);

        // Пункт 8: Для вывода даты использовать DateFormat
        List<String> dates = new ArrayList<>();
        DateFormat outputFormat = new SimpleDateFormat("dd/MM/yy");
        for (Date date : dateObjects) {
            dates.add(outputFormat.format(date));
        }


        // Пункт 10: Добавить в строку случайное число до вещественного числа или в конец строки
        Random random = new Random();
        double randomNum = Math.round(random.nextDouble() * 100 * 100.0) / 100.0;
        // Пункт 4b: Использование StringBuffer/StringBuilder
        StringBuilder resultString = new StringBuilder(inputString);

        if (!realNumbers.isEmpty()) {
            // Пункт 4b: Использование StringBuffer/StringBuilder - insert
            String firstNumber = String.valueOf(realNumbers.get(0));
            int index = resultString.indexOf(firstNumber);
            if (index != -1) {
                resultString.insert(index, randomNum + " ");
            }
        } else {
            // Пункт 4b: Использование StringBuffer/StringBuilder - append
            resultString.append(" ").append(randomNum);
        }

        // Пункт 10: Подстроку с самой маленькой длиной, начинающуюся символом лат. алфавита
        // и заканчивающуюся цифрой - удалить из строки
        String shortestSubstring = findShortestSubstring(resultString.toString());
        if (shortestSubstring != null) {
            // Пункт 4b: Использование StringBuffer/StringBuilder - delete
            int startIndex = resultString.indexOf(shortestSubstring);
            if (startIndex != -1) {
                resultString.delete(startIndex, startIndex + shortestSubstring.length());
            }
        }

        // Пункт 9: Используя классы NumberFormat, DecimalFormat, вывести проценты и денежные единицы
        NumberFormat percentFormat = NumberFormat.getPercentInstance(new Locale("ru", "RU"));
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));

        // Пункт 6: Записать данные/результаты в файл
        writeResultsToFile(tokens, realNumbers, dates, resultString.toString(),
                percentFormat.format(0.75), currencyFormat.format(1234.56));
    }

    // Пункт 10: Поиск самой короткой подстроки, начинающейся с буквы и заканчивающейся цифрой
    public String findShortestSubstring(String str) {
        String shortest = null;
        // Ищем все подстроки, начинающиеся с буквы и заканчивающиеся цифрой
        for (int i = 0; i < str.length(); i++) {
            if (Character.isLetter(str.charAt(i))) {
                for (int j = i + 1; j < str.length(); j++) {
                    if (Character.isDigit(str.charAt(j))) {
                        String candidate = str.substring(i, j + 1);
                        // Проверяем, что между началом и концом нет других цифр
                        boolean hasDigitInBetween = false;
                        for (int k = i + 1; k < j; k++) {
                            if (Character.isDigit(str.charAt(k))) {
                                hasDigitInBetween = true;
                                break;
                            }
                        }
                        if (!hasDigitInBetween) {
                            if (shortest == null || candidate.length() < shortest.length()) {
                                shortest = candidate;
                            }
                        }
                        break; // Нашли первую цифру для этой буквы
                    }
                }
            }
        }
        return shortest;
    }

    // Пункт 6: Использование BufferedWriter для записи результатов
    public void writeResultsToFile(List<String> tokens, List<Double> realNumbers,
                                   List<String> dates, String modifiedString,
                                   String percent, String currency) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("result.txt"))) {
            writer.write("Исходные лексемы: " + tokens + "\n");
            writer.write("Вещественные числа: " + realNumbers + "\n");
            writer.write("Найденные даты (отсортированные): " + dates + "\n");
            writer.write("Модифицированная строка: " + modifiedString + "\n");
            writer.write("Процент: " + percent + "\n");
            writer.write("Денежная единица: " + currency + "\n");
        }
    }
}

// Главный класс
public class Main {
    public static void main(String[] args) {
        try {
            // Пункт 1: Запрашиваем две строки (из файла)
            File inputFile = new File("input.txt");
            if (!inputFile.exists()) {
                // Пункт 6: Использование BufferedWriter для создания файла с тестовыми данными
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("input.txt"))) {
                    // Пример с датами с разделителями и подстроками для удаления
                    writer.write("123.45, abc 22/03/21; def 15.12.20 78.9 testA1 andB2 01-01-22 10/05/19\n");
                    writer.write(" ,;");
                }
            }

            // Пункт 6: Использование FileReader, BufferedReader для чтения данных
            BufferedReader reader = new BufferedReader(new FileReader("input.txt"));
            String firstLine = reader.readLine();
            String secondLine = reader.readLine();
            reader.close();

            if (firstLine == null || secondLine == null) {
                System.out.println("Файл input.txt должен содержать две строки");
                return;
            }

            // Пункт 2: Обработка в отдельном классе
            StringProcessor processor = new StringProcessor(firstLine, secondLine);
            processor.process();

            System.out.println("Обработка завершена. Результаты в файле result.txt");

        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }
}