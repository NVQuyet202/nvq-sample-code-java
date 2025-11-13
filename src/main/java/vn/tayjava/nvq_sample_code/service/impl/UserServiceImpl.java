package vn.tayjava.nvq_sample_code.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.tayjava.nvq_sample_code.dto.request.AddressDTO;
import vn.tayjava.nvq_sample_code.dto.request.UserRequestDTO;
import vn.tayjava.nvq_sample_code.dto.response.PageResponse;
import vn.tayjava.nvq_sample_code.dto.response.UserDetailResponse;
import vn.tayjava.nvq_sample_code.exception.ResourceNotFoundException;
import vn.tayjava.nvq_sample_code.model.Address;
import vn.tayjava.nvq_sample_code.model.User;
import vn.tayjava.nvq_sample_code.repository.UserRepository;
import vn.tayjava.nvq_sample_code.service.UserService;
import vn.tayjava.nvq_sample_code.util.UserStatus;
import vn.tayjava.nvq_sample_code.util.UserType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Service
@Slf4j
@RequiredArgsConstructor //Dùng khởi tạo bean
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public long saveUser(UserRequestDTO requestDTO) {
        User user = User.builder()
                .firstName(requestDTO.getFirstName())
                .lastName(requestDTO.getLastName())
                .dateOfBirth(requestDTO.getDateOfBirth())
                .gender(requestDTO.getGender())
                .phone(requestDTO.getPhone())
                .email(requestDTO.getEmail())
                .username(requestDTO.getUsername())
                .password(requestDTO.getPassword())
                .status(requestDTO.getStatus())
                .type(UserType.valueOf(requestDTO.getType().toUpperCase()))
                .addresses(convertToAddress(requestDTO.getAddresses()))
                .build();
        userRepository.save(user);

        log.info("User has save!");
        return user.getId();
    }

    @Override
    public void updateUser(long userId, UserRequestDTO request) {
        User user  = getUserById(userId);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setGender(request.getGender());
        user.setPhone(request.getPhone());
        if(!request.getEmail().equals(user.getEmail())) {
            user.setUsername(request.getUsername());
        }
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setStatus(request.getStatus());
        user.setType(UserType.valueOf(request.getType().toUpperCase()));
        user.setAddresses(convertToAddress(request.getAddresses()));
        userRepository.save(user);

        log.info("User updated successfully"); // log được trên hệ thống khác vs system.out.printl chỉ chạy trên PC
    }

    @Override
    public void changeStatus(long userId, UserStatus status) {
        User user = getUserById(userId);
        user.setStatus(status);
        userRepository.save(user);
        log.info("status changed");
    }

    @Override
    public void deleteUser(long userId) {
        userRepository.deleteById(userId);
        log.info("User deleted, userId={}",userId);
    }

    @Override
    public UserDetailResponse getUser(long userId) {
        User user = getUserById(userId);
        return UserDetailResponse.builder()
                .firstName(user.getFirstName())
                .email(user.getEmail())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .build();
    }

    @Override
    public PageResponse getAllUserWithSortBy(int pageNo, int pageSize, String sortBy) {
        if (pageNo > 0) {
            pageNo = pageNo -1;
        }

        List<Sort.Order> sorts = new ArrayList<>();

        //Neu co gia tri
        if(StringUtils.hasLength(sortBy)) {
            //firstName:asc|desc
            Pattern pattern = Pattern.compile("(\\w+?)(:)(.*)");
            Matcher matcher = pattern.matcher(sortBy);
            if(matcher.find()) {
                if(matcher.group(3).equalsIgnoreCase("asc")) {
                    sorts.add(new Sort.Order(Sort.Direction.ASC,matcher.group(1)));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, matcher.group(1)));
                }
            }

        }

        Pageable pageable = PageRequest.of(pageNo,pageSize, Sort.by(sorts));
        Page<User> users = userRepository.findAll(pageable);
        List<UserDetailResponse> responnse = users.stream().map(user -> UserDetailResponse
                .builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build()).toList();

        return PageResponse.builder()
                .items(responnse)
                .pageNo(Math.max(1, pageNo))
                .pageSize(pageSize)
                .totalPage(users.getTotalPages())
                .build();

    }

    @Override
    public PageResponse<?> advanceSearchWithCriteria(int pageNo, int pageSize, String sortBy, String... search) {
        return null;
    }

    private Set<Address> convertToAddress(Set<AddressDTO> addresses) {
        Set<Address> result = new HashSet<>();
        addresses.forEach(a ->
                result.add(Address.builder()
                                .apartmentNumber(a.getApartmentNumber())
                                .floor(a.getFloor())
                                .building(a.getBuilding())
                                .streetNumber(a.getStreetNumber())
                                .city(a.getCity())
                                .country(a.getCountry())
                                .addressType(a.getAddressType())
                                .build())
        );

        return result;
    }

    private User getUserById(long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
