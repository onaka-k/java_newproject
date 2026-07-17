package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cmcm23")
@Getter
@Setter
@NoArgsConstructor
public class Cmcm23 {

    @EmbeddedId
    private Cmcm23Id id;

    @Column(name = "gyoumu_name")
    private String gyoumuName;

    @Column(name = "kinou_name")
    private String kinouName;

    @Column(name = "junjo")
    private Integer junjo;
}
