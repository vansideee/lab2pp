import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.util.Arrays;
import static org.junit.Assert.*;

public class StringProcessorTest {

    private static final String INPUT_FILE = "input.txt";
    private static final String RESULT_FILE = "result.txt";

    @Before
    public void setUp() {
        deleteFile(INPUT_FILE);
        deleteFile(RESULT_FILE);
    }

    @After
    public void tearDown() {
        deleteFile(INPUT_FILE);
        deleteFile(RESULT_FILE);
    }

    private void deleteFile(String fileName) {
        File file = new File(fileName);
        if (file.exists()) {
            file.delete();
        }
    }

    @Test
    public void testFileReadingAndWriting() throws IOException {
        // Create input file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(INPUT_FILE))) {
            writer.write("hello world 12.34\n");
            writer.write(" ,;");
        }

        // Run Main
        Main.main(null);

        // Check result file exists
        File result = new File(RESULT_FILE);
        assertTrue(result.exists());

        // Read and check some content
        BufferedReader reader = new BufferedReader(new FileReader(RESULT_FILE));
        String line1 = reader.readLine();
        assertTrue(line1.contains("[hello, world, 12.34]"));
        reader.close();
    }

    @Test
    public void testTokenSplitting() throws IOException {
        String inputString = "a,,b; c  d";
        String delimiters = " ,;";
        StringProcessor processor = new StringProcessor(inputString, delimiters);
        processor.process();

        BufferedReader reader = new BufferedReader(new FileReader(RESULT_FILE));
        String line1 = reader.readLine();
        reader.close();

        assertEquals("Исходные лексемы: [a, b, c, d]", line1);
    }

    @Test
    public void testDateValidationAndSorting() throws IOException {
        String inputString = "01/01/22 31/12/21 32/01/22";
        String delimiters = " ";
        StringProcessor processor = new StringProcessor(inputString, delimiters);
        processor.process();

        BufferedReader reader = new BufferedReader(new FileReader(RESULT_FILE));
        String line1 = reader.readLine();
        String line2 = reader.readLine();
        String line3 = reader.readLine();
        reader.close();

        assertEquals("Исходные лексемы: [01/01/22, 31/12/21, 32/01/22]", line1);
        assertEquals("Вещественные числа: []", line2);
        assertEquals("Найденные даты (отсортированные): [31/12/21, 01/01/22]", line3);
    }

    @Test
    public void testRealNumbersDetection() throws IOException {
        String inputString = "123 45.67 89. abc 10.";
        String delimiters = " ";
        StringProcessor processor = new StringProcessor(inputString, delimiters);
        processor.process();

        BufferedReader reader = new BufferedReader(new FileReader(RESULT_FILE));
        String line1 = reader.readLine();
        String line2 = reader.readLine();
        reader.close();

        assertEquals("Исходные лексемы: [123, 45.67, 89., abc, 10.]", line1);
        assertEquals("Вещественные числа: [45.67, 89.0, 10.0]", line2);
    }

    @Test
    public void testInvalidDate() throws IOException {
        String inputString = "31/02/20";
        String delimiters = ",";
        StringProcessor processor = new StringProcessor(inputString, delimiters);
        processor.process();

        BufferedReader reader = new BufferedReader(new FileReader(RESULT_FILE));
        String line1 = reader.readLine();
        String line2 = reader.readLine();
        String line3 = reader.readLine();
        reader.close();

        assertEquals("Вещественные числа: []", line2);
        assertEquals("Найденные даты (отсортированные): []", line3);
    }
}