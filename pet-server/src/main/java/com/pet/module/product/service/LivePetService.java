package com.pet.module.product.service;

import com.pet.common.vo.PageVO;
import com.pet.module.product.dto.LivePetDTO;
import com.pet.module.product.vo.LivePetVO;

public interface LivePetService {

    PageVO<LivePetVO> getPage(int page, int size, String name, Long storeId, String species);

    LivePetVO getDetail(Long id);

    void create(LivePetDTO dto);

    void update(Long id, LivePetDTO dto);

    void delete(Long id);

    void shelve(Long id, int status);
}
