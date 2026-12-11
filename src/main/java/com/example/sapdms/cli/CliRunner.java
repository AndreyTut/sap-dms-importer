package com.example.sapdms.cli;

import com.example.sapdms.service.MappingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

@Component
public class CliRunner implements CommandLineRunner {


    private final MappingService mappingService;

    public CliRunner(MappingService mappingService) {
        this.mappingService = mappingService;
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
                // TODO: implement outage import
                throw new UnsupportedOperationException(
                        "Outage import is not implemented yet"
                );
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
