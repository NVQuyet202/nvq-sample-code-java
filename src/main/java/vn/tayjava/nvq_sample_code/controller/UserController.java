package vn.tayjava.nvq_sample_code.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.tayjava.nvq_sample_code.configuration.Translator;
import vn.tayjava.nvq_sample_code.dto.request.UserRequestDTO;
import vn.tayjava.nvq_sample_code.dto.response.ResponseData;
import vn.tayjava.nvq_sample_code.dto.response.ResponseError;
import vn.tayjava.nvq_sample_code.dto.response.UserDetailResponse;
import vn.tayjava.nvq_sample_code.exception.ResourceNotFoundException;
import vn.tayjava.nvq_sample_code.service.impl.UserServiceImpl;
import vn.tayjava.nvq_sample_code.util.UserStatus;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "User Controller")
@RequiredArgsConstructor
public class UserController {

    private final  UserServiceImpl userService;

    @Operation(summary = "Add user", description = "API create new user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseData<Long> addUser(@Valid @RequestBody UserRequestDTO userDTO) {
        try {
            long userId = userService.saveUser(userDTO);
            return new ResponseData<>(HttpStatus.CREATED.value(), Translator.toLocale("user.add.success"),userId);
        } catch (Exception e){
            log.error("errorMessage={}", e.getMessage(), e.getCause());
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("user.add.failed"));
        }
    }

    @PutMapping("/{userId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseData<UserRequestDTO> updateUser (@PathVariable @Min(1) int userId,@Valid @RequestBody UserRequestDTO userDTO){
        System.out.println("ID update" + userId);
        try {
            userService.updateUser(userId,userDTO);
            return new ResponseData<>(HttpStatus.ACCEPTED.value(),Translator.toLocale("user.update.success"));

        } catch (Exception e) {
            log.error("errorMessage={}", e.getMessage(), e.getCause());
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("user.update.failed"));
        }

    }

    @PatchMapping("/{userId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseData changeStatus (@PathVariable @Min(1) int userId, @RequestParam UserStatus status){
        log.info("ID status update with userId={} and status={}", userId, status);
        try {
            userService.changeStatus(userId,status);
            return new ResponseData<>(HttpStatus.ACCEPTED.value(),Translator.toLocale("user.update.success"));

        } catch (Exception e) {
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("user.update.failed"));
        }

    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseData<?> deleteUser(@PathVariable @Min(1) int userId) {
        log.info("ID User delete with userId={}", userId);
        try {
            userService.deleteUser(userId);
            return new ResponseData<>(HttpStatus.NO_CONTENT.value(),Translator.toLocale("user.delete.success"));

        } catch (Exception e) {
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("user.delete.failed"));
        }
    }

    @GetMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseData<UserDetailResponse> getUser(@PathVariable @Min(1) int userId){
       log.info("User Id get detail infor with userId={}", userId);
        try {
            UserDetailResponse data = userService.getUser(userId);
            return new ResponseData<>(HttpStatus.OK.value(),Translator.toLocale("get.user.success"),data);

        } catch (ResourceNotFoundException e) {
            log.error("ErrorMessage={}",e.getMessage(),e.getCause());
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("get.user.failed"));
        }
    }

    @GetMapping("/list")
    @ResponseStatus(HttpStatus.OK)
    public ResponseData<?> getListUser(@RequestParam(defaultValue = "0") int pageNo,
                                                              @RequestParam(defaultValue = "10") int pageSize,
                                                              @RequestParam(required = false) String sortBy){
        log.info("User Id get detail infor with pageNo={} pageSize={}", pageNo, pageSize);

        try {
            return new ResponseData(HttpStatus.OK.value(),Translator.toLocale("get.list.user.success"),userService.getAllUserWithSortBy(pageNo,pageSize,sortBy));
        } catch (Exception e) {
            log.error("ErrorMessage={}",e.getMessage(),e.getCause());
            return new ResponseError(HttpStatus.BAD_REQUEST.value(),Translator.toLocale("get.list.user.failed"));
        }

    }

    @Operation(summary = "Advance search query by criteria", description = "Send a request via this API to get user list by pageNo, pageSize and sort by multiple column")
    @GetMapping("/advance-search-with-criteria")
    public ResponseData<?> advanceSearchWithCriteria(@RequestParam(defaultValue = "0", required = false) int pageNo,
                                                     @RequestParam(defaultValue = "20", required = false) int pageSize,
                                                     @RequestParam(required = false) String sortBy,
                                                     @RequestParam(defaultValue = "") String... search) {
        log.info("Request advance search query by criteria");
        return new ResponseData<>(HttpStatus.OK.value(), "users", userService.advanceSearchWithCriteria(pageNo, pageSize, sortBy, search));
}
