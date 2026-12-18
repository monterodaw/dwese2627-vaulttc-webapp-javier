package org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.exceptions.InvalidFileException;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.javier.dwese_2627_dwese2627_vaulttc_webapp_javier.services.UserProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private static final String VIEW = "views/user-profile/user-profile-form";

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping("/edit")
    public String showProfileForm(Model model, Locale locale, Principal principal) {
        String email = principal.getName();
        logger.info("Mostrando formulario de perfil para {}", email);

        try {
            model.addAttribute("userProfileForm", userProfileService.getFormByEmail(email));
        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el usuario: {}", ex.getMessage());
            model.addAttribute("userProfileForm", new UserProfileFormDTO());
            model.addAttribute("errorMessage", messageSource.getMessage("msg.userProfile.notfound", null, locale));
        } catch (Exception ex) {
            logger.error("Error cargando el perfil: {}", ex.getMessage(), ex);
            model.addAttribute("userProfileForm", new UserProfileFormDTO());
            model.addAttribute("errorMessage", messageSource.getMessage("msg.userProfile.error", null, locale));
        }
        return VIEW;
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("userProfileForm") UserProfileFormDTO profileDto,
                                BindingResult result,
                                @RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
                                RedirectAttributes redirectAttributes,
                                Locale locale,
                                Principal principal) {
        String email = principal.getName();

        if (result.hasErrors()) {
            // Se recuperan de la BD los datos que no se deben fiar del formulario.
            UserProfileFormDTO base = userProfileService.getFormByEmail(email);
            profileDto.setUserId(base.getUserId());
            profileDto.setEmail(base.getEmail());
            profileDto.setProfileImage(base.getProfileImage());
            return VIEW;
        }

        try {
            userProfileService.updateProfile(email, profileDto, profileImageFile);
            redirectAttributes.addFlashAttribute("successMessage",
                    messageSource.getMessage("msg.userProfile.success", null, locale));
        } catch (ResourceNotFoundException ex) {
            logger.warn("No se pudo actualizar el perfil: {}", ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.userProfile.notfound", null, locale));
        } catch (InvalidFileException ex) {
            logger.warn("Imagen de perfil inválida: {}", ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(ex.getMessageKey(), null, locale));
        } catch (Exception ex) {
            logger.error("Error actualizando el perfil: {}", ex.getMessage(), ex);
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.userProfile.error", null, locale));
        }
        return "redirect:/profile/edit";
    }
}