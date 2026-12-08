package org.example.backend.model.dto.ShowDTO;

import org.example.backend.model.InfoPost;
import org.example.backend.model.Organisation;
import org.example.backend.model.address.PostalCode;
import org.example.backend.model.dto.adressDTO.AddressMapper;
import org.example.backend.model.show.DogShow;
import org.example.backend.model.show.ShowDay;
import org.example.backend.model.show.Venue;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class DogShowMapper {

    private final AddressMapper addressMapper;

    public DogShowMapper(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }
        public DogShowDTO toDogShowDTO(DogShow show) {
            return new DogShowDTO(
            show.getId(),
            show.getName(),
            show.getStartDate(),
            show.getEndDate(),
            show.getShowType(),
            show.getOrganisation() != null ? show.getOrganisation().getName() : null,
            show.getVenue() != null ? show.getVenue().getName() : null

            );
        }

    public ShowDetailsDTO toDetailsDTO(DogShow show, List<ShowDay> showDays) {
        Venue venue = show.getVenue();
        Organisation org = show.getOrganisation();

        // Dagene i datoorden
        List<ShowDetailsDTO.ShowDayInfo> days = showDays.stream()
                .sorted(Comparator.comparing(ShowDay::getShowDate))
                .map(day -> new ShowDetailsDTO.ShowDayInfo(
                        day.getId(),
                        day.getShowDate(),
                        day.getDescription()))
                .toList();

        // Opslagene fra alle dage samlet i én liste (flatMap), sorteret efter offentliggørelse
        List<ShowDetailsDTO.InfoPostInfo> posts = showDays.stream()
                .flatMap(day -> day.getInfoPosts().stream())
                .sorted(Comparator.comparing(InfoPost::getPublishedAt))
                .map(post -> new ShowDetailsDTO.InfoPostInfo(
                        post.getTitle(),
                        post.getBody(),
                        post.getImageUrl(),
                        post.getPublishedAt()))
                .toList();

        return new ShowDetailsDTO(
                show.getId(),
                show.getName(),
                show.getStartDate(),
                show.getEndDate(),
                show.getShowType(),
                venue != null ? venue.getName() : null,
                venue != null && venue.getAddress() != null
                        ? addressMapper.addressToDTO(venue.getAddress())
                        : null,
                org != null
                        ? new ShowDetailsDTO.OrganisationInfo(org.getName(), org.getContact(), org.getPhone(), org.getLink())
                        : null,
                days,
                posts
        );
    }

    // ---------- Hjælper ----------
    // "7000 Fredericia", eller null hvis noget i kæden mangler
    private String cityOf(Venue venue) {
        if (venue == null || venue.getAddress() == null || venue.getAddress().getPostalCode() == null) {
            return null;
        }
        PostalCode pc = venue.getAddress().getPostalCode();
        return pc.getPostalCodeName() + " " + pc.getCity();
    }
}





