package com.rentease.service;

import com.rentease.dto.*;
import com.rentease.entity.*;
import com.rentease.exception.BadRequestException;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp");

    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final com.rentease.repository.LeaseRepository leaseRepository;
    private final com.rentease.repository.BillRepository billRepository;
    private final com.rentease.repository.MaintenanceTicketRepository maintenanceTicketRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PropertyAccessGuard accessGuard;

    @Value("${app.upload.folder}")
    private String uploadFolder;

    @Value("${app.upload.max-images-per-property}")
    private int maxImagesPerProperty;

    @Transactional(readOnly = true)
    public PageResponse<PropertyResponse> search(String keyword, String city, String state, PropertyType type,
                                                  BigDecimal minRent, BigDecimal maxRent, Integer bedrooms,
                                                  Boolean available, Long ownerId, Long managerId,
                                                  String sortBy, int page, int size) {

        Specification<Property> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("name")), like), cb.like(cb.lower(root.get("address")), like)));
            }
            if (city != null && !city.isBlank()) predicates.add(cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%"));
            if (state != null && !state.isBlank()) predicates.add(cb.like(cb.lower(root.get("state")), "%" + state.toLowerCase() + "%"));
            if (type != null) predicates.add(cb.equal(root.get("propertyType"), type));
            if (minRent != null) predicates.add(cb.greaterThanOrEqualTo(root.get("monthlyRent"), minRent));
            if (maxRent != null) predicates.add(cb.lessThanOrEqualTo(root.get("monthlyRent"), maxRent));
            if (bedrooms != null) predicates.add(cb.equal(root.get("bedrooms"), bedrooms));
            if (available != null) predicates.add(cb.equal(root.get("available"), available));
            if (ownerId != null) predicates.add(cb.equal(root.get("owner").get("id"), ownerId));
            if (managerId != null) predicates.add(cb.equal(root.get("manager").get("id"), managerId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = switch (sortBy == null ? "newest" : sortBy) {
            case "rent_low" -> Sort.by("monthlyRent").ascending();
            case "rent_high" -> Sort.by("monthlyRent").descending();
            default -> Sort.by("createdAt").descending();
        };

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Property> result = propertyRepository.findAll(spec, pageable);
        List<PropertyResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());

        return PageResponse.<PropertyResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getById(Long id) {
        return toResponse(findPropertyOrThrow(id));
    }

    @Transactional
    public PropertyResponse create(PropertyRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        if (actor.getRole() != Role.ADMIN && actor.getRole() != Role.PROPERTY_OWNER && actor.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins, owners, or managers can create properties");
        }

        User owner = actor.getRole() == Role.PROPERTY_OWNER ? actor : resolveOwnerForAdminOrManager(actor);
        User manager = resolveManager(request.getManagerId());

        Property property = Property.builder()
                .name(request.getName()).description(request.getDescription()).propertyType(request.getPropertyType())
                .address(request.getAddress()).city(request.getCity()).state(request.getState()).pincode(request.getPincode())
                .monthlyRent(request.getMonthlyRent()).securityDeposit(request.getSecurityDeposit())
                .bedrooms(request.getBedrooms()).bathrooms(request.getBathrooms()).area(request.getArea())
                .amenities(request.getAmenities()).furnishing(request.getFurnishing()).parking(request.isParking())
                .available(true).owner(owner).manager(manager).build();

        return toResponse(propertyRepository.save(property));
    }

    private User resolveOwnerForAdminOrManager(User actor) {
        // Admin/manager creating on behalf of an owner still needs an owner - default to self
        // so the record is never orphaned; reassign via update if a different owner is intended.
        return actor;
    }

    private User resolveManager(Long managerId) {
        if (managerId == null) return null;
        return userRepository.findById(managerId)
                .filter(u -> u.getRole() == Role.PROPERTY_MANAGER)
                .orElseThrow(() -> new BadRequestException("managerId must reference a valid PROPERTY_MANAGER user"));
    }

    @Transactional
    public PropertyResponse update(Long id, PropertyRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(id);
        accessGuard.assertCanManage(actor, property);

        property.setName(request.getName());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setState(request.getState());
        property.setPincode(request.getPincode());
        property.setMonthlyRent(request.getMonthlyRent());
        property.setSecurityDeposit(request.getSecurityDeposit());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setArea(request.getArea());
        property.setAmenities(request.getAmenities());
        property.setFurnishing(request.getFurnishing());
        property.setParking(request.isParking());
        if (request.getManagerId() != null) property.setManager(resolveManager(request.getManagerId()));

        return toResponse(propertyRepository.save(property));
    }

    @Transactional
    public PropertyResponse setAvailable(Long id, boolean available) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(id);
        accessGuard.assertCanManage(actor, property);
        property.setAvailable(available);
        return toResponse(propertyRepository.save(property));
    }

    @Transactional
    public void delete(Long id) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(id);
        accessGuard.assertCanManage(actor, property);

        // Any historical booking, lease, bill, or maintenance record - not just active ones -
        // holds a foreign key to this property, so a raw delete would fail with a constraint
        // violation and, if it somehow succeeded, would destroy real financial/legal history.
        boolean hasHistory = bookingRepository.existsByPropertyId(id)
                || leaseRepository.existsByPropertyId(id)
                || billRepository.existsByPropertyId(id)
                || maintenanceTicketRepository.existsByPropertyId(id);

        if (hasHistory) {
            throw new BadRequestException(
                    "This property has booking, lease, billing, or maintenance history and can't be deleted. Mark it unavailable instead.");
        }
        propertyRepository.deleteById(id);
    }

    @Transactional
    public List<PropertyImageResponse> uploadImages(Long propertyId, List<MultipartFile> files) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(propertyId);
        accessGuard.assertCanManage(actor, property);

        long existingCount = propertyImageRepository.countByPropertyId(propertyId);
        if (existingCount + files.size() > maxImagesPerProperty) {
            throw new BadRequestException("A property can have at most " + maxImagesPerProperty + " images");
        }

        try {
            Files.createDirectories(Path.of(uploadFolder));
        } catch (IOException e) {
            throw new BadRequestException("Could not prepare upload storage");
        }

        List<PropertyImageResponse> saved = new ArrayList<>();
        int nextOrder = (int) existingCount;
        boolean hasPrimaryAlready = existingCount > 0 && propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(propertyId)
                .stream().anyMatch(PropertyImage::isPrimaryImage);

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new BadRequestException("Unsupported image type: " + original + " (allowed: png, jpg, jpeg, webp)");
            }

            String filename = UUID.randomUUID() + "." + ext;
            try {
                Files.copy(file.getInputStream(), Path.of(uploadFolder, filename));
            } catch (IOException e) {
                throw new BadRequestException("Failed to store image: " + original);
            }

            boolean makePrimary = !hasPrimaryAlready && saved.isEmpty();
            PropertyImage image = propertyImageRepository.save(PropertyImage.builder()
                    .property(property).url("/uploads/properties/" + filename)
                    .primaryImage(makePrimary).sortOrder(nextOrder++).build());
            if (makePrimary) hasPrimaryAlready = true;

            saved.add(toImageResponse(image));
        }

        if (saved.isEmpty()) throw new BadRequestException("No valid image files were uploaded");
        return saved;
    }

    @Transactional
    public void deleteImage(Long propertyId, Long imageId) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(propertyId);
        accessGuard.assertCanManage(actor, property);

        PropertyImage image = propertyImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + imageId));
        if (!image.getProperty().getId().equals(propertyId)) {
            throw new ResourceNotFoundException("Image not found with id: " + imageId);
        }
        boolean wasPrimary = image.isPrimaryImage();
        propertyImageRepository.delete(image);

        if (wasPrimary) {
            propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(propertyId).stream().findFirst()
                    .ifPresent(next -> { next.setPrimaryImage(true); propertyImageRepository.save(next); });
        }
    }

    @Transactional
    public void setPrimaryImage(Long propertyId, Long imageId) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(propertyId);
        accessGuard.assertCanManage(actor, property);

        List<PropertyImage> images = propertyImageRepository.findByPropertyIdOrderBySortOrderAsc(propertyId);
        boolean found = false;
        for (PropertyImage img : images) {
            boolean isTarget = img.getId().equals(imageId);
            img.setPrimaryImage(isTarget);
            propertyImageRepository.save(img);
            if (isTarget) found = true;
        }
        if (!found) throw new ResourceNotFoundException("Image not found with id: " + imageId);
    }

    @Transactional
    public void reorderImages(Long propertyId, List<Long> orderedImageIds) {
        User actor = currentUserProvider.getCurrentUser();
        Property property = findPropertyOrThrow(propertyId);
        accessGuard.assertCanManage(actor, property);

        int order = 0;
        for (Long imageId : orderedImageIds) {
            PropertyImage image = propertyImageRepository.findById(imageId)
                    .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + imageId));
            if (!image.getProperty().getId().equals(propertyId)) {
                throw new BadRequestException("Image " + imageId + " does not belong to this property");
            }
            image.setSortOrder(order++);
            propertyImageRepository.save(image);
        }
    }

    private Property findPropertyOrThrow(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + id));
    }

    private PropertyImageResponse toImageResponse(PropertyImage image) {
        return PropertyImageResponse.builder().id(image.getId()).url(image.getUrl())
                .primary(image.isPrimaryImage()).sortOrder(image.getSortOrder()).build();
    }

    private PropertyResponse toResponse(Property property) {
        List<PropertyImageResponse> images = property.getImages().stream().map(this::toImageResponse).collect(Collectors.toList());
        return PropertyResponse.builder()
                .id(property.getId()).name(property.getName()).description(property.getDescription())
                .propertyType(property.getPropertyType()).address(property.getAddress()).city(property.getCity())
                .state(property.getState()).pincode(property.getPincode()).monthlyRent(property.getMonthlyRent())
                .securityDeposit(property.getSecurityDeposit()).bedrooms(property.getBedrooms())
                .bathrooms(property.getBathrooms()).area(property.getArea()).amenities(property.getAmenities())
                .furnishing(property.getFurnishing()).parking(property.isParking()).available(property.isAvailable())
                .ownerId(property.getOwner().getId()).ownerName(property.getOwner().getName())
                .managerId(property.getManager() != null ? property.getManager().getId() : null)
                .managerName(property.getManager() != null ? property.getManager().getName() : null)
                .images(images).createdAt(property.getCreatedAt()).build();
    }
}
