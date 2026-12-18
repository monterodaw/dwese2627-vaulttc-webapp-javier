package org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.services;


import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserCreateDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserDetailDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserUpdateDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.Role;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.entities.User;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.mappers.UserMapper;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.repositories.RoleRepository;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    // Política de caducidad de contraseña expresada en días.
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Page<UserDTO> list(Pageable pageable) {
        logger.info("Listing users with pagination: {}", pageable);

        Page<UserDTO> users = userRepository.findAll(pageable).map(UserMapper::toDTO);

        logger.info("Retrieved {} users from a total of {}.",
                users.getNumberOfElements(), users.getTotalElements());

        return users;
    }

    @Override
    public List<Role> listAllRoles() {
        logger.info("Listing all roles for user selection.");

        List<Role> roles = roleRepository.findAll();

        logger.info("Retrieved {} roles for user selection.", roles.size());

        return roles;
    }

    @Override
    public UserUpdateDTO getForEdit(Long id) {
        logger.info("Retrieving user with id: {} for editing.", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toUpdateDTO(user);
    }

    @Override
    public void create(UserCreateDTO dto) {
        logger.info("Creating a new user.");

        if (userRepository.existsByEmail(dto.getEmail())) {
            logger.warn("Cannot create user: email already exists.");
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        applyPasswordExpiryPolicy(dto);

        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Retrieved {} roles for the new user.", roles.size());

        User user = UserMapper.toEntity(dto, roles);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        userRepository.save(user);

        logger.info("User creation completed for id: {}", user.getId());
    }

    @Override
    public void update(UserUpdateDTO dto) {
        logger.info("Updating user with id: {}", dto.getId());

        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
            logger.warn("Cannot update user with id: {}. Email already exists.", dto.getId());
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        User user = userRepository.findById(dto.getId())
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", dto.getId());
                    return new ResourceNotFoundException("user", "id", dto.getId());
                });

        applyPasswordExpiryPolicy(dto);

        HashSet<Role> roles = new HashSet<>(roleRepository.findAllByIdIn(dto.getRoleIds()));

        logger.info("Retrieved {} roles for user with id: {}", roles.size(), dto.getId());

        UserMapper.copyToExistingEntity(dto, user, roles);

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        userRepository.save(user);

        logger.info("User update completed for id: {}", user.getId());
    }

    @Override
    public void delete(Long id) {
        logger.info("Deleting user with id: {}", id);

        if (!userRepository.existsById(id)) {
            logger.warn("Cannot delete user. User with id: {} not found.", id);
            throw new ResourceNotFoundException("user", "id", id);
        }

        userRepository.deleteById(id);

        logger.info("User deletion completed for id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetailDTO getDetail(Long id) {
        logger.info("Retrieving details for user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User with id: {} not found.", id);
                    return new ResourceNotFoundException("user", "id", id);
                });

        return UserMapper.toDetailDTO(user);
    }

    private void applyPasswordExpiryPolicy(UserCreateDTO dto) {
        logger.debug("Applying password expiry policy to user creation.");

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }

    private void applyPasswordExpiryPolicy(UserUpdateDTO dto) {
        logger.debug("Applying password expiry policy to user with id: {}", dto.getId());

        LocalDateTime lastPasswordChange = dto.getLastPasswordChange();

        if (lastPasswordChange == null) {
            lastPasswordChange = LocalDateTime.now();
            dto.setLastPasswordChange(lastPasswordChange);
        }

        dto.setPasswordExpiresAt(lastPasswordChange.plusDays(PASSWORD_EXPIRY_DAYS));
    }
}
