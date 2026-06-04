package com.pet.module.foster.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.module.foster.entity.FosterRecord;
import com.pet.module.foster.vo.FosterReportVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FosterRecordMapper extends BaseMapper<FosterRecord> {

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM foster_records " +
            "WHERE status IN (30, 40) AND is_deleted = 0 AND create_time >= #{monthStart}")
    BigDecimal sumMonthlyRevenue(@Param("monthStart") LocalDate monthStart);

    List<FosterReportVO.StoreReportItem> selectStoreReport(@Param("monthStart") LocalDate monthStart);
}
