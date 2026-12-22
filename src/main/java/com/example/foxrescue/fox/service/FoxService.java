package com.example.foxrescue.fox.service;

import com.example.foxrescue.fox.domain.Fox;
import com.example.foxrescue.fox.dto.CreateFoxRequest;
import com.example.foxrescue.fox.dto.FoxResponse;
import com.example.foxrescue.fox.dto.UpdateFoxRequest;
import com.example.foxrescue.fox.repository.FoxRepository;
import com.example.foxrescue.shared.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoxService {

    private final FoxRepository foxRepository;

    public FoxService(FoxRepository foxRepository) {
        this.foxRepository = foxRepository;
    }

    @Transactional
    public FoxResponse register(CreateFoxRequest request) {
        Fox fox = new Fox(
                request.name().trim(),
                request.species(),
                request.ageMonths()
        );
        return FoxResponse.from(foxRepository.save(fox));
    }

    @Transactional(readOnly = true)
    public List<FoxResponse> findAll() {
        return foxRepository.findAll().stream()
                .map(FoxResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FoxResponse findById(Long id) {
        return FoxResponse.from(findFoxOrThrow(id));
    }

    @Transactional
    public FoxResponse update(Long id, UpdateFoxRequest request) {
        Fox fox = findFoxOrThrow(id);
        fox.updateDetails(
                request.name().trim(),
                request.species(),
                request.ageMonths()
        );
        return FoxResponse.from(foxRepository.save(fox));
    }

    @Transactional
    public void delete(Long id) {
        foxRepository.delete(findFoxOrThrow(id));
    }

    private Fox findFoxOrThrow(Long id) {
        return foxRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Raposa não encontrada: " + id));
    }
}
