package com.example.sapdms.cli;

import com.example.sapdms.service.MappingService;
import com.example.sapdms.service.OutageImportService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class CliRunner implements CommandLineRunner {


    private final MappingService mappingService;
    private final OutageImportService outageImportService;

    public CliRunner(
            MappingService mappingService,
            OutageImportService outageImportService
    ) {
        this.mappingService = mappingService;
        this.outageImportService = outageImportService;
    }


    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            throw new IllegalArgumentException("No arguments provided");
        }

        switch (args[0]) {
            case "mapping" -> {
                if (args.length < 2) {
                    throw new IllegalArgumentException(
                            "Mapping directory is required"
                    );
                }

                mappingService.importMapping(Path.of(args[1]));
            }

            case "outages" -> {
                if (args.length < 2) {
                    throw new IllegalStateException("outages.csv path required");
                }
                outageImportService.importOutages(Path.of(args[1]));
            }

            case "serve" -> {
                // No additional action required
            }

            default -> throw new IllegalArgumentException(
                    "Unknown command: " + args[0]
            );
        }
    }
}
