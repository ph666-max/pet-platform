package com.pet.module.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.pet.dto.PetDTO;
import com.pet.module.pet.entity.Pet;
import com.pet.module.pet.mapper.PetMapper;
import com.pet.module.pet.service.PetService;
import com.pet.module.pet.vo.PetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetMapper petMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<PetVO> getUserPets(Long userId) {
        List<Pet> pets = petMapper.selectList(
                new LambdaQueryWrapper<Pet>()
                        .eq(Pet::getUserId, userId)
                        .orderByDesc(Pet::getCreateTime)
        );
        return pets.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public PetVO getPetById(Long userId, Long petId) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null || !pet.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(pet);
    }

    @Override
    @Transactional
    public PetVO createPet(Long userId, PetDTO dto) {
        Pet pet = new Pet();
        BeanUtils.copyProperties(dto, pet);
        pet.setUserId(userId);
        if (dto.getVaccineHistory() != null) {
            try {
                pet.setVaccineHistory(objectMapper.writeValueAsString(dto.getVaccineHistory()));
            } catch (JsonProcessingException e) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "疫苗数据格式错误");
            }
        }
        petMapper.insert(pet);
        return toVO(pet);
    }

    @Override
    @Transactional
    public PetVO updatePet(Long userId, Long petId, PetDTO dto) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null || !pet.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, pet, "id", "userId", "createTime");
        if (dto.getVaccineHistory() != null) {
            try {
                pet.setVaccineHistory(objectMapper.writeValueAsString(dto.getVaccineHistory()));
            } catch (JsonProcessingException e) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "疫苗数据格式错误");
            }
        }
        petMapper.updateById(pet);
        return toVO(pet);
    }

    @Override
    @Transactional
    public void deletePet(Long userId, Long petId) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null || !pet.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        petMapper.deleteById(petId);
    }

    private PetVO toVO(Pet pet) {
        PetVO vo = new PetVO();
        BeanUtils.copyProperties(pet, vo);
        return vo;
    }

    @Override
    public String getNameById(Long petId) {
        Pet pet = petMapper.selectById(petId);
        return pet != null ? pet.getName() : null;
    }
}
