package com.pet.module.pet.service;

import com.pet.module.pet.dto.PetDTO;
import com.pet.module.pet.vo.PetVO;

import java.util.List;

public interface PetService {

    List<PetVO> getUserPets(Long userId);

    PetVO getPetById(Long userId, Long petId);

    PetVO createPet(Long userId, PetDTO dto);

    PetVO updatePet(Long userId, Long petId, PetDTO dto);

    void deletePet(Long userId, Long petId);

    /** 查询宠物名称（不存在返回 null，不抛异常） */
    String getNameById(Long petId);
}
