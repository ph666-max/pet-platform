package com.pet.module.review.service;

import com.pet.module.review.dto.ReviewSubmitDTO;
import com.pet.module.review.vo.ReviewVO;

import java.util.List;

public interface ReviewService {

    ReviewVO submit(Long userId, ReviewSubmitDTO dto);

    ReviewVO getById(Long reviewId);

    List<ReviewVO> getByProductId(Long productId);
}
