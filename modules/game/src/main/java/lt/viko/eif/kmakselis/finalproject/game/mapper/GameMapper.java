package lt.viko.eif.kmakselis.finalproject.game.mapper;

import lt.viko.eif.kmakselis.finalproject.game.dto.*;
import lt.viko.eif.kmakselis.finalproject.game.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for game module entities.
 * Converts Game, Genre, Publisher, Review, DLC, and related entities to DTOs.
 *
 * @author kmakselis
 */
@Mapper(componentModel = "spring")
public interface GameMapper {

    @Mapping(source = "publisher.name", target = "publisherName")
    @Mapping(source = "ageRating", target = "ageRating")
    GameResponse toResponse(Game game);

    List<GameResponse> toResponseList(List<Game> games);

    GenreResponse toResponse(Genre genre);

    List<GenreResponse> toGenreResponseList(List<Genre> genres);

    PublisherResponse toResponse(Publisher publisher);

    List<PublisherResponse> toPublisherResponseList(List<Publisher> publishers);

    @Mapping(source = "game.gameId", target = "gameId")
    @Mapping(source = "game.title", target = "gameTitle")
    GameKeyResponse toResponse(GameKey gameKey);

    @Mapping(source = "game.gameId", target = "gameId")
    GameDiscountResponse toResponse(GameDiscount gameDiscount);

    List<GameDiscountResponse> toDiscountResponseList(List<GameDiscount> gameDiscounts);

    @Mapping(source = "game.gameId", target = "gameId")
    @Mapping(source = "game.title", target = "gameTitle")
    DlcResponse toResponse(Dlc dlc);

    List<DlcResponse> toDlcResponseList(List<Dlc> dlcs);

    @Mapping(source = "client.clientId", target = "clientId")
    @Mapping(source = "client.username", target = "username")
    @Mapping(source = "game.gameId", target = "gameId")
    @Mapping(source = "game.title", target = "gameTitle")
    ReviewResponse toResponse(Review review);

    List<ReviewResponse> toReviewResponseList(List<Review> reviews);
}
