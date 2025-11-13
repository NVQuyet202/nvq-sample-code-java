package vn.tayjava.nvq_sample_code.service;

import vn.tayjava.nvq_sample_code.dto.request.UserRequestDTO;
import vn.tayjava.nvq_sample_code.dto.response.PageResponse;
import vn.tayjava.nvq_sample_code.dto.response.UserDetailResponse;
import vn.tayjava.nvq_sample_code.util.UserStatus;

import java.util.List;

public interface UserService {

    long saveUser(UserRequestDTO requestDTO);

    void updateUser(long userId, UserRequestDTO request);

    void changeStatus(long userId, UserStatus status);

    void deleteUser(long userId);

    UserDetailResponse getUser(long userId);

    PageResponse<?> getAllUserWithSortBy(int pageNo, int pageSize, String sortBy);

    PageResponse<?> advanceSearchWithCriteria(int pageNo, int pageSize, String sortBy, String... search);


}
