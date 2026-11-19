package lt.viko.eif.kmakselis.finalproject.game.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import lt.viko.eif.kmakselis.finalproject.game.dto.DlcResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameDiscountResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameKeyResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.game.entity.GameDiscount;
import lt.viko.eif.kmakselis.finalproject.game.entity.GameKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.Genre;
import lt.viko.eif.kmakselis.finalproject.game.entity.Publisher;
import lt.viko.eif.kmakselis.finalproject.game.entity.Review;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-19T14:20:00+0200",
    comments = "version: 1.7.0.Beta1, compiler: javac, environment: Java 25.0.3 (Eclipse Adoptium)"
)
@Component
public class GameMapperImpl implements GameMapper {

    @Override
    public GameResponse toResponse(Game game) {
        if ( game == null ) {
            return null;
        }

        String publisherName = null;
        String ageRating = null;
        Long gameId = null;
        String title = null;
        String description = null;
        BigDecimal price = null;
        LocalDate releaseDate = null;
        String imageUrl = null;
        LocalDateTime createdAt = null;

        publisherName = gamePublisherName( game );
        if ( game.getAgeRating() != null ) {
            ageRating = game.getAgeRating().name();
        }
        gameId = game.getGameId();
        title = game.getTitle();
        description = game.getDescription();
        price = game.getPrice();
        releaseDate = game.getReleaseDate();
        imageUrl = game.getImageUrl();
        createdAt = game.getCreatedAt();

        GameResponse gameResponse = new GameResponse( gameId, title, description, price, releaseDate, ageRating, imageUrl, publisherName, createdAt );

        return gameResponse;
    }

    @Override
    public List<GameResponse> toResponseList(List<Game> games) {
        if ( games == null ) {
            return null;
        }

        List<GameResponse> list = new ArrayList<GameResponse>( games.size() );
        for ( Game game : games ) {
            list.add( toResponse( game ) );
        }

        return list;
    }

    @Override
    public GenreResponse toResponse(Genre genre) {
        if ( genre == null ) {
            return null;
        }

        Long genreId = null;
        String name = null;

        genreId = genre.getGenreId();
        name = genre.getName();

        GenreResponse genreResponse = new GenreResponse( genreId, name );

        return genreResponse;
    }

    @Override
    public List<GenreResponse> toGenreResponseList(List<Genre> genres) {
        if ( genres == null ) {
            return null;
        }

        List<GenreResponse> list = new ArrayList<GenreResponse>( genres.size() );
        for ( Genre genre : genres ) {
            list.add( toResponse( genre ) );
        }

        return list;
    }

    @Override
    public PublisherResponse toResponse(Publisher publisher) {
        if ( publisher == null ) {
            return null;
        }

        Long publisherId = null;
        String name = null;
        String country = null;
        String email = null;
        String phoneNumber = null;
        String website = null;

        publisherId = publisher.getPublisherId();
        name = publisher.getName();
        country = publisher.getCountry();
        email = publisher.getEmail();
        phoneNumber = publisher.getPhoneNumber();
        website = publisher.getWebsite();

        PublisherResponse publisherResponse = new PublisherResponse( publisherId, name, country, email, phoneNumber, website );

        return publisherResponse;
    }

    @Override
    public List<PublisherResponse> toPublisherResponseList(List<Publisher> publishers) {
        if ( publishers == null ) {
            return null;
        }

        List<PublisherResponse> list = new ArrayList<PublisherResponse>( publishers.size() );
        for ( Publisher publisher : publishers ) {
            list.add( toResponse( publisher ) );
        }

        return list;
    }

    @Override
    public GameKeyResponse toResponse(GameKey gameKey) {
        if ( gameKey == null ) {
            return null;
        }

        Long gameId = null;
        String gameTitle = null;
        Long gameKeyId = null;
        String keyValue = null;
        String status = null;
        LocalDateTime soldAt = null;
        LocalDateTime usedAt = null;

        gameId = gameKeyGameGameId( gameKey );
        gameTitle = gameKeyGameTitle( gameKey );
        gameKeyId = gameKey.getGameKeyId();
        keyValue = gameKey.getKeyValue();
        if ( gameKey.getStatus() != null ) {
            status = gameKey.getStatus().name();
        }
        soldAt = gameKey.getSoldAt();
        usedAt = gameKey.getUsedAt();

        GameKeyResponse gameKeyResponse = new GameKeyResponse( gameKeyId, keyValue, gameId, gameTitle, status, soldAt, usedAt );

        return gameKeyResponse;
    }

