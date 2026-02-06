package com.bank.receipt.util;

import java.util.HashMap;
import java.util.Map;

public class FieldMappingUtil {

    private static final Map<String, String> FIELD_SYNONYMS = new HashMap<>();

    static {
        FIELD_SYNONYMS.put("付款人", "payer");
        FIELD_SYNONYMS.put("付款方", "payer");
        FIELD_SYNONYMS.put("汇款人", "payer");
        FIELD_SYNONYMS.put("汇款方", "payer");
        FIELD_SYNONYMS.put("转出人", "payer");
        FIELD_SYNONYMS.put("转出方", "payer");
        FIELD_SYNONYMS.put("付款账户户名", "payer");
        FIELD_SYNONYMS.put("汇款账户户名", "payer");
        FIELD_SYNONYMS.put("转出账户户名", "payer");

        FIELD_SYNONYMS.put("收款人", "payee");
        FIELD_SYNONYMS.put("收款方", "payee");
        FIELD_SYNONYMS.put("收款账户户名", "payee");
        FIELD_SYNONYMS.put("转入人", "payee");
        FIELD_SYNONYMS.put("转入方", "payee");
        FIELD_SYNONYMS.put("收款账户名称", "payee");

        FIELD_SYNONYMS.put("金额", "amount");
        FIELD_SYNONYMS.put("交易金额", "amount");
        FIELD_SYNONYMS.put("转账金额", "amount");
        FIELD_SYNONYMS.put("付款金额", "amount");
        FIELD_SYNONYMS.put("收款金额", "amount");
        FIELD_SYNONYMS.put("交易金额(小写)", "amount");
        FIELD_SYNONYMS.put("金额(小写)", "amount");
        FIELD_SYNONYMS.put("人民币", "amount");
        FIELD_SYNONYMS.put("CNY", "amount");

        FIELD_SYNONYMS.put("账号", "account");
        FIELD_SYNONYMS.put("付款账号", "account");
        FIELD_SYNONYMS.put("收款账号", "account");
        FIELD_SYNONYMS.put("转出账号", "account");
        FIELD_SYNONYMS.put("转入账号", "account");
        FIELD_SYNONYMS.put("付款账户", "account");
        FIELD_SYNONYMS.put("收款账户", "account");
        FIELD_SYNONYMS.put("交易账号", "account");
        FIELD_SYNONYMS.put("银行卡号", "account");

        FIELD_SYNONYMS.put("日期", "date");
        FIELD_SYNONYMS.put("交易日期", "date");
        FIELD_SYNONYMS.put("交易时间", "date");
        FIELD_SYNONYMS.put("日期时间", "date");
        FIELD_SYNONYMS.put("记账日期", "date");
        FIELD_SYNONYMS.put("业务日期", "date");
        FIELD_SYNONYMS.put("操作日期", "date");

        FIELD_SYNONYMS.put("交易类型", "transactionType");
        FIELD_SYNONYMS.put("业务类型", "transactionType");
        FIELD_SYNONYMS.put("交易方式", "transactionType");
        FIELD_SYNONYMS.put("转账方式", "transactionType");
        FIELD_SYNONYMS.put("交易摘要", "transactionType");
        FIELD_SYNONYMS.put("摘要", "transactionType");

        FIELD_SYNONYMS.put("银行", "bankName");
        FIELD_SYNONYMS.put("银行名称", "bankName");
        FIELD_SYNONYMS.put("开户行", "bankName");
        FIELD_SYNONYMS.put("开户银行", "bankName");
        FIELD_SYNONYMS.put("付款银行", "bankName");
        FIELD_SYNONYMS.put("收款银行", "bankName");

        FIELD_SYNONYMS.put("备注", "remark");
        FIELD_SYNONYMS.put("附言", "remark");
        FIELD_SYNONYMS.put("用途", "remark");
        FIELD_SYNONYMS.put("摘要说明", "remark");
        FIELD_SYNONYMS.put("交易备注", "remark");
    }

    public static String normalizeFieldName(String fieldName) {
        if (fieldName == null) {
            return null;
        }
        return FIELD_SYNONYMS.getOrDefault(fieldName.trim(), fieldName);
    }

    public static Map<String, String> getAllSynonyms() {
        return new HashMap<>(FIELD_SYNONYMS);
    }
}
