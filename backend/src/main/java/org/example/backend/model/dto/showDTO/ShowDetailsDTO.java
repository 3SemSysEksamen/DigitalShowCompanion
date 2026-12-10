package org.example.backend.model.dto.showDTO;

import org.example.backend.model.dto.adressDTO.AddressDTO;
import org.example.backend.model.enums.InfoPostCategory;
import org.example.backend.model.enums.ShowType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record ShowDetailsDTO(
        int id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        ShowType showType,
        String venueName,
        AddressDTO venueAddress,
        OrganisationInfo organisation,
        List<ShowDayInfo> showDays,
        List<InfoPostInfo> infoPosts
) {
    // Små records
    public record OrganisationInfo(String name, String contact, String phone, String link) {}
    public record ShowDayInfo(int id, LocalDate date, String description,
                              List<ProgramItemInfo> program, List<FacilityInfo> facilities) {}
    public record ProgramItemInfo(LocalTime time, String title) {}
    public record FacilityInfo(String name, String type, String location) {}
    public record InfoPostInfo(String title, String body, String imageUrl, LocalDateTime publishedAt,
                               InfoPostCategory category) {}
}