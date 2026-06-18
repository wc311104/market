package com.example.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mall.dto.AddressDTO;
import com.example.mall.entity.UserAddress;
import com.example.mall.vo.AddressVO;

import java.util.List;

public interface AddressService extends IService<UserAddress> {

    List<AddressVO> getAddressList();

    AddressVO getAddressDetail(Long id);

    void addAddress(AddressDTO addressDTO);

    void updateAddress(AddressDTO addressDTO);

    void deleteAddress(Long id);

    void setDefaultAddress(Long id);
}
