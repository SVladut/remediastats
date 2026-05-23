package com.example.remediaStats.DTO.deduplicate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FirmaDeduplicateDto {

    @JsonProperty("company_name")
    private String companyName;

    @JsonProperty("short_name")
    private String shortName;

    public FirmaDeduplicateDto() {
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }
}