package fr.uge.booqin.component.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConditionForm(
    @NotBlank(message = "La condition ne peut pas être vide.")
    @Size(max = 100, message = "La condition ne peut dépasser 100 caractères.")
    String condition
) {
}
