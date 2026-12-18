package org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.repositories;

import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.Role;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /**
     * Busca el perfil asociado al id de un usuario.
     *
     * @param userId identificador del usuario
     * @return Optional con el perfil si existe
     */
    Optional<UserProfile> findByUserId(Long userId);

    /**
     * Comprueba si existe un perfil asociado al id de un usuario.
     * Equivalente a: existsUserProfileByUserId(userId).
     *
     * @param userId identificador del usuario
     * @return true si existe; false si no
     */
    boolean existsByUserId(Long userId);

}
