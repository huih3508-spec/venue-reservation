package com.example.venue.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.venue.common.Result;
import com.example.venue.dto.SessionFormDTO;
import com.example.venue.dto.VenueFormDTO;
import com.example.venue.entity.Session;
import com.example.venue.entity.Venue;
import com.example.venue.service.AdminService;
import com.example.venue.vo.StatsVO;
import com.example.venue.vo.UserVO;
import com.example.venue.vo.VerifyRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端", description = "场馆 / 场次维护、今日看板、核销记录（商家或管理员）")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Operation(summary = "我名下可管理的场馆（管理员返回全部，供下拉框用）")
    @GetMapping("/venues/mine")
    public Result<List<Venue>> myVenues() {
        return Result.success(adminService.listMyVenues());
    }

    @Operation(summary = "新增 / 修改场馆（id 为空=新增）")
    @PostMapping("/venue")
    public Result<Long> saveVenue(@Valid @RequestBody VenueFormDTO dto) {
        return Result.success(adminService.saveVenue(dto));
    }

    @Operation(summary = "删除场馆（场馆下还有场次时拒绝）")
    @DeleteMapping("/venue/{id}")
    public Result<String> deleteVenue(@PathVariable Long id) {
        adminService.deleteVenue(id);
        return Result.success("已删除");
    }

    @Operation(summary = "新增 / 修改场次（id 为空=新增；总配额不能小于已预约数）")
    @PostMapping("/session")
    public Result<Long> saveSession(@Valid @RequestBody SessionFormDTO dto) {
        return Result.success(adminService.saveSession(dto));
    }

    @Operation(summary = "删除场次（已有有效预约时拒绝，建议改为停售 status=0）")
    @DeleteMapping("/session/{id}")
    public Result<String> deleteSession(@PathVariable Long id) {
        adminService.deleteSession(id);
        return Result.success("已删除");
    }

    @Operation(summary = "今日看板：预约 / 核销 / 超时 / 取消 / 核销率 / 热门场馆")
    @GetMapping("/stats/today")
    public Result<StatsVO> todayStats() {
        return Result.success(adminService.todayStats());
    }

    @Operation(summary = "核销记录分页（商家不传 venueId 时自动限定在自己名下场馆）")
    @GetMapping("/verify/page")
    public Result<Page<VerifyRecordVO>> verifyPage(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long venueId) {
        return Result.success(adminService.pageVerifyRecords(page, size, venueId));
    }

    @Operation(summary = "某场馆全部场次（含已停售，管理端用）")
    @GetMapping("/sessions")
    public Result<List<Session>> sessions(@RequestParam Long venueId) {
        return Result.success(adminService.listSessions(venueId));
    }

    @Operation(summary = "商家/管理员账号列表（管理员指派场馆归属用）")
    @GetMapping("/users/merchants")
    public Result<List<UserVO>> merchants() {
        return Result.success(adminService.listMerchants());
    }
}