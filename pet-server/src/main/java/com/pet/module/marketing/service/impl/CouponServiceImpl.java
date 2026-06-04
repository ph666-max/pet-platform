package com.pet.module.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.marketing.dto.CouponCreateDTO;
import com.pet.module.marketing.entity.Coupon;
import com.pet.module.marketing.entity.UserCoupon;
import com.pet.module.marketing.mapper.CouponMapper;
import com.pet.module.marketing.mapper.UserCouponMapper;
import com.pet.module.marketing.service.CouponService;
import com.pet.module.marketing.vo.CouponVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    @Transactional
    public void claim(Long userId, Long couponId) {
        // 乐观锁扣减库存：UPDATE SET claimed = claimed + 1 WHERE id=? AND claimed < total
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        if (coupon.getClaimed() >= coupon.getTotal()) {
            throw new BizException("优惠券已领完");
        }
        if (LocalDateTime.now().isAfter(coupon.getEndTime())) {
            throw new BizException("优惠券已过期");
        }

        UpdateWrapper<Coupon> wrapper = new UpdateWrapper<Coupon>()
                .eq("id", couponId)
                .apply("used_count < total_count")
                .setSql("used_count = used_count + 1");
        int rows = couponMapper.update(null, wrapper);
        if (rows == 0) {
            throw new BizException("优惠券已领完");
        }

        // 幂等：同一用户同一券只能领1次（依赖 uk_coupon_user 唯一约束）
        UserCoupon uc = new UserCoupon();
        uc.setId(SnowflakeIdUtil.nextId());
        uc.setCouponId(couponId);
        uc.setUserId(userId);
        uc.setStatus(1); // 未使用
        uc.setClaimedTime(LocalDateTime.now());
        userCouponMapper.insert(uc);
    }

    @Override
    public List<CouponVO> getAvailable(Long userId, BigDecimal orderAmount) {
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getStatus, 1));

        if (userCoupons.isEmpty()) return List.of();

        List<Long> couponIds = userCoupons.stream().map(UserCoupon::getCouponId).distinct().collect(Collectors.toList());
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds).stream()
                .collect(Collectors.toMap(Coupon::getId, Function.identity()));

        return userCoupons.stream()
                .map(uc -> {
                    Coupon coupon = couponMap.get(uc.getCouponId());
                    if (coupon == null) return null;
                    if (LocalDateTime.now().isAfter(coupon.getEndTime())) return null;
                    if (orderAmount != null && orderAmount.compareTo(coupon.getThreshold()) < 0) return null;
                    return toVO(coupon, uc);
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<CouponVO> getMine(Long userId, Integer status) {
        List<UserCoupon> userCoupons;
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        userCoupons = userCouponMapper.selectList(wrapper.orderByDesc(UserCoupon::getCreateTime));

        if (userCoupons.isEmpty()) return List.of();

        List<Long> couponIds = userCoupons.stream().map(UserCoupon::getCouponId).distinct().collect(Collectors.toList());
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds).stream()
                .collect(Collectors.toMap(Coupon::getId, Function.identity()));

        return userCoupons.stream()
                .map(uc -> {
                    Coupon coupon = couponMap.get(uc.getCouponId());
                    if (coupon == null) return null;
                    CouponVO vo = toVO(coupon, uc);
                    vo.setStatus(uc.getStatus());
                    vo.setUserCouponId(uc.getId());
                    return vo;
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal validate(Long userId, Long userCouponId, BigDecimal orderAmount) {
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null || !uc.getUserId().equals(userId)) {
            throw new BizException("优惠券不存在");
        }
        if (uc.getStatus() != 1) {
            throw new BizException("优惠券状态不可用");
        }

        Coupon coupon = couponMapper.selectById(uc.getCouponId());
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        if (LocalDateTime.now().isAfter(coupon.getEndTime())) {
            throw new BizException("优惠券已过期");
        }
        if (orderAmount.compareTo(coupon.getThreshold()) < 0) {
            throw new BizException("未满足使用门槛");
        }

        if (coupon.getType() == 1) {
            // 满减券
            return coupon.getAmount();
        } else if (coupon.getType() == 2) {
            // 折扣券：amount存折扣率(如85代表8.5折)
            BigDecimal rate = coupon.getAmount().divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
            BigDecimal discount = orderAmount.multiply(BigDecimal.ONE.subtract(rate));
            return discount.setScale(2, java.math.RoundingMode.HALF_UP);
        } else if (coupon.getType() == 3) {
            // 新人券（满减形式）
            return coupon.getAmount();
        }
        return BigDecimal.ZERO;
    }

    @Override
    @Transactional
    public void markUsed(Long userCouponId, Long orderId) {
        UserCoupon uc = new UserCoupon();
        uc.setId(userCouponId);
        uc.setStatus(2); // 已使用
        uc.setOrderId(orderId);
        uc.setUsedTime(LocalDateTime.now());
        userCouponMapper.updateById(uc);

        // 更新模板已使用数
        UserCoupon exist = userCouponMapper.selectById(userCouponId);
        if (exist != null) {
            couponMapper.update(null, new UpdateWrapper<Coupon>()
                    .eq("id", exist.getCouponId())
                    .setSql("used = used + 1"));
        }
    }

    @Override
    public Long getCouponIdByUserCouponId(Long userCouponId) {
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null) {
            throw new BizException("用户优惠券不存在");
        }
        return uc.getCouponId();
    }

    @Override
    @Transactional
    public void rollbackUsed(Long orderId) {
        UserCoupon uc = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getOrderId, orderId)
                        .eq(UserCoupon::getStatus, 2));
        if (uc == null) return;

        uc.setStatus(1);
        uc.setOrderId(null);
        uc.setUsedTime(null);
        userCouponMapper.updateById(uc);

        // 回退模板已使用数
        couponMapper.update(null, new UpdateWrapper<Coupon>()
                .eq("id", uc.getCouponId())
                .setSql("used = GREATEST(used - 1, 0)"));
    }

    @Override
    @Transactional
    public CouponVO create(CouponCreateDTO dto) {
        if (dto.getEndTime().isBefore(dto.getStartTime()) || dto.getEndTime().equals(dto.getStartTime())) {
            throw new BizException("结束时间必须大于开始时间");
        }
        if (dto.getTotal() <= 0) {
            throw new BizException("发放总量必须大于0");
        }

        Coupon coupon = new Coupon();
        coupon.setId(SnowflakeIdUtil.nextId());
        coupon.setName(dto.getName());
        coupon.setType(dto.getType());
        coupon.setThreshold(dto.getThreshold());
        coupon.setAmount(dto.getAmount());
        coupon.setStartTime(dto.getStartTime());
        coupon.setEndTime(dto.getEndTime());
        coupon.setTotal(dto.getTotal());
        coupon.setClaimed(0);
        coupon.setUsed(0);
        couponMapper.insert(coupon);

        return toVO(coupon, null);
    }

    @Override
    public List<CouponVO> adminList() {
        List<Coupon> coupons = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getCreateTime));
        return coupons.stream().map(c -> toVO(c, null)).collect(Collectors.toList());
    }

    private CouponVO toVO(Coupon coupon, UserCoupon uc) {
        CouponVO vo = new CouponVO();
        vo.setId(coupon.getId());
        vo.setName(coupon.getName());
        vo.setType(coupon.getType());
        vo.setThreshold(coupon.getThreshold());
        vo.setAmount(coupon.getAmount());
        vo.setStartTime(coupon.getStartTime());
        vo.setEndTime(coupon.getEndTime());
        vo.setTotal(coupon.getTotal());
        vo.setClaimed(coupon.getClaimed());
        vo.setUsed(coupon.getUsed());
        vo.setCreateTime(coupon.getCreateTime());
        return vo;
    }
}
