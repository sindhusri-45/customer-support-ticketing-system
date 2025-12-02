package com.customer.ticket_support.service.impl;

import com.customer.ticket_support.dto.AppUserDto;
import com.customer.ticket_support.dto.PaginationResponse;
import com.customer.ticket_support.entity.AppUser;
import com.customer.ticket_support.enums.UserRole;
import com.customer.ticket_support.exception_config.DatabaseOperationException;
import com.customer.ticket_support.exception_config.InvalidRequestException;
import com.customer.ticket_support.exception_config.ObjectNotFoundException;
import com.customer.ticket_support.repo.AppUserRepo;
import com.customer.ticket_support.service.AppUserService;
import com.customer.ticket_support.utils.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepo appUserRepo;

    @Override
    public AppUserDto addUser(AppUserDto userDto) {
        if(!Validator.isValid(userDto)){
            throw new IllegalArgumentException("Invalid User");
        }
        try {
            AppUser addedUser = appUserRepo.save(appUserDtoToEntity(userDto));
            return appUserEntityToDto(addedUser);
        }catch (Exception e){
            throw new DatabaseOperationException("Something went wrong, Try again !");
        }
    }

    @Override
    public AppUserDto updateUser(AppUserDto userDto) {
        if (!Validator.isValid(userDto.getId())) {
            throw new IllegalArgumentException("Invalid User");
        }
        try {
            Optional<AppUser> appUser = appUserRepo.findById(userDto.getId());
            if (appUser.isPresent()) {
                AppUser addedUser = appUser.get();
                if(Validator.isValid(userDto.getName())){addedUser.setName(userDto.getName());}
                if(Validator.isValid(userDto.getEmail())){addedUser.setEmail(userDto.getEmail());}
                if(Validator.isValid(userDto.getRole())){addedUser.setRole(UserRole.valueOf(userDto.getRole()));}
                appUserRepo.save(addedUser);
                return appUserEntityToDto(addedUser);
            } else {
                throw new ObjectNotFoundException("User not found ");
            }
        } catch (Exception e) {
            throw new DatabaseOperationException("Something went wrong, Try again !");
        }
    }

    @Override
    public void getAllUsers(PaginationResponse paginationRequest) {
        try {
            int pageNumber = (!Validator.isValid(paginationRequest.getPageNumber())) ? 0 : paginationRequest.getPageNumber();
            int pageSize = (!Validator.isValid(paginationRequest.getPageSize())) ? 10 : paginationRequest.getPageSize();

            Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
            Page<AppUser> usersPage = appUserRepo.findAll(pageable);

            if (usersPage == null || usersPage.isEmpty()) {
                throw new ObjectNotFoundException("No users found!");
            }

            setPaginationForUsers(usersPage, paginationRequest);

        } catch (ObjectNotFoundException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Invalid pagination request: " + e.getMessage());
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Something went wrong while fetching users", e);
        } catch (Exception e) {
            throw new DatabaseOperationException("Unexpected error while fetching users", e);
        }
    }


    @Override
    public AppUserDto getUserById(Long id) {
        try {
            Optional<AppUser> appUser = appUserRepo.findById(id);
            if(appUser.isPresent()){
                AppUserDto appUserDto = appUserEntityToDto(appUser.get());
                return appUserDto;
            }else {
                throw new ObjectNotFoundException("User not found");
            }
        }catch (ObjectNotFoundException e){
            throw e;
        }catch (Exception e){
            throw new DatabaseOperationException("Something went wrong, Try again !");
        }
    }

    @Override
    public String deleteUser(Long id) {
        try {
            Optional<AppUser> optionalAppUser = appUserRepo.findById(id);
            if(optionalAppUser.isEmpty()){
                throw new ObjectNotFoundException("User not Found");
            }
            appUserRepo.delete(optionalAppUser.get());
            return "User Deleted Successfully !";
        }catch (ObjectNotFoundException e){
            throw e;
        }
        catch (Exception e){
            throw new DatabaseOperationException("Something went wrong, Try again !");
        }
    }

    /**
     * Method to Set Pagination for Users
     * @param usersPage
     * @param paginationResponse
     */
    private void setPaginationForUsers(Page<AppUser> usersPage, PaginationResponse paginationResponse) {
        paginationResponse.setPageNumber(usersPage.getNumber());
        paginationResponse.setPageSize(usersPage.getSize());
        paginationResponse.setTotalElements(usersPage.getTotalElements());
        paginationResponse.setTotalPages(usersPage.getTotalPages());
        paginationResponse.setLast(usersPage.isLast());
        List<AppUserDto> userDtos = usersPage.stream()
                .map(this::appUserEntityToDto).toList();
        userDtos.stream().forEach(System.out::println);
        paginationResponse.setUserDtos(userDtos);
    }


    /**
     * Method to convert AppUserDto to AppUser Entity
     * @param dto
     * @return AppUser
     */
    private AppUser appUserDtoToEntity(AppUserDto dto){
        AppUser appUser = new AppUser();
        if(Validator.isValid(dto.getEmail())){
            appUser.setEmail(dto.getEmail());
        }
        if(Validator.isValid(dto.getName())){
            appUser.setName(dto.getName());
        }
        if(Validator.isValid(dto.getRole())){
            appUser.setRole(UserRole.valueOf(dto.getRole()));
        }
        return appUser;
    }


    /**
     * Method to convert AppUser to AppUserDto
     * @param appUser
     * @return AppUserDto
     */
    private AppUserDto appUserEntityToDto(AppUser appUser){
        AppUserDto dto = new AppUserDto();
        if(Validator.isValid(appUser.getId())){
            dto.setId(appUser.getId());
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


