package com.spandev.dating.entity;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Document(indexName = "users")
@Accessors(chain = true)
public class GalleryUser {

    @Id
    private String id;

    @Field(type = FieldType.Text)
    private String uuidId;

    @Field(type = FieldType.Text)
    private String name;

    @Field(type = FieldType.Text)
    private String gender;

    @Field(type = FieldType.Integer)
    private Integer picsCnt;

    @Field(type = FieldType.Text)
    private String avatar;

    @Field(type = FieldType.Long)
    private Long lastActive;

    @Field(type = FieldType.Boolean)
    private Boolean active;

    @Field(type = FieldType.Date)
    private LocalDate birthDate;

    @Field(type = FieldType.Integer)
    private Integer mainRegion;

    @Field(type = FieldType.Integer)
    private List<Integer> secondaryRegions;

    @Field(type = FieldType.Integer)
    private Integer mainCity;

    @Field(type = FieldType.Integer)
    private List<Integer> secondaryCities;

    @Field(type = FieldType.Keyword)
    private List<String> languages;

    @Field(type = FieldType.Keyword)
    private List<String> goals;

    @Field(type = FieldType.Keyword)
    private List<String> interests;

    @Field(type = FieldType.Keyword)
    private List<String> sports;

    @Field(type = FieldType.Keyword)
    private List<String> bodyFeatures;

    @Field(type = FieldType.Keyword)
    private List<String> activities;

    @Field(type = FieldType.Text)
    private String relations;

    @Field(type = FieldType.Text)
    private String children;

    @Field(type = FieldType.Text)
    private String education;

    @Field(type = FieldType.Text)
    private String wealth;

    @Field(type = FieldType.Text)
    private String smoking;

    @Field(type = FieldType.Text)
    private String alcohol;

    @Field(type = FieldType.Text)
    private String zodiac;

    @Field(type = FieldType.Keyword)
    private String eyes;

    @Field(type = FieldType.Keyword)
    private String hair;

    @Field(type = FieldType.Text)
    private String pets;

    @Field(type = FieldType.Text)
    private String house;

    @Field(type = FieldType.Text)
    private String auto;

    @Field(type = FieldType.Integer)
    private Integer weight;

    @Field(type = FieldType.Integer)
    private Integer height;

    @Field(type = FieldType.Text)
    private String body;

    @Field(type = FieldType.Long)
    private Long premium;

    @Field(type = FieldType.Long)
    private Long vip;

    @Field(type = FieldType.Boolean)
    private Boolean verified;

}
