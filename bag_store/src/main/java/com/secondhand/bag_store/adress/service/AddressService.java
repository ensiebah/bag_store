package com.secondhand.bag_store.adress.service;

import com.secondhand.bag_store.adress.dto.AddressRequest;
import com.secondhand.bag_store.adress.dto.AddressResponse;
import com.secondhand.bag_store.adress.entity.Address;
import com.secondhand.bag_store.adress.repository.AddressRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository
    ) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(
            Long userId
    ) {

        return addressRepository
                .findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(
            Long userId,
            Long addressId
    ) {

        Address address =
                addressRepository
                        .findByIdAndUserId(
                                addressId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "آدرس پیدا نشد"
                                )
                        );

        return mapToResponse(address);
    }

    public AddressResponse create(
            Long userId,
            AddressRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "کاربر پیدا نشد"
                                )
                        );

        if (request.isDefaultAddress()) {
            clearDefaultAddress(userId);
        }

        Address address =
                new Address();

        address.setTitle(
                request.getTitle().trim()
        );

        address.setProvince(
                request.getProvince().trim()
        );

        address.setCity(
                request.getCity().trim()
        );

        address.setAddress(
                request.getAddress().trim()
        );

        address.setPostalCode(
                request.getPostalCode().trim()
        );

        address.setBuildingNumber(
                cleanNullable(
                        request.getBuildingNumber()
                )
        );

        address.setUnit(
                cleanNullable(
                        request.getUnit()
                )
        );

        address.setDefaultAddress(
                request.isDefaultAddress()
        );

        address.setUser(user);

        Address saved =
                addressRepository.save(address);

        return mapToResponse(saved);
    }

    public AddressResponse update(
            Long userId,
            Long addressId,
            AddressRequest request
    ) {

        Address address =
                addressRepository
                        .findByIdAndUserId(
                                addressId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "آدرس پیدا نشد"
                                )
                        );

        if (request.isDefaultAddress()) {
            clearDefaultAddress(userId);
        }

        address.setTitle(
                request.getTitle().trim()
        );

        address.setProvince(
                request.getProvince().trim()
        );

        address.setCity(
                request.getCity().trim()
        );

        address.setAddress(
                request.getAddress().trim()
        );

        address.setPostalCode(
                request.getPostalCode().trim()
        );

        address.setBuildingNumber(
                cleanNullable(
                        request.getBuildingNumber()
                )
        );

        address.setUnit(
                cleanNullable(
                        request.getUnit()
                )
        );

        address.setDefaultAddress(
                request.isDefaultAddress()
        );

        Address updated =
                addressRepository.save(address);

        return mapToResponse(updated);
    }

    public void delete(
            Long userId,
            Long addressId
    ) {

        Address address =
                addressRepository
                        .findByIdAndUserId(
                                addressId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "آدرس پیدا نشد"
                                )
                        );

        addressRepository.delete(address);
    }

    private void clearDefaultAddress(
            Long userId
    ) {

        List<Address> addresses =
                addressRepository
                        .findByUserId(userId);

        addresses.forEach(
                address ->
                        address.setDefaultAddress(false)
        );
    }

    private String cleanNullable(
            String value
    ) {

        if (value == null) {
            return null;
        }

        String trimmed =
                value.trim();

        return trimmed.isBlank()
                ? null
                : trimmed;
    }

    private AddressResponse mapToResponse(
            Address address
    ) {

        return new AddressResponse(
                address.getId(),
                address.getTitle(),
                address.getProvince(),
                address.getCity(),
                address.getAddress(),
                address.getPostalCode(),
                address.getBuildingNumber(),
                address.getUnit(),
                address.isDefaultAddress(),
                address.getCreatedAt()
        );
    }
}