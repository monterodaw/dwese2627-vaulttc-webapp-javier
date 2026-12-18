package org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.services;

import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.User;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.UserProfile;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.mappers.UserProfileMapper;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.repositories.UserProfileRepository;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public UserProfileFormDTO getFormByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));

        UserProfile profile = userProfileRepository.findByUserId(user.getId()).orElse(null);
        return UserProfileMapper.toFormDto(user, profile);
    }

    @Override
    public void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile) {
        logger.info("Actualizando perfil para email={}", email);

        // El usuario se obtiene SIEMPRE del email del usuario logueado, nunca del formulario.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));

        UserProfile profile = userProfileRepository.findByUserId(user.getId()).orElse(null);

        String currentImage = (profile != null) ? profile.getProfileImage() : null;
        String newImage = currentImage;

        // Si se sube una imagen nueva, FileStorageService la valida (tipo, tamaño) y la guarda.
        if (profileImageFile != null && !profileImageFile.isEmpty()) {
            newImage = fileStorageService.store(profileImageFile, "profiles", "userProfile", "profileImageFile");
        }

        if (profile == null) {
            profile = UserProfileMapper.toNewEntity(profileDto, user);
        } else {
            UserProfileMapper.copyToExistingEntity(profileDto, profile);
        }
        profile.setProfileImage(newImage);
        userProfileRepository.save(profile);

        // Solo se borra la imagen antigua cuando ya se ha guardado la nueva.
        if (newImage != null && !newImage.equals(currentImage)) {
            fileStorageService.delete(currentImage);
        }
    }
}