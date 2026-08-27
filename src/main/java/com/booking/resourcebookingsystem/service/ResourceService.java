package com.booking.resourcebookingsystem.service;

import com.booking.resourcebookingsystem.dto.ResourceRequest;
import com.booking.resourcebookingsystem.dto.ResourceResponse;
import com.booking.resourcebookingsystem.entity.Resource;
import com.booking.resourcebookingsystem.repository.ResourceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public Page<ResourceResponse> getResources(Boolean available, Pageable pageable) {
        Page<Resource> page = available == null
                ? resourceRepository.findAll(pageable)
                : resourceRepository.findByAvailable(available, pageable);

        return page.map(ResourceResponse::from);
    }

    public ResourceResponse getById(Long id) {
        return ResourceResponse.from(findEntity(id));
    }

    public ResourceResponse create(ResourceRequest request) {
        Resource resource = new Resource(
                request.getName(),
                request.getDescription(),
                request.isAvailable()
        );
        return ResourceResponse.from(resourceRepository.save(resource));
    }

    public ResourceResponse update(Long id, ResourceRequest request) {
        Resource resource = findEntity(id);
        resource.setName(request.getName());
        resource.setDescription(request.getDescription());
        resource.setAvailable(request.isAvailable());
        return ResourceResponse.from(resourceRepository.save(resource));
    }

    public void delete(Long id) {
        if (!resourceRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
        }
        resourceRepository.deleteById(id);
    }

    private Resource findEntity(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found: " + id));
    }
}
