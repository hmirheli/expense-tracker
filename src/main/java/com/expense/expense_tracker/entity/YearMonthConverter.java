package com.expense.expense_tracker.entity;

import jakarta.persistence.AttributeConverter;

import java.time.YearMonth;

public class YearMonthConverter implements AttributeConverter<YearMonth, String> {


    @Override
    public String convertToDatabaseColumn(YearMonth yearMonth) {
        return yearMonth == null ? null : yearMonth.toString();
    }

    @Override
    public YearMonth convertToEntityAttribute(String value) {
        return value == null ? null : YearMonth.parse(value);
    }
}
