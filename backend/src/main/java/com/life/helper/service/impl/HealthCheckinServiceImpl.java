package com.life.helper.service.impl;

import com.life.helper.dto.HealthCheckinDTO;
import com.life.helper.entity.HealthCheckinItem;
import com.life.helper.entity.HealthCheckinRecord;
import com.life.helper.mapper.HealthCheckinItemMapper;
import com.life.helper.mapper.HealthCheckinRecordMapper;
import com.life.helper.service.HealthCheckinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HealthCheckinServiceImpl implements HealthCheckinService {

    @Autowired
    private HealthCheckinRecordMapper healthCheckinRecordMapper;

    @Autowired
    private HealthCheckinItemMapper healthCheckinItemMapper;

    @Override
    @Transactional
    public void saveOrUpdateRecords(Integer userId, LocalDate checkinDate, List<HealthCheckinRecord> records) {
        List<HealthCheckinItem> items = healthCheckinItemMapper.selectActiveByUserId(userId);
        Map<Long, HealthCheckinItem> itemMap = items.stream()
                .collect(Collectors.toMap(HealthCheckinItem::getId, item -> item));

        for (HealthCheckinRecord record : records) {
            if (!itemMap.containsKey(record.getItemId())) {
                continue;
            }
            HealthCheckinItem item = itemMap.get(record.getItemId());
            record.setUserId(userId);
            record.setCheckinDate(checkinDate);
            record.setItemName(item.getName());

            HealthCheckinRecord existing = healthCheckinRecordMapper.selectByItemAndDate(
                    userId, record.getItemId(), checkinDate);

            if (existing != null) {
                record.setId(existing.getId());
                healthCheckinRecordMapper.update(record);
            } else {
                healthCheckinRecordMapper.insert(record);
            }
        }
    }

    @Override
    public HealthCheckinDTO getByDate(Integer userId, LocalDate date) {
        List<HealthCheckinItem> items = healthCheckinItemMapper.selectActiveByUserId(userId);
        List<HealthCheckinRecord> records = healthCheckinRecordMapper.selectByDate(userId, date);
        Map<Long, HealthCheckinRecord> recordMap = records.stream()
                .collect(Collectors.toMap(HealthCheckinRecord::getItemId, r -> r));

        HealthCheckinDTO dto = new HealthCheckinDTO();
        dto.setUserId(userId);
        dto.setCheckinDate(date);
        dto.setTotalCount(items.size());

        List<HealthCheckinRecord> resultRecords = new ArrayList<>();
        int checkedCount = 0;
        for (HealthCheckinItem item : items) {
            HealthCheckinRecord record = recordMap.get(item.getId());
            if (record == null) {
                record = new HealthCheckinRecord();
                record.setUserId(userId);
                record.setCheckinDate(date);
                record.setItemId(item.getId());
                record.setItemName(item.getName());
                record.setChecked(0);
            } else {
                record.setItemName(item.getName());
            }
            if (record.getChecked() != null && record.getChecked() == 1) {
                checkedCount++;
            }
            resultRecords.add(record);
        }
        dto.setRecords(resultRecords);
        dto.setCheckedCount(checkedCount);

        return dto;
    }

    @Override
    public List<HealthCheckinDTO> getByMonth(Integer userId, Integer year, Integer month) {
        List<HealthCheckinItem> items = healthCheckinItemMapper.selectActiveByUserId(userId);
        List<HealthCheckinRecord> records = healthCheckinRecordMapper.selectByMonth(userId, year, month);

        Map<LocalDate, Map<Long, HealthCheckinRecord>> dateMap = new HashMap<>();
        for (HealthCheckinRecord record : records) {
            LocalDate date = record.getCheckinDate();
            dateMap.computeIfAbsent(date, k -> new HashMap<>())
                   .put(record.getItemId(), record);
        }

        List<HealthCheckinDTO> result = new ArrayList<>();
        for (Map.Entry<LocalDate, Map<Long, HealthCheckinRecord>> entry : dateMap.entrySet()) {
            LocalDate date = entry.getKey();
            Map<Long, HealthCheckinRecord> recordMap = entry.getValue();

            HealthCheckinDTO dto = new HealthCheckinDTO();
            dto.setUserId(userId);
            dto.setCheckinDate(date);
            dto.setTotalCount(items.size());

            List<HealthCheckinRecord> dayRecords = new ArrayList<>();
            int checkedCount = 0;
            for (HealthCheckinItem item : items) {
                HealthCheckinRecord record = recordMap.get(item.getId());
                if (record == null) {
                    record = new HealthCheckinRecord();
                    record.setUserId(userId);
                    record.setCheckinDate(date);
                    record.setItemId(item.getId());
                    record.setItemName(item.getName());
                    record.setChecked(0);
                } else {
                    record.setItemName(item.getName());
                }
                if (record.getChecked() != null && record.getChecked() == 1) {
                    checkedCount++;
                }
                dayRecords.add(record);
            }
            dto.setRecords(dayRecords);
            dto.setCheckedCount(checkedCount);
            result.add(dto);
        }

        result.sort(Comparator.comparing(HealthCheckinDTO::getCheckinDate));
        return result;
    }

    @Override
    public List<HealthCheckinDTO> getRecentDays(Integer userId, Integer days) {
        List<HealthCheckinItem> items = healthCheckinItemMapper.selectActiveByUserId(userId);
        List<HealthCheckinRecord> records = healthCheckinRecordMapper.selectRecentDays(userId, days);

        Map<LocalDate, Map<Long, HealthCheckinRecord>> dateMap = new HashMap<>();
        for (HealthCheckinRecord record : records) {
            LocalDate date = record.getCheckinDate();
            dateMap.computeIfAbsent(date, k -> new HashMap<>())
                   .put(record.getItemId(), record);
        }

        List<HealthCheckinDTO> result = new ArrayList<>();
        for (Map.Entry<LocalDate, Map<Long, HealthCheckinRecord>> entry : dateMap.entrySet()) {
            LocalDate date = entry.getKey();
            Map<Long, HealthCheckinRecord> recordMap = entry.getValue();

            HealthCheckinDTO dto = new HealthCheckinDTO();
            dto.setUserId(userId);
            dto.setCheckinDate(date);
            dto.setTotalCount(items.size());

            List<HealthCheckinRecord> dayRecords = new ArrayList<>();
            int checkedCount = 0;
            for (HealthCheckinItem item : items) {
                HealthCheckinRecord record = recordMap.get(item.getId());
                if (record == null) {
                    record = new HealthCheckinRecord();
                    record.setUserId(userId);
                    record.setCheckinDate(date);
                    record.setItemId(item.getId());
                    record.setItemName(item.getName());
                    record.setChecked(0);
                } else {
                    record.setItemName(item.getName());
                }
                if (record.getChecked() != null && record.getChecked() == 1) {
                    checkedCount++;
                }
                dayRecords.add(record);
            }
            dto.setRecords(dayRecords);
            dto.setCheckedCount(checkedCount);
            result.add(dto);
        }

        result.sort(Comparator.comparing(HealthCheckinDTO::getCheckinDate).reversed());
        return result;
    }

    @Override
    public Map<String, Object> getStats(Integer userId) {
        Map<String, Object> stats = new HashMap<>();
        List<HealthCheckinDTO> recentDays = getRecentDays(userId, 7);

        int totalCheckins = 0;
        int completedDays = 0;

        for (HealthCheckinDTO dto : recentDays) {
            totalCheckins += dto.getCheckedCount();
            if (dto.getCheckedCount() > 0) {
                completedDays++;
            }
        }

        stats.put("totalCheckins", totalCheckins);
        stats.put("completedDays", completedDays);
        stats.put("weeklyAverage", completedDays > 0 ? Math.round((double) totalCheckins / (completedDays * 7.0) * 100) : 0);
        stats.put("streakDays", calculateStreakDays(userId));

        return stats;
    }

    private int calculateStreakDays(Integer userId) {
        List<HealthCheckinDTO> recentDays = getRecentDays(userId, 30);
        if (recentDays.isEmpty()) {
            return 0;
        }

        Map<LocalDate, HealthCheckinDTO> dateMap = recentDays.stream()
                .collect(Collectors.toMap(HealthCheckinDTO::getCheckinDate, d -> d));

        int streak = 0;
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 30; i++) {
            LocalDate date = today.minusDays(i);
            HealthCheckinDTO dto = dateMap.get(date);
            if (dto != null && dto.getCheckedCount() > 0) {
                streak++;
            } else if (i > 0) {
                break;
            }
        }

        return streak;
    }

    @Override
    public void deleteByItemId(Long itemId) {
        healthCheckinRecordMapper.deleteByItemId(itemId);
    }
}
