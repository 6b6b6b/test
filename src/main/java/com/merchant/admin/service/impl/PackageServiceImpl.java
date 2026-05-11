package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PackageSaveDTO;
import com.merchant.admin.entity.Package;
import com.merchant.admin.mapper.PackageMapper;
import com.merchant.admin.security.JwtFilter;
import com.merchant.admin.service.PackageService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class PackageServiceImpl implements PackageService {

    private final PackageMapper packageMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PackageServiceImpl(PackageMapper packageMapper) {
        this.packageMapper = packageMapper;
    }

    @Override
    public PageResult<Package> page(Integer pageNum, Integer pageSize) {
        Page<Package> page = packageMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Package>().orderByDesc(Package::getCreatedAt));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Package detail(Long id) {
        Package p = packageMapper.selectById(id);
        if (p == null) throw new BizException(404, "套餐不存在");
        return p;
    }

    @Override
    public Package create(PackageSaveDTO dto) {
        Package p = new Package();
        BeanUtils.copyProperties(dto, p);
        p.setMerchantId(JwtFilter.getMerchantId());
        p.setStatus(1);
        try {
            if (dto.getComboItems() != null) {
                p.setComboConfig(objectMapper.writeValueAsString(dto.getComboItems()));
            }
            if (dto.getTierRules() != null) {
                p.setTierConfig(objectMapper.writeValueAsString(dto.getTierRules()));
            }
        } catch (Exception e) {
            throw new BizException("配置序列化失败");
        }
        packageMapper.insert(p);
        return p;
    }

    @Override
    public Package update(PackageSaveDTO dto) {
        Package p = packageMapper.selectById(dto.getId());
        if (p == null) throw new BizException(404, "套餐不存在");
        BeanUtils.copyProperties(dto, p, "merchantId", "createdAt");
        try {
            if (dto.getComboItems() != null) {
                p.setComboConfig(objectMapper.writeValueAsString(dto.getComboItems()));
            }
            if (dto.getTierRules() != null) {
                p.setTierConfig(objectMapper.writeValueAsString(dto.getTierRules()));
            }
        } catch (Exception e) {
            throw new BizException("配置序列化失败");
        }
        packageMapper.updateById(p);
        return p;
    }

    @Override
    public void delete(Long id) {
        packageMapper.deleteById(id);
    }
}
