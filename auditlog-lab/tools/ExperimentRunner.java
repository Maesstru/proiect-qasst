import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Stream;

/** Runs all three test-only output states and generates evidence from archived Surefire XML. */
public class ExperimentRunner {
    static final List<String> STATES = List.of("baseline", "regression", "fixed");
    static final List<String> IDS = List.of("SR-01", "SR-02", "SR-03", "SR-04", "SR-05", "SR-06");
    record TestResult(String id, String status, String report) { }
    record Run(String state, int exitCode, String output, Map<String, TestResult> tests, int skipped, String error) { }

    public static void main(String[] args) throws Exception {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path evidence = root.resolve("results/evidence");
        Files.createDirectories(evidence);
        clearDirectory(evidence.resolve("sanitized-excerpts"));
        List<Run> runs = new ArrayList<>();
        for (String state : STATES) {
            Path stateDir = evidence.resolve(state);
            Files.createDirectories(stateDir);
            Path outputFile = stateDir.resolve("run-output.txt");
            Path reports = root.resolve("target/surefire-reports");
            clearDirectory(reports);
            List<String> command = command(root, state);
            int code = -1;
            String output = "";
            String launchError = "";
            try {
                Process process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
                byte[] bytes;
                try (InputStream in = process.getInputStream()) { bytes = in.readAllBytes(); }
                code = process.waitFor();
                output = new String(bytes, StandardCharsets.UTF_8);
            } catch (Exception ex) {
                launchError = "Could not execute Maven wrapper: " + ex.getClass().getSimpleName() + ": " + ex.getMessage();
                output = launchError;
            }
            Files.writeString(outputFile, "Command: " + String.join(" ", command) + "\nExit code: " + code + "\n\n" + output, StandardCharsets.UTF_8);

            Path archive = stateDir.resolve("junit");
            Files.createDirectories(archive);
            if (Files.isDirectory(reports)) {
                try (Stream<Path> paths = Files.list(reports)) {
                    for (Path report : paths.filter(p -> p.getFileName().toString().endsWith(".xml") || p.getFileName().toString().endsWith(".txt")).toList()) {
                        Files.copy(report, archive.resolve(report.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            Map<String, TestResult> parsed = new LinkedHashMap<>();
            int skipped = 0;
            String error = launchError;
            List<Path> xmls;
            try (Stream<Path> paths = Files.list(archive)) { xmls = paths.filter(p -> p.toString().endsWith(".xml")).toList(); }
            if (xmls.isEmpty() && error.isEmpty()) {
                if (output.contains("COMPILATION ERROR") || output.contains("Compilation failure")) error = "Maven compilation failed; no current JUnit report was generated";
                else error = "Missing archived Surefire XML report";
            }
            else try {
                for (Path xml : xmls) {
                    DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
                    f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                    f.setFeature("http://xml.org/sax/features/external-general-entities", false);
                    f.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                    NodeList cases = f.newDocumentBuilder().parse(xml.toFile()).getElementsByTagName("testcase");
                    for (int i = 0; i < cases.getLength(); i++) {
                        Element tc = (Element) cases.item(i);
                        String name = tc.getAttribute("name");
                        Matcher matcher = Pattern.compile("^(SR)_([0-9]{2})_").matcher(name);
                        if (!matcher.find()) continue;
                        String id = matcher.group(1) + "-" + matcher.group(2);
                        String status = "PASS";
                        if (tc.getElementsByTagName("error").getLength() > 0) status = "ERROR";
                        else if (tc.getElementsByTagName("failure").getLength() > 0) status = "FAIL";
                        if (tc.getElementsByTagName("skipped").getLength() > 0) { status = "SKIP"; skipped++; }
                        parsed.put(id, new TestResult(id, status, ""));
                    }
                }
            } catch (Exception ex) { error = "Could not parse archived Surefire XML: " + ex.getClass().getSimpleName() + ": " + ex.getMessage(); }
            // Associate each case with the archived XML report (the project has one test class).
            if (!xmls.isEmpty()) for (String id : parsed.keySet()) parsed.put(id, new TestResult(id, parsed.get(id).status(), "evidence/" + state + "/junit/" + xmls.get(0).getFileName()));
            if (parsed.size() != IDS.size() && error.isEmpty()) error = "Expected six stable test IDs, observed " + parsed.size();
            if (parsed.size() == IDS.size() && error.isEmpty()) {
                long failures = parsed.values().stream().filter(t -> t.status().equals("FAIL")).count();
                long errors = parsed.values().stream().filter(t -> t.status().equals("ERROR")).count();
                String summary = "Tests run: 6, Failures: " + failures + ", Errors: " + errors + ", Skipped: " + skipped;
                if (!output.contains(summary)) error = "Maven output did not confirm the JUnit summary from archived XML";
                else if (state.equals("regression")) {
                    if (code == 0 || !output.contains("BUILD FAILURE") || !output.contains("There are test failures")) error = "Regression did not end as an assertion-driven test failure";
                } else if (code != 0 || !output.contains("BUILD SUCCESS")) error = "Non-regression state did not complete successfully";
            }
            if (error.isEmpty()) {
                try {
                    String excerpt = findSanitizedExcerpt(xmls);
                    if (excerpt == null || !excerpt.contains("eventType=SIGN_IN") || !excerpt.contains("outcome=DENIED") || !excerpt.contains("REQ-SIGNIN-004B")
                        || excerpt.contains("PW-DUMMY-9f31") || excerpt.contains("Fictional-Password-42") || excerpt.contains("TOKEN-DUMMY-a72c")) {
                        error = "Missing or unsafe sanitized excerpt in archived JUnit report";
                    } else {
                        Path excerptFile = evidence.resolve("sanitized-excerpts/" + state + ".txt");
                        Files.createDirectories(excerptFile.getParent());
                        Files.writeString(excerptFile, "Curated excerpt captured from the archived JUnit report; sensitive-looking values are replaced.\n" + excerpt + "\n", StandardCharsets.UTF_8);
                    }
                } catch (Exception ex) { error = "Could not extract sanitized JUnit excerpt: " + ex.getClass().getSimpleName() + ": " + ex.getMessage(); }
            }
            runs.add(new Run(state, code, outputFile.toString(), parsed, skipped, error));
        }
        writeResults(root, runs);
        boolean correct = runs.size() == 3;
        for (Run r : runs) {
            if (!r.error().isEmpty() || r.skipped() != 0 || r.tests().size() != 6) correct = false;
            for (String id : IDS) {
                TestResult t = r.tests().get(id);
                String expected = expected(r.state(), id);
                if (t == null || !expected.equals(t.status())) correct = false;
            }
            boolean shouldFailProcess = r.state().equals("regression");
            if ((r.exitCode() == 0) == shouldFailProcess) correct = false;
        }
        System.out.println("Experiment reports written to results/. Expected outcome pattern " + (correct ? "observed" : "NOT observed") + ".");
        if (!correct) System.exit(1);
    }

    static List<String> command(Path root, String state) {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        List<String> cmd = new ArrayList<>();
        if (os.startsWith("windows")) { cmd.add("cmd.exe"); cmd.add("/c"); cmd.add("mvnw.cmd"); }
        else { cmd.add("./mvnw"); }
        cmd.add("-B"); cmd.add("-DtrimStackTrace=true"); cmd.add("-Daudit.experiment.state=" + state); cmd.add("test");
        return cmd;
    }

    static String expected(String state, String id) {
        return state.equals("regression") && (id.equals("SR-04") || id.equals("SR-05")) ? "FAIL" : "PASS";
    }

    static void writeResults(Path root, List<Run> runs) throws IOException {
        Path results = root.resolve("results"); Files.createDirectories(results);
        StringBuilder csv = new StringBuilder("state,test_id,expected_status,observed_status,evidence_path\n");
        for (Run r : runs) for (String id : IDS) {
            TestResult t = r.tests().get(id);
            String status = t == null ? "NOT RUN" : t.status();
            csv.append(r.state()).append(',').append(id).append(',').append(expected(r.state(), id)).append(',').append(status).append(',')
                .append(t == null ? "" : t.report()).append('\n');
        }
        Files.writeString(results.resolve("results.csv"), csv, StandardCharsets.UTF_8);

        StringBuilder md = new StringBuilder("# AuditLog Lab experiment results\n\nGenerated from archived JUnit XML by `tools/ExperimentRunner.java`. Report date: ").append(Instant.now()).append(".\n\n");
        md.append("## Experimental Setup\n\nThe experiment runs the same Java 17-compatible service and six JUnit 5 tests in three separate Maven processes. Java detected for this run: `").append(System.getProperty("java.version")).append("`; OS: `").append(System.getProperty("os.name")).append("`. Maven Wrapper pins Maven 3.9.11, JUnit Jupiter is pinned at 5.10.0, Maven Resources Plugin at 3.3.1, Maven Compiler Plugin at 3.13.0, and Surefire at 3.5.5. On this Windows run, the normal fixed-suite command was `.\\mvnw.cmd -B test` and the experiment command was `java tools/ExperimentRunner.java`. The runner invoked `cmd.exe /c mvnw.cmd -B -DtrimStackTrace=true -Daudit.experiment.state=<state> test` once per state.\n\n");
        md.append("The baseline and fixed paths both pass the same allowlisted `AuditFormatter` output to the isolated sink. They therefore behave identically for the tested inputs. The regression state adds deterministic synthetic password and token markers in a test-scope sink adapter after rendering. This is a controlled fault-injection experiment, not evidence of an incident or a vulnerability in an external system. Each process exit code and its original JUnit XML/text reports were archived before the next process began.\n\n");
        md.append("## Results\n\n| State | Exit code | Pass | Fail | Error | Skip | Report validation |\n|---|---:|---:|---:|---:|---:|---|\n");
        for (Run r : runs) {
            long pass = r.tests().values().stream().filter(t -> t.status().equals("PASS")).count();
            long fail = r.tests().values().stream().filter(t -> t.status().equals("FAIL")).count();
            long errors = r.tests().values().stream().filter(t -> t.status().equals("ERROR")).count();
            md.append('|').append(r.state()).append('|').append(r.exitCode()).append('|').append(pass).append('|').append(fail).append('|').append(errors).append('|').append(r.skipped()).append('|').append(r.error().isEmpty() ? "complete" : esc(r.error())).append("|\n");
        }
        md.append("\n### Expected versus observed by test ID\n\n| State | Test ID | Expected | Observed | Evidence |\n|---|---|---|---|---|\n");
        for (Run r : runs) for (String id : IDS) {
            TestResult t = r.tests().get(id);
            md.append('|').append(r.state()).append('|').append(id).append('|').append(expected(r.state(), id)).append('|').append(t == null ? "NOT RUN" : t.status()).append('|').append(t == null ? "No report" : "[JUnit XML](" + t.report() + ")").append("|\n");
        }
        md.append("\nThe observed pattern ").append(runs.size() == 3 && runs.stream().allMatch(r -> r.error().isEmpty() && r.skipped() == 0 && IDS.stream().allMatch(id -> Objects.equals(r.tests().get(id) == null ? null : r.tests().get(id).status(), expected(r.state(), id)))) ? "matches" : "does not match").append(" the expected pattern. Run output is preserved under `results/evidence/<state>/run-output.txt`.\n\n");
        md.append("### Interpretation\n\nSR-04 and SR-05 exercise confidentiality against actual rendered text, after checking that expected audit events are present. SR-06 checks that each operation path emits exactly one useful event with its type, outcome, and request ID. A regression-only failure in SR-04/SR-05 shows the suite detects the injected values while behavior and event fields remain intact.\n\n");
        md.append("## Conclusions\n\nThe experiment shows whether these six automated tests detect this controlled reappearance of synthetic password and token values in this sink while checking troubleshooting fields. It covers only the specified operations, fixtures, and output sink. It does not certify every logging path or prove that authentication is secure.\n");
        Files.writeString(results.resolve("results.md"), md, StandardCharsets.UTF_8);
        writeFigureNotes(root);
    }

    static String esc(String s) { return s.replace("|", "\\|").replace("\n", " "); }
    static void clearDirectory(Path directory) throws IOException {
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) return;
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                if (!path.equals(directory)) Files.delete(path);
            }
        }
    }
    static String findSanitizedExcerpt(List<Path> xmls) throws Exception {
        for (Path xml : xmls) {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setFeature("http://xml.org/sax/features/external-general-entities", false);
            f.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            NodeList outputs = f.newDocumentBuilder().parse(xml.toFile()).getElementsByTagName("system-out");
            for (int i = 0; i < outputs.getLength(); i++) {
                for (String line : outputs.item(i).getTextContent().split("\\R")) {
                    String marker = "SANITIZED_EXCERPT ";
                    int at = line.indexOf(marker);
                    if (at >= 0) return line.substring(at + marker.length()).trim();
                }
            }
        }
        return null;
    }
    static void writeFigureNotes(Path root) throws IOException {
        Files.writeString(root.resolve("results/figure-notes.md"), "# Figure notes\n\n**Caption:** The same denied sign-in audit event in baseline, controlled regression, and fixed runs. The request ID remains visible; injected sensitive-looking values in the regression excerpt are replaced by clearly labeled dummy placeholders.\n\nUse the three excerpts captured from archived JUnit report output in `results/evidence/sanitized-excerpts/`: `baseline.txt`, `regression.txt`, and `fixed.txt`. They correspond to SR-04 request `REQ-SIGNIN-004B`. Original JUnit XML and process output are retained separately in each state's evidence directory.\n", StandardCharsets.UTF_8);
    }
}
