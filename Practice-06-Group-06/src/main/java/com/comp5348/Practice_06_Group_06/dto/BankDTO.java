package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Bank;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BankDTO {
    private Long id;
    private Double balance;

    public BankDTO(Bank bankEntity){
        this.id = bankEntity.getBankId();
        this.balance = bankEntity.getBalance();
    }
}
