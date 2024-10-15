package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Email;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailDTO {
    private Long id;
    private String name;
    private String content;

    public EmailDTO(Email emailEntity){
        this.id = emailEntity.getEmailId();
        this.name = emailEntity.getEmailName();
        this.content = emailEntity.getEmailContent();
    }
}
