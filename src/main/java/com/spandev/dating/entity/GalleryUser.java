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

    @Field(type = FieldType.Integer)
    private Integer gender;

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

    @Field(type = FieldType.Integer)
    private Integer partnerAgeFrom;

    @Field(type = FieldType.Integer)
    private Integer partnerAgeTo;

    @Field(type = FieldType.Integer)
    private List<Integer> languages;

    @Field(type = FieldType.Integer)
    private List<Integer> goals;

    @Field(type = FieldType.Integer)
    private List<Integer> interests;

    @Field(type = FieldType.Integer)
    private List<Integer> sports;

    @Field(type = FieldType.Integer)
    private List<Integer> bodyFeatures;

    @Field(type = FieldType.Integer)
    private List<Integer> professions;

    @Field(type = FieldType.Integer)
    private Integer relations;

    @Field(type = FieldType.Integer)
    private Integer children;

    @Field(type = FieldType.Integer)
    private Integer education;

    @Field(type = FieldType.Integer)
    private Integer wealth;

    @Field(type = FieldType.Integer)
    private Integer smoking;

    @Field(type = FieldType.Integer)
    private Integer alcohol;

    @Field(type = FieldType.Integer)
    private Integer zodiac;

    @Field(type = FieldType.Integer)
    private Integer eyes;

    @Field(type = FieldType.Integer)
    private Integer hair;

    @Field(type = FieldType.Integer)
    private Integer pets;

    @Field(type = FieldType.Integer)
    private Integer house;

    @Field(type = FieldType.Integer)
    private Integer auto;

    @Field(type = FieldType.Integer)
    private Integer weight;

    @Field(type = FieldType.Integer)
    private Integer height;

    @Field(type = FieldType.Integer)
    private Integer bodyType;

    @Field(type = FieldType.Long)
    private Long premium;

    @Field(type = FieldType.Long)
    private Long vip;

    @Field(type = FieldType.Boolean)
    private Boolean verified;

}
