package com.bank.receipt.service;

import com.bank.receipt.dto.response.RecognizeResponse;
import com.bank.receipt.entity.LlmResult;
import com.bank.receipt.entity.ValidationResult;
import com.bank.receipt.repository.LlmResultRepository;
import com.bank.receipt.repository.ValidationResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationService {

    private final ValidationResultRepository validationResultRepository;
    private final LlmResultRepository llmResultRepository;

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^[0-9]+(\\.[0-9]{1,2})?$");
    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("^[0-9]{16,19}$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern CHINESE_NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z\\s]{2,50}$");

    public RecognizeResponse.ValidationResultInfo validateFields(String receiptId) {
        LlmResult llmResult = llmResultRepository.findByReceiptId(receiptId)
            .orElseThrow(() -> new RuntimeException("LLM result not found for receiptId: " + receiptId));

        List<String> errors = new ArrayList<>();

        boolean amountValid = validateAmount(llmResult.getAmount(), errors);
        boolean accountValid = validateAccount(llmResult.getAccount(), errors);
        boolean dateValid = validateDate(llmResult.getTransactionDate(), errors);
        boolean payerValid = validateName(llmResult.getPayer(), errors, "付款人");
        boolean payeeValid = validateName(llmResult.getPayee(), errors, "收款人");

        boolean overallValid = amountValid && accountValid && dateValid && payerValid && payeeValid;

        String validationErrors = String.join("; ", errors);

        ValidationResult validationResult = ValidationResult.builder()
            .receiptId(receiptId)
            .amountValid(amountValid)
            .accountValid(accountValid)
            .dateValid(dateValid)
            .payerValid(payerValid)
            .payeeValid(payeeValid)
            .overallValid(overallValid)
            .validationErrors(validationErrors.isEmpty() ? null : validationErrors)
            .build();

        validationResultRepository.save(validationResult);

        log.info("Validation completed for receiptId: {}, overallValid: {}, errors: {}", 
            receiptId, overallValid, validationErrors);

        return RecognizeResponse.ValidationResultInfo.builder()
            .amountValid(amountValid)
            .accountValid(accountValid)
            .dateValid(dateValid)
            .payerValid(payerValid)
            .payeeValid(payeeValid)
            .overallValid(overallValid)
            .validationErrors(validationErrors.isEmpty() ? null : validationErrors)
            .build();
    }

    private boolean validateAmount(String amount, List<String> errors) {
        if (amount == null || amount.trim().isEmpty()) {
            errors.add("金额字段为空");
            return false;
        }

        String cleanedAmount = amount.trim()
            .replace(",", "")
            .replace("，", "")
            .replace("元", "")
            .replace("CNY", "")
            .replace("￥", "")
            .replace("¥", "")
            .trim();

        if (AMOUNT_PATTERN.matcher(cleanedAmount).matches()) {
            try {
                double value = Double.parseDouble(cleanedAmount);
                if (value <= 0) {
                    errors.add("金额必须大于0");
                    return false;
                }
                return true;
            } catch (NumberFormatException e) {
                errors.add("金额格式不正确: " + amount);
                return false;
            }
        }

        errors.add("金额格式不正确: " + amount);
        return false;
    }

    private boolean validateAccount(String account, List<String> errors) {
        if (account == null || account.trim().isEmpty()) {
            errors.add("账号字段为空");
            return false;
        }

        String cleanedAccount = account.trim()
            .replace(" ", "")
            .replace("-", "")
            .replace("_", "");

        if (ACCOUNT_PATTERN.matcher(cleanedAccount).matches()) {
            return true;
        }

        errors.add("账号格式不正确，应为16-19位数字: " + account);
        return false;
    }

    private boolean validateDate(String date, List<String> errors) {
        if (date == null || date.trim().isEmpty()) {
            errors.add("日期字段为空");
            return false;
        }

        String cleanedDate = date.trim();

        if (DATE_PATTERN.matcher(cleanedDate).matches()) {
            try {
                String[] parts = cleanedDate.split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int day = Integer.parseInt(parts[2]);

                if (year < 2000 || year > 2100) {
                    errors.add("日期年份不在有效范围内: " + date);
                    return false;
                }
                if (month < 1 || month > 12) {
                    errors.add("日期月份不正确: " + date);
                    return false;
                }
                if (day < 1 || day > 31) {
                    errors.add("日期天数不正确: " + date);
                    return false;
                }
                return true;
            } catch (Exception e) {
                errors.add("日期格式不正确: " + date);
                return false;
            }
        }

        errors.add("日期格式不正确，应为YYYY-MM-DD格式: " + date);
        return false;
    }

    private boolean validateName(String name, List<String> errors, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            errors.add(fieldName + "字段为空");
            return false;
        }

        String cleanedName = name.trim();

        if (cleanedName.length() < 2 || cleanedName.length() > 50) {
            errors.add(fieldName + "长度应在2-50个字符之间: " + name);
            return false;
        }

        if (CHINESE_NAME_PATTERN.matcher(cleanedName).matches()) {
            return true;
        }

        errors.add(fieldName + "格式不正确: " + name);
        return false;
    }
}
