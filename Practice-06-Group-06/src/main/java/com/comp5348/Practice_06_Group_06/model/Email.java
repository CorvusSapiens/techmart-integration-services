package com.comp5348.Practice_06_Group_06.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
public class Email {
    @Id
    @GeneratedValue
    private long emailId;

    @Column(nullable = false)
    private String emailName;

    @Column(nullable = false)
    private String emailContent;

    public Email(String emailName, String emailContent){
        this.emailName = emailName;
        this.emailContent = emailContent;
    }

}
