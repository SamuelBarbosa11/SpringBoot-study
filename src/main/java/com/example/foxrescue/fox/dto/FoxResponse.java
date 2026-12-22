package com.example.foxrescue.fox.dto;

import com.example.foxrescue.fox.domain.Fox;
import com.example.foxrescue.fox.domain.FoxSpecies;
import com.example.foxrescue.fox.domain.RescueStatus;

public record FoxResponse(
        Long id,
        String name,
        FoxSpecies species,
        Integer ageMonths,
        RescueStatus status
) {
    public static FoxResponse from(Fox fox) {
        return new FoxResponse(
                fox.getId(),
                fox.getName(),
                fox.getSpecies(),
                fox.getAgeMonths(),
                fox.getStatus()
        );
    }
}
