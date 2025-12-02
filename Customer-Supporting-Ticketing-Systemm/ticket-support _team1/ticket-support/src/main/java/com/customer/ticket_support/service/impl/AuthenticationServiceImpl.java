package com.customer.ticket_support.service.impl;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.LoginRequest;
import com.customer.ticket_support.dto.PasswordChangeRequest;
import com.customer.ticket_support.dto.SignUpRequest;
import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.exception_config.DatabaseOperationException;
import com.customer.ticket_support.exception_config.InvalidRequestException;
import com.customer.ticket_support.exception_config.ObjectNotFoundException;
import com.customer.ticket_support.repo.AppUserRepo;
import com.customer.ticket_support.security_config.JwtUtil;
import com.customer.ticket_support.service.AuthenticationService;
import com.customer.ticket_support.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AppUserRepo appUserRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AppUserDto signUp(SignUpRequest request) {
        try {
            AppUser user = appUserRepo.findByEmail(request.getEmail()).orElse(null);
            if (user != null) {
                if (user.getPassword() != null) {
                    throw new InvalidRequestException("User already registered");
                }
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                AppUser registeredUser = appUserRepo.save(user);
                return appUserEntityToDto(registeredUser);
            }else {
                throw new ObjectNotFoundException("User not found");
            }
        }catch (InvalidRequestException | ObjectNotFoundException e){
            throw e;
        } catch (Exception e){
            throw new DatabaseOperationException("Something went wrong while register, try again!");
        }
    }

    @Override
    public String login(LoginRequest request) {
        try {
            AppUser user = appUserRepo.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));

            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                throw new InvalidRequestException("SignUp First before Login");
            }

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new InvalidRequestException("Invalid credentials");
            }
            return jwtUtil.generateToken(user);
        } catch (ObjectNotFoundException | InvalidRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while Login, try again!");
        }
    }

    @Override
    public void changePassword(PasswordChangeRequest request) {
        try {
            AppUser user = appUserRepo.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ObjectNotFoundException("User not found"));
            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                throw new InvalidRequestException("Old password is incorrect");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            appUserRepo.save(user);
        } catch (ObjectNotFoundException | InvalidRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong while changing password, Try again!");
        }
    }

    /**
     * Method to convert AppUser to AppUserDto
     * @param appUser
     * @return AppUserDto
     */
    private AppUserDto appUserEntityToDto(AppUser appUser){
        AppUserDto dto = new AppUserDto();
        if(Validator.isValid(appUser.getId())){
            dto.setId(dto.getId());
        }
        if(Validator.isValid(appUser.getEmail())){
            dto.setEmail(appUser.getEmail());
        }
        if(Validator.isValid(appUser.getName())){
            dto.setName(appUser.getName());
        }
        if(Validator.isValid(appUser.getRole())){
            dto.setRole(appUser.getRole().name());
        }
        return dto;
    }
}
