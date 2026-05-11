package com.merchant.admin.service;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PackageSaveDTO;
import com.merchant.admin.entity.Package;

public interface PackageService {
    PageResult<Package> page(Integer page, Integer pageSize);
    Package detail(Long id);
    Package create(PackageSaveDTO dto);
    Package update(PackageSaveDTO dto);
    void delete(Long id);
}
