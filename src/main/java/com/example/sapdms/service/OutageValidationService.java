package com.example.sapdms.service;

import com.example.sapdms.dto.OutageCsvRecord;
import com.example.sapdms.dto.ValidatedOutage;
import com.example.sapdms.exceptions.OutageValidationException;
import com.example.sapdms.model.CodeDictionary;
import com.example.sapdms.model.ImportIssueCode;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OutageValidationService {

    private static final Pattern pattern = Pattern.compile("^(AX-[0-9]{2}-TS[0-9]{4})(?:-T[0-9](?:-F[0-9]{2})?)?$");
    private final OutageDateParser outageDateParser;

    public OutageValidationService(OutageDateParser outageDateParser) {
        this.outageDateParser = outageDateParser;
    }

    public ValidatedOutage validate(
            OutageCsvRecord record,
            CodeDictionary dictionary,
            Map<String, String> objectMappings) {

        Instant start = validateStartDate(record.startTs());
        Instant end = validateEndDate(record.endTs());
        if (end != null && end.isBefore(start)) {
            throw new OutageValidationException(ImportIssueCode.END_BEFORE_START, "End date is before start date");
        }

        String outageType = validateCode(dictionary, "OUTAGE_TYPE", record.outageType());

        String reasonCode = record.reasonCode().isBlank()
                ? null
                : validateCode(dictionary, "REASON", record.reasonCode());

        String status = validateCode(dictionary, "STATUS", record.status());

        String dmsCode = resolveDmsCode(record.techPlace().trim(), objectMappings);

        Integer customers = validateCustomers(record.customers());

        String comment = record.comment().isBlank() ? null : record.comment();

        return new ValidatedOutage(
                record.outageId(),
                dmsCode,
                record.techPlace().trim(),
                outageType,
                status,
                reasonCode,
                start,
                end,
                customers,
                comment,
                outageDateParser.parse(record.changedAt())
        );
    }

    private Integer validateCustomers(String customers) {
        if (customers.isBlank()) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(customers);
            if (parsed >= 0) {
                return parsed;
            }
            throw new OutageValidationException(ImportIssueCode.BAD_CUSTOMERS, "Customers can't be negative: " + customers);
        } catch (NumberFormatException e) {
            throw new OutageValidationException(ImportIssueCode.BAD_CUSTOMERS, "Bad customers: " + customers);
        }

    }

    private Instant validateStartDate(String date) {
        try {
            return outageDateParser.parse(date);
        } catch (DateTimeParseException e) {
            throw new OutageValidationException(ImportIssueCode.BAD_DATE, e.getMessage());
        }
    }

    private Instant validateEndDate(String date) {
        try {
            return outageDateParser.parseNullable(date);
        } catch (DateTimeParseException e) {
            throw new OutageValidationException(ImportIssueCode.BAD_DATE, e.getMessage());
        }
    }

    private String validateCode(
            CodeDictionary dictionary,
            String dictionaryName,
            String sourceCode) {

        String targetCode = dictionary.resolve(dictionaryName, sourceCode);
        if (targetCode == null) {
            throw new OutageValidationException(ImportIssueCode.UNKNOWN_CODE, "Unknown code: " + sourceCode + " in " + dictionaryName);
        }
        return targetCode;
    }

    private String resolveDmsCode(
            String techPlace,
            Map<String, String> objectMappings) {

        Matcher matcher = pattern.matcher(techPlace);

        if (matcher.matches()) {
            String sapCode = matcher.group(1);
            String dmsCode = objectMappings.get(sapCode);
            if (dmsCode != null) {
                return dmsCode;
            }
            throw new OutageValidationException(ImportIssueCode.UNMAPPED_TECH_PLACE,
                    "Tech place not mapped: " + techPlace);
        }
        throw new OutageValidationException(
                ImportIssueCode.BAD_TECH_PLACE,
                "Bad tech place: " + techPlace
        );
    }

}
