package lt.viko.eif.kmakselis.finalproject.user.mapper;

import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.dto.EmployeeProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.EmployeeProfile;
import lt.viko.eif.kmakselis.finalproject.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for user module entities.
 * Converts User, ClientProfile, and EmployeeProfile to response DTOs.
 *
 * @author kmakselis
 */
@Mapper(componentModel =  "spring")
public interface UserMapper {

    @Mapping(source = "id", target = "id")
    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(source = "user.id", target = "userId")
    ClientProfileResponse toResponse(ClientProfile profile);

    List<ClientProfileResponse> toClientResponseList(List<ClientProfile> profiles);

    @Mapping(source = "user.id", target = "userId")
    EmployeeProfileResponse toResponse(EmployeeProfile profile);

}