    @Override
    public GameDiscountResponse toResponse(GameDiscount gameDiscount) {
        if ( gameDiscount == null ) {
            return null;
        }

        Long gameId = null;
        Long discountId = null;
        BigDecimal salePrice = null;
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        String description = null;

        gameId = gameDiscountGameGameId( gameDiscount );
        discountId = gameDiscount.getDiscountId();
        salePrice = gameDiscount.getSalePrice();
        startDate = gameDiscount.getStartDate();
        endDate = gameDiscount.getEndDate();
        description = gameDiscount.getDescription();

        GameDiscountResponse gameDiscountResponse = new GameDiscountResponse( discountId, gameId, salePrice, startDate, endDate, description );

        return gameDiscountResponse;
    }

    @Override
    public List<GameDiscountResponse> toDiscountResponseList(List<GameDiscount> gameDiscounts) {
        if ( gameDiscounts == null ) {
            return null;
        }

        List<GameDiscountResponse> list = new ArrayList<GameDiscountResponse>( gameDiscounts.size() );
        for ( GameDiscount gameDiscount : gameDiscounts ) {
            list.add( toResponse( gameDiscount ) );
        }

        return list;
    }

    @Override
    public DlcResponse toResponse(Dlc dlc) {
        if ( dlc == null ) {
            return null;
        }

        Long gameId = null;
        String gameTitle = null;
        Long dlcId = null;
        String title = null;
        String description = null;
        BigDecimal price = null;
        LocalDate releaseDate = null;
        String imageUrl = null;

        gameId = dlcGameGameId( dlc );
        gameTitle = dlcGameTitle( dlc );
        dlcId = dlc.getDlcId();
        title = dlc.getTitle();
        description = dlc.getDescription();
        price = dlc.getPrice();
        releaseDate = dlc.getReleaseDate();
        imageUrl = dlc.getImageUrl();

        DlcResponse dlcResponse = new DlcResponse( dlcId, title, description, price, releaseDate, imageUrl, gameId, gameTitle );

        return dlcResponse;
    }

    @Override
    public List<DlcResponse> toDlcResponseList(List<Dlc> dlcs) {
        if ( dlcs == null ) {
            return null;
        }

        List<DlcResponse> list = new ArrayList<DlcResponse>( dlcs.size() );
        for ( Dlc dlc : dlcs ) {
            list.add( toResponse( dlc ) );
        }

        return list;
    }

    @Override
    public ReviewResponse toResponse(Review review) {
        if ( review == null ) {
            return null;
        }

        Long clientId = null;
        String username = null;
        Long gameId = null;
        String gameTitle = null;
        Long reviewId = null;
        Integer rating = null;
        String comment = null;
        LocalDateTime createdAt = null;

        clientId = reviewClientClientId( review );
        username = reviewClientUsername( review );
        gameId = reviewGameGameId( review );
        gameTitle = reviewGameTitle( review );
        reviewId = review.getReviewId();
        rating = review.getRating();
        comment = review.getComment();
        createdAt = review.getCreatedAt();

        ReviewResponse reviewResponse = new ReviewResponse( reviewId, clientId, username, gameId, gameTitle, rating, comment, createdAt );

        return reviewResponse;
    }

    @Override
    public List<ReviewResponse> toReviewResponseList(List<Review> reviews) {
        if ( reviews == null ) {
            return null;
        }

        List<ReviewResponse> list = new ArrayList<ReviewResponse>( reviews.size() );
        for ( Review review : reviews ) {
            list.add( toResponse( review ) );
        }

        return list;
    }

    private String gamePublisherName(Game game) {
        Publisher publisher = game.getPublisher();
        if ( publisher == null ) {
            return null;
        }
        return publisher.getName();
    }

    private Long gameKeyGameGameId(GameKey gameKey) {
        Game game = gameKey.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getGameId();
    }

    private String gameKeyGameTitle(GameKey gameKey) {
        Game game = gameKey.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getTitle();
    }

    private Long gameDiscountGameGameId(GameDiscount gameDiscount) {
        Game game = gameDiscount.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getGameId();
    }

    private Long dlcGameGameId(Dlc dlc) {
        Game game = dlc.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getGameId();
    }

    private String dlcGameTitle(Dlc dlc) {
        Game game = dlc.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getTitle();
    }

    private Long reviewClientClientId(Review review) {
        ClientProfile client = review.getClient();
        if ( client == null ) {
            return null;
        }
        return client.getClientId();
    }

    private String reviewClientUsername(Review review) {
        ClientProfile client = review.getClient();
        if ( client == null ) {
            return null;
        }
        return client.getUsername();
    }

    private Long reviewGameGameId(Review review) {
        Game game = review.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getGameId();
    }

    private String reviewGameTitle(Review review) {
        Game game = review.getGame();
        if ( game == null ) {
            return null;
        }
        return game.getTitle();
    }
}
