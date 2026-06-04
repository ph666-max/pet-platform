package com.pet.module.review.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.service.OrderService;
import com.pet.module.order.vo.OrderVO;
import com.pet.module.review.dto.ReviewSubmitDTO;
import com.pet.module.review.entity.Review;
import com.pet.module.review.mapper.ReviewMapper;
import com.pet.module.review.service.ReviewService;
import com.pet.module.review.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewMapper reviewMapper;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ReviewVO submit(Long userId, ReviewSubmitDTO dto) {
        // 校验订单存在且属于当前用户 [SEC-001]
        OrderVO order = orderService.getById(userId, dto.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        // FIXED by Claude: 使用 OrderStatusEnum 替代硬编码
        if (order.getStatus() != OrderStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException("当前订单状态不允许评价");
        }
        // 校验同一订单只能评价一次
        Long existCount = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>().eq(Review::getOrderId, dto.getOrderId()));
        if (existCount > 0) {
            throw new BizException("该订单已评价，不可重复评价");
        }

        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setUserId(userId);
        // 从订单明细获取商品ID（取第一个商品）
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            review.setProductId(order.getItems().get(0).getProductId());
        }
        review.setRating(dto.getStar());
        review.setContent(dto.getContent());
        review.setStatus(1);
        if (dto.getPhotoUrls() != null && !dto.getPhotoUrls().isEmpty()) {
            try {
                review.setImages(objectMapper.writeValueAsString(dto.getPhotoUrls()));
            } catch (JsonProcessingException e) {
                throw new BizException("照片数据格式错误");
            }
        }

        reviewMapper.insert(review);
        return convertToVO(review);
    }

    @Override
    public ReviewVO getById(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException("评价不存在");
        }
        return convertToVO(review);
    }

    @Override
    public List<ReviewVO> getByProductId(Long productId) {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getProductId, productId)
                        .eq(Review::getStatus, 2) // 只显示已通过
                        .orderByDesc(Review::getCreateTime));
        return reviews.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private ReviewVO convertToVO(Review review) {
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setOrderId(review.getOrderId());
        vo.setUserId(review.getUserId());
        vo.setProductId(review.getProductId());
        vo.setStar(review.getRating());
        vo.setContent(review.getContent());
        vo.setStatus(review.getStatus());
        vo.setCreateTime(review.getCreateTime());
        if (review.getImages() != null) {
            try {
                vo.setPhotoUrls(objectMapper.readValue(review.getImages(), new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException e) {
                vo.setPhotoUrls(Collections.emptyList());
            }
        }
        return vo;
    }
}
