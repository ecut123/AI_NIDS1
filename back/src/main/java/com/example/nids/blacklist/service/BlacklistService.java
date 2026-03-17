package com.example.nids.blacklist.service;

import com.example.nids.blacklist.entity.BlacklistIp;
import com.example.nids.blacklist.repository.BlacklistIpRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class BlacklistService {
    private final BlacklistIpRepository blacklistIpRepository;

    public BlacklistService(BlacklistIpRepository blacklistIpRepository) {
        this.blacklistIpRepository = blacklistIpRepository;
    }

    public List<BlacklistIp> list() {
        return blacklistIpRepository.findAll();
    }

    public void add(Map<String, String> body) {
        String ip = body.get("ip");
        String remark = body.getOrDefault("remark", "Manually added");
        if (blacklistIpRepository.findByIp(ip).isPresent()) {
            return;
        }
        BlacklistIp item = new BlacklistIp();
        item.setIp(ip);
        item.setRemark(remark);
        item.setCreateTime(LocalDateTime.now());
        blacklistIpRepository.save(item);
    }

    public void delete(Long id) {
        blacklistIpRepository.deleteById(id);
    }

    public boolean isBlacklisted(String ip) {
        return blacklistIpRepository.findByIp(ip).isPresent();
    }

    public long count() {
        return blacklistIpRepository.countByIpIsNotNull();
    }
}
