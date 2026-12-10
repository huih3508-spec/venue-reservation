package com.example.venue.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.venue.dto.SessionFormDTO;
import com.example.venue.dto.VenueFormDTO;
import com.example.venue.entity.Venue;
import com.example.venue.vo.StatsVO;
import com.example.venue.vo.VerifyRecordVO;

import java.util.List;

public interface AdminService {
    List<Venue> listMyVenues();

    Long saveVenue(VenueFormDTO dto);

    void deleteVenue(Long venueId);

    Long saveSession(SessionFormDTO dto);

    void deleteSession(Long sessionId);

    StatsVO todayStats();

    Page<VerifyRecordVO> pageVerifyRecords(long page, long size, Long venueId);
}