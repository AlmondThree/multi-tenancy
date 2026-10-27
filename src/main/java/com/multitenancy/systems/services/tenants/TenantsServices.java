package com.multitenancy.systems.services.tenants;

import com.multitenancy.systems.dto.tenants.TenantResponse;
import com.multitenancy.systems.dto.tenants.TenantRequest;
import com.multitenancy.systems.exceptions.BadRequestException;
import com.multitenancy.systems.exceptions.DataNotFoundException;
import com.multitenancy.systems.model.Tenants;
import com.multitenancy.systems.repository.TenantRepository;
import com.multitenancy.systems.specification.TenantSpecifications;
import com.multitenancy.systems.subservices.tenant.AdminTenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class TenantsServices {

    private final TenantRepository tenantRepository;
    private final AdminTenant adminTenant;

    public TenantsServices(TenantRepository tenantRepository, AdminTenant adminTenant) {
        this.adminTenant = adminTenant;
        this.tenantRepository = tenantRepository;
    }

    public TenantResponse createTenant(TenantRequest request) {
        String paramId = String.format("%s-%d", request.getShortName(), new Random().nextInt(100)) ;

        Tenants tenant = new Tenants(
                paramId,
                request.getName(),
                request.getShortName(),
                request.getAddress(),
                request.getCountry(),
                request.getIndustrySector(),
                request.getEmail(),
                request.getContact(),
                request.getOrganizationLogo(),
                request.getOrganizationWebsite(),
                request.getAdminAccount(),
                request.getTenantType(),
                request.getLdap(),
                request.getIsActive()
        );

        tenant.setCreatedDate(LocalDateTime.now());

        tenantRepository.save(tenant);

        adminTenant.CreateAdminTenant(paramId, request.getAdminAccount(), "Test12341!", request.getEmail());

        return new TenantResponse(true, "OK!", paramId);

    }

    public TenantResponse updateTenant(TenantRequest request) {

        Tenants tenantData = tenantRepository.findById(request.getId())
                .orElseThrow(() -> new BadRequestException(String.format("Data with Id: %s is not found", request.getId())));

        if(request.getName() != null && !request.getName().isBlank()) {tenantData.setName(request.getName());}
        if(request.getShortName() != null && !request.getShortName().isBlank()) {tenantData.setShortName(request.getShortName());}
        if(request.getAddress() != null && !request.getAddress().isBlank()) {tenantData.setAddress(request.getAddress());}
        if(request.getCountry() != null && !request.getCountry().isBlank()) {tenantData.setCountry(request.getCountry());}
        if(request.getIndustrySector() != null && !request.getIndustrySector().isBlank()) {tenantData.setIndustrySector(request.getIndustrySector());}
        if(request.getEmail() != null && !request.getEmail().isBlank()) {tenantData.setEmail(request.getEmail());}
        if(request.getContact() != null && !request.getContact().isBlank()) {tenantData.setContact(request.getContact());}
        if(request.getOrganizationLogo() != null && !request.getOrganizationLogo().isBlank()) {tenantData.setOrganizationLogo(request.getOrganizationLogo());}
        if(request.getOrganizationWebsite() != null && !request.getOrganizationWebsite().isBlank()) {tenantData.setOrganizationWebsite(request.getOrganizationWebsite());}
        if(request.getAdminAccount() != null && !request.getAdminAccount().isBlank()) {tenantData.setAdminAccount(request.getAdminAccount());}
        if(request.getTenantType() != null && !request.getTenantType().isBlank()) {tenantData.setTenantType(request.getTenantType());}
        if(request.getLdap() != null && !request.getLdap().isBlank()) {tenantData.setLdap(request.getLdap());}
        if(request.getIsActive() != null) {tenantData.setIsActive(request.getIsActive());}

        tenantData.setUpdatedDate(LocalDateTime.now());

        tenantRepository.save(tenantData);

        return new TenantResponse(true, "OK!", tenantData.getId());
    }

    public Page<Tenants> getListTenant(
            Integer page,
            Integer size,
            String ordered,
            String name,
            String shortName,
            String address,
            String country,
            String industrySector,
            String email,
            String contact,
            String adminAccount,
            String tenantType,
            Boolean isActive
    ) {
        Sort sort = ordered.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by("Id").ascending() : Sort.by("Id").descending();
        Pageable pages = (Pageable) PageRequest.of(page, size, sort);

        return tenantRepository.findAll(
                Specification.where(TenantSpecifications.hasName(name)
                        .and(TenantSpecifications.hasShortName(shortName))
                        .and(TenantSpecifications.hasAddress(address))
                        .and(TenantSpecifications.hasCountry(country))
                        .and(TenantSpecifications.hasIndustrySector(industrySector))
                        .and(TenantSpecifications.hasEmail(email))
                        .and(TenantSpecifications.hasContact(contact))
                        .and(TenantSpecifications.hasAdminAccount(adminAccount))
                        .and(TenantSpecifications.hasTenantType(tenantType))
                        .and(TenantSpecifications.hasIsActive(isActive))
                ),
                pages
        );

    }

    public Optional<Tenants> getDetailTenant(String id) {
        return tenantRepository.findById(id);
    }

}
