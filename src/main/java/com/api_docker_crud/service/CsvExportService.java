package com.api_docker_crud.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Service
public class CsvExportService {

    // Método genérico para exportar qualquer dado
    public ByteArrayInputStream exportToCsv(String[] headers, List<String[]> data) {

        CSVFormat format = CSVFormat.Builder.create()
                .setHeader(headers) // Recebe o cabeçalho
                .build();

        try (
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                PrintWriter writer = new PrintWriter(out);
                CSVPrinter csvPrinter = new CSVPrinter(writer, format);
        ) {
            // Itera sobre a lista de arrays (dados)
            for (String[] record : data) {
                csvPrinter.printRecord((Object[]) record); // Imprime a linha
            }

            csvPrinter.flush();
            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            // É importante lançar uma exceção de runtime aqui, pois IOErrors são irrecuperáveis no fluxo HTTP
            throw new RuntimeException("Falha ao exportar dados para CSV: " + e.getMessage());
        }
    }
}