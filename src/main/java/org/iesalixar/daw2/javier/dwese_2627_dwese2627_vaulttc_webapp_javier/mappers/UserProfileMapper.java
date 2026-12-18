package org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.mappers;

import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.User;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.UserProfile;

public class UserProfileMapper {

    public static UserProfileFormDTO toFormDto(User user, UserProfile profile) {
        if (user == null) {
            return null;
        }
        UserProfileFormDTO dto = new UserProfileFormDTO();
        dto.setUserId(user.getId());
        dto.setEmail(user.getEmail());

        if (profile != null) {
            dto.setFirstName(profile.getFirstName());
            dto.setLastName(profile.getLastName());
            dto.setPhoneNumber(profile.getPhoneNumber());
            dto.setProfileImage(profile.getProfileImage());
            dto.setBio(profile.getBio());
            dto.setLocale(profile.getLocale());
        }
        return dto;
    }

    /** Crea un perfil nuevo. La imagen NO se copia aquí: la decide el servicio. */
    public static UserProfile toNewEntity(UserProfileFormDTO dto, User user) {
        if (dto == null || user == null) {
            return null;
        }
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setId(user.getId());
        copyToExistingEntity(dto, profile);
        return profile;
    }

    /** Copia los campos editables. La imagen NO se copia aquí. */
    public static void copyToExistingEntity(UserProfileFormDTO dto, UserProfile profile) {
        if (dto == null || profile == null) {
            return;
        }
        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setBio(dto.getBio());
        profile.setLocale(dto.getLocale());
    }
}