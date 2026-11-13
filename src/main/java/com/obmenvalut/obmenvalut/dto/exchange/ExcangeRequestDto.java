package com.obmenvalut.obmenvalut.dto.exchange;

import java.util.Objects;

public class ExcangeRequestDto {
    private String from;
    private String to;
    private String amount;

    public ExcangeRequestDto(String from, String to, String amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getAmount() {
        return amount;
    }

}
