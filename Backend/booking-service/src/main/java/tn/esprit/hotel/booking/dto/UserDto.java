package tn.esprit.hotel.booking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(UUID id, String nom, String prenom, String email) {
}