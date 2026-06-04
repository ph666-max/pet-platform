package com.pet.module.dashboard.service;

import com.pet.module.dashboard.dto.ReportQueryDTO;
import com.pet.module.dashboard.vo.ReportRowVO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

public interface ReportService {

    List<ReportRowVO> exportOrders(ReportQueryDTO dto);

    List<ReportRowVO> exportRevenue(ReportQueryDTO dto);

    List<ReportRowVO> exportBookings(ReportQueryDTO dto);

    List<ReportRowVO> exportEmployeePerformance(ReportQueryDTO dto);

    void writeExcel(String fileName, List<ReportRowVO> data, HttpServletResponse response) throws IOException;
}
