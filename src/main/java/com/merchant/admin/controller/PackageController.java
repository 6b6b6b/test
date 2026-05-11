package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.dto.PackageSaveDTO;
import com.merchant.admin.entity.Package;
import com.merchant.admin.service.PackageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    @GetMapping
    public Result<PageResult<Package>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(packageService.page(page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Package> detail(@PathVariable Long id) {
        return Result.success(packageService.detail(id));
    }

    @PostMapping
    public Result<Package> create(@Valid @RequestBody PackageSaveDTO dto) {
        return Result.success(packageService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Package> update(@PathVariable Long id, @Valid @RequestBody PackageSaveDTO dto) {
        dto.setId(id);
        return Result.success(packageService.update(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        packageService.delete(id);
        return Result.success();
    }
}
