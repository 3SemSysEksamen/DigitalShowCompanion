package org.example.backend.model.dto.searchDTO;

public record SearchResultDTO (
        String type,   // "GROUP", "BREED", "RING" eller "DOG"
        int id,
        String label, // teksten der vises i dropdown
        String link // hash-ruten frontend skal hoppe til
){

}
