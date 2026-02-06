package com.bank.receipt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回单处理状态 VO - 用于前端轮询查询状态
 * 简洁结构，只返回状态字段
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptStatusVO {

    /**
     * 处理状态: PENDING | SUCCESS | FAILED
     */
    private String status;
}
