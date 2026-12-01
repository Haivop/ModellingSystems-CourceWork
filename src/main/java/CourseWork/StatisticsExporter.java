package CourseWork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StatisticsExporter {
    private static final String DELIMITER = ";";
    private static final String UTF8_BOM = "\uFEFF";

    /**
     * Дописує результати одного прогону у CSV-файл
     * statistics-<simTime>-<warmup>-<iterations>.csv
     */
    public static void exportRun(
            Path directory,
            double simTime,
            double warmup,
            int iterations,
            String[] configNames,
            LaundryConfig config,
            String[] outputVariablesNames,
            Map<String, double[]> outputVariables
    ) throws IOException {

        double[] configValues = config.configToValues();

        if (configNames.length != configValues.length) {
            throw new IllegalArgumentException("configNames і значення LaundryConfig мають різну довжину: "
                    + configNames.length + " vs " + configValues.length);
        }

        Files.createDirectories(directory);
        Path file = directory.resolve(String.format("statistics-%s-%s-%d.csv",
                formatForName(simTime), formatForName(warmup), iterations));

        boolean isNew = !Files.exists(file) || Files.size(file) == 0;
        int runNumber = 1;

        StringBuilder sb = new StringBuilder();

        if (isNew) {
            sb.append(UTF8_BOM);
            List<String> header = new ArrayList<>();
            header.add("Номер прогону");
            header.addAll(Arrays.asList(configNames));
            header.addAll(Arrays.asList(outputVariablesNames));
            sb.append(joinRow(header)).append(System.lineSeparator());
        } else {
            try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
                long nonEmpty = lines.filter(l -> !l.isBlank()).count();
                runNumber = (int) Math.max(nonEmpty, 1);
            }
        }

        List<String> row = new ArrayList<>();
        row.add(String.valueOf(runNumber));
        for (double v : configValues) row.add(formatNumber(v));

        for (String name : outputVariablesNames) {
            double[] s = outputVariables.get(name);
            row.add(s == null ? "" : formatNumber(s[1]));
        }
        sb.append(joinRow(row)).append(System.lineSeparator());

        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static void exportTransientPeriodStatistics(
            Path directory, String fileName,
            double[][] means, double dt
    ) throws IOException {
        int runs = means.length, N = means[0].length;

        Files.createDirectories(directory);
        Path file = directory.resolve(fileName);

        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write(UTF8_BOM);

            List<String> header = new ArrayList<>();
            header.add("time");
            for (int j = 0; j < runs; j++) header.add("run" + (j + 1));
            header.add("maxdiff");
            bw.write(joinRow(header));
            bw.newLine();

            for (int i = 0; i < N; i++) {
                List<String> row = new ArrayList<>();
                row.add(formatNumber(i * dt));

                double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
                for (int j = 0; j < runs; j++) {
                    double v = means[j][i];
                    min = Math.min(min, v);
                    max = Math.max(max, v);
                    row.add(formatNumber(v));
                }
                row.add(formatNumber(max - min));

                bw.write(joinRow(row));
                bw.newLine();
            }
        }
    }

    static void exportRegressionAnalysisResult(
            Path path, double[][] plan, String[] factors,
            double[][] results, double[] averages, double[] variances
    ) throws IOException {
        List<String> lines = new ArrayList<>();
        List<String> h = new ArrayList<>();
        h.add("point");

        for (String f : factors) h.add("x_" + f);
        for(int i = 1; i < results.length + 1; i++) h.add("y_" + i);
        lines.add(String.join(DELIMITER, h.stream().map(StatisticsExporter::escape).toList()));
        for (int i = 0; i < plan.length; i++) {
            List<String> row = new ArrayList<>();
            row.add(String.valueOf(i));
            for (double v : plan[i]) row.add(formatNumber(v));
            for (double[] v : results) {
                row.add(formatNumber(v[i]));
            }
            if(results.length > 1) {
                row.add(formatNumber(averages[i]));
                row.add(formatNumber(variances[i]));
            }
            lines.add(String.join(DELIMITER, row));
        }
        writeCsv(path, lines);
    }

    static void writeCsv(Path path, List<String> lines) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        String text = "\uFEFF" + String.join("\r\n", lines) + "\r\n";
        Files.write(path, text.getBytes(StandardCharsets.UTF_8));
    }

    private static String joinRow(List<String> cells) {
        return cells.stream().map(StatisticsExporter::escape)
                .collect(Collectors.joining(DELIMITER));
    }

    private static String escape(String s) {
        if (s.contains(DELIMITER) || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String formatNumber(double v) {
        if (v == Math.rint(v) && !Double.isInfinite(v)) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v).replace('.', ',');
    }

    private static String formatForName(double v) {
        if (v == Math.rint(v)) return String.valueOf((long) v);
        return String.valueOf(v).replace('.', '_');
    }
}
