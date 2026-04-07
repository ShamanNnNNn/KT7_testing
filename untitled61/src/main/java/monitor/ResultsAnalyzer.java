package monitor;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import org.w3c.dom.*;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class ResultsAnalyzer {

    static class TestResult {
        String className;
        String testName;
        String browser;
        String platform;
        long duration;
        String status; // PASS, FAIL, SKIP
        String errorMessage;
    }

    public static List<TestResult> parseResults(String resultsDir) throws Exception {
        List<TestResult> results = new ArrayList<>();
        File dir = new File(resultsDir);

        for (File file : dir.listFiles((d, name) -> name.startsWith("TEST-") && name.endsWith(".xml"))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);

            String filename = file.getName();
            String browser = extractBrowser(filename);
            String platform = extractPlatform(filename);

            NodeList testCases = doc.getElementsByTagName("test-case");
            for (int i = 0; i < testCases.getLength(); i++) {
                Element testCase = (Element) testCases.item(i);
                TestResult result = new TestResult();
                result.className = testCase.getAttribute("classname");
                result.testName = testCase.getAttribute("name");
                result.browser = browser;
                result.platform = platform;

                NodeList failures = testCase.getElementsByTagName("failure");
                NodeList errors = testCase.getElementsByTagName("error");
                NodeList skipped = testCase.getElementsByTagName("skipped");

                if (failures.getLength() > 0) {
                    result.status = "FAIL";
                    result.errorMessage = failures.item(0).getTextContent();
                } else if (errors.getLength() > 0) {
                    result.status = "ERROR";
                    result.errorMessage = errors.item(0).getTextContent();
                } else if (skipped.getLength() > 0) {
                    result.status = "SKIP";
                } else {
                    result.status = "PASS";
                }

                results.add(result);
            }
        }
        return results;
    }

    private static String extractBrowser(String filename) {
        if (filename.contains("Chrome")) return "Chrome";
        if (filename.contains("Firefox")) return "Firefox";
        if (filename.contains("Edge")) return "Edge";
        return "Unknown";
    }

    private static String extractPlatform(String filename) {
        if (filename.contains("Linux")) return "Linux";
        if (filename.contains("WIN")) return "Windows";
        if (filename.contains("MAC")) return "macOS";
        return "Unknown";
    }

    public static void generateReport(List<TestResult> results) {
        System.out.println("\n=== Selenium Grid Test Results Analysis ===\n");

        long total = results.size();
        long passed = results.stream().filter(r -> r.status.equals("PASS")).count();
        long failed = results.stream().filter(r -> r.status.equals("FAIL")).count();
        long errors = results.stream().filter(r -> r.status.equals("ERROR")).count();
        long skipped = results.stream().filter(r -> r.status.equals("SKIP")).count();

        System.out.printf("Total Tests: %d%n", total);
        System.out.printf("Passed: %d (%.1f%%)%n", passed, 100.0 * passed / total);
        System.out.printf("Failed: %d (%.1f%%)%n", failed, 100.0 * failed / total);
        System.out.printf("Errors: %d (%.1f%%)%n", errors, 100.0 * errors / total);
        System.out.printf("Skipped: %d (%.1f%%)%n", skipped, 100.0 * skipped / total);

        System.out.println("\n--- By Browser ---");
        Map<String, List<TestResult>> byBrowser = results.stream()
                .collect(Collectors.groupingBy(r -> r.browser));

        for (Map.Entry<String, List<TestResult>> entry : byBrowser.entrySet()) {
            long browserPassed = entry.getValue().stream()
                    .filter(r -> r.status.equals("PASS")).count();
            System.out.printf("%s: %d/%d passed (%.1f%%)%n",
                    entry.getKey(), browserPassed, entry.getValue().size(),
                    100.0 * browserPassed / entry.getValue().size());
        }

        System.out.println("\n--- By Platform ---");
        Map<String, List<TestResult>> byPlatform = results.stream()
                .collect(Collectors.groupingBy(r -> r.platform));

        for (Map.Entry<String, List<TestResult>> entry : byPlatform.entrySet()) {
            long platformPassed = entry.getValue().stream()
                    .filter(r -> r.status.equals("PASS")).count();
            System.out.printf("%s: %d/%d passed (%.1f%%)%n",
                    entry.getKey(), platformPassed, entry.getValue().size(),
                    100.0 * platformPassed / entry.getValue().size());
        }

        System.out.println("\n--- Failed/Error Tests ---");
        results.stream()
                .filter(r -> r.status.equals("FAIL") || r.status.equals("ERROR"))
                .forEach(r -> {
                    System.out.printf("\n❌ %s.%s [%s/%s]%n",
                            r.className, r.testName, r.browser, r.platform);
                    if (r.errorMessage != null && r.errorMessage.length() > 200) {
                        System.out.printf("   Error: %s...%n",
                                r.errorMessage.substring(0, 200));
                    } else if (r.errorMessage != null) {
                        System.out.printf("   Error: %s%n", r.errorMessage);
                    }
                });
    }

    public static void main(String[] args) throws Exception {
        String resultsDir = args.length > 0 ? args[0] : "test-output";
        List<TestResult> results = parseResults(resultsDir);
        generateReport(results);
    }
}