package com.pet.module.marketing.service;

import com.pet.module.marketing.dto.CouponCreateDTO;
import com.pet.module.marketing.vo.CouponVO;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    /** 领取优惠券 */
    void claim(Long userId, Long couponId);

    /** 可用优惠券列表 */
    List<CouponVO> getAvailable(Long userId, BigDecimal orderAmount);

    /** 我的优惠券 */
    List<CouponVO> getMine(Long userId, Integer status);

    /** 校验用券并计算优惠金额 */
    BigDecimal validate(Long userId, Long userCouponId, BigDecimal orderAmount);

    /** 标记优惠券已使用 */
    void markUsed(Long userCouponId, Long orderId);

    /** 获取用户券关联的券模板ID（用于订单关联） */
    Long getCouponIdByUserCouponId(Long userCouponId);

    /** 取消订单时回滚优惠券状态（按订单ID查找已使用的券并恢复为未使用） */
    void rollbackUsed(Long orderId);

    /** 管理后台创建优惠券 */
    CouponVO create(CouponCreateDTO dto);

    /** 管理后台优惠券列表 */
    List<CouponVO> adminList();
}
