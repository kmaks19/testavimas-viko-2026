package lt.viko.eif.kmakselis.finalproject.user.mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.dto.EmployeeProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.EmployeeProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-19T14:19:57+0200",
    comments = "version: 1.7.0.Beta1, compiler: javac, environment: Java 25.0.3 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        Long id = null;
        String email = null;
        String role = null;
        boolean active = false;
        boolean emailVerified = false;
        LocalDateTime lastLogin = null;
        LocalDateTime createdAt = null;

        id = user.getId();
        email = user.getEmail();
        if ( user.getRole() != null ) {
            role = user.getRole().name();
        }
        active = user.isActive();
        emailVerified = user.isEmailVerified();
        lastLogin = user.getLastLogin();
        createdAt = user.getCreatedAt();

        UserResponse userResponse = new UserResponse( id, email, role, active, emailVerified, lastLogin, createdAt );

        return userResponse;
    }

    @Override
    public List<UserResponse> toResponseList(List<User> users) {
        if ( users == null ) {
            return null;
        }

        List<UserResponse> list = new ArrayList<UserResponse>( users.size() );
        for ( User user : users ) {
            list.add( toResponse( user ) );
        }

        return list;
    }

    @Override
    public ClientProfileResponse toResponse(ClientProfile profile) {
        if ( profile == null ) {
            return null;
        }

        Long userId = null;
        Long clientId = null;
        String firstName = null;
        String lastName = null;
        LocalDate birthDate = null;
        String country = null;
        String phoneNumber = null;
        String username = null;
        String profilePicture = null;
        LocalDateTime updatedAt = null;

        userId = profileUserId( profile );
        clientId = profile.getClientId();
        firstName = profile.getFirstName();
        lastName = profile.getLastName();
        birthDate = profile.getBirthDate();
        country = profile.getCountry();
        phoneNumber = profile.getPhoneNumber();
        username = profile.getUsername();
        profilePicture = profile.getProfilePicture();
        updatedAt = profile.getUpdatedAt();

        ClientProfileResponse clientProfileResponse = new ClientProfileResponse( clientId, userId, firstName, lastName, birthDate, country, phoneNumber, username, profilePicture, updatedAt );

        return clientProfileResponse;
    }

    @Override
    public List<ClientProfileResponse> toClientResponseList(List<ClientProfile> profiles) {
        if ( profiles == null ) {
            return null;
        }

        List<ClientProfileResponse> list = new ArrayList<ClientProfileResponse>( profiles.size() );
        for ( ClientProfile clientProfile : profiles ) {
            list.add( toResponse( clientProfile ) );
        }

        return list;
    }

    @Override
    public EmployeeProfileResponse toResponse(EmployeeProfile profile) {
        if ( profile == null ) {
            return null;
        }

        Long userId = null;
        Long employeeId = null;
        Long firstName = null;
        Long lastName = null;
        LocalDate birthDate = null;
        LocalDate hireDate = null;
        String phoneNumber = null;
        String profilePicture = null;
        LocalDateTime updatedAt = null;

        userId = profileUserId1( profile );
        employeeId = profile.getEmployeeId();
        if ( profile.getFirstName() != null ) {
            firstName = Long.parseLong( profile.getFirstName() );
        }
        if ( profile.getLastName() != null ) {
            lastName = Long.parseLong( profile.getLastName() );
        }
        birthDate = profile.getBirthDate();
        hireDate = profile.getHireDate();
        phoneNumber = profile.getPhoneNumber();
        profilePicture = profile.getProfilePicture();
        updatedAt = profile.getUpdatedAt();

        EmployeeProfileResponse employeeProfileResponse = new EmployeeProfileResponse( employeeId, userId, firstName, lastName, birthDate, hireDate, phoneNumber, profilePicture, updatedAt );

        return employeeProfileResponse;
    }

    private Long profileUserId(ClientProfile clientProfile) {
        User user = clientProfile.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }

    private Long profileUserId1(EmployeeProfile employeeProfile) {
        User user = employeeProfile.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }
}
