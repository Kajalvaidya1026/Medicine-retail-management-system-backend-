package com.deesha.medicine_distribution.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.deesha.medicine_distribution.model.QuotationMaster;
import com.deesha.medicine_distribution.model.QuotationDetail;
import com.deesha.medicine_distribution.repository.QuotationMasterRepository;
import com.deesha.medicine_distribution.repository.QuotationDetailRepository;

@RestController
@RequestMapping("/quotation")
@CrossOrigin(origins = "*")
public class QuotationController {

    private final QuotationMasterRepository quotationMasterRepository;
    private final QuotationDetailRepository quotationDetailRepository;

    public QuotationController(
            QuotationMasterRepository quotationMasterRepository,
            QuotationDetailRepository quotationDetailRepository) {

        this.quotationMasterRepository = quotationMasterRepository;
        this.quotationDetailRepository = quotationDetailRepository;
    }

    // GET QUOTATION BY QUOTATION NUMBER
    @GetMapping("/number/{quotationNo}")
    public ResponseEntity<?> getQuotationByNumber(
            @PathVariable String quotationNo) {

        Optional<QuotationMaster> quotationOptional =
                quotationMasterRepository.findByQuotationNo(quotationNo);

        if (quotationOptional.isEmpty()) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("flag", false);
            response.put("message", "Quotation not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        QuotationMaster quotation = quotationOptional.get();

        List<QuotationDetail> details =
                quotationDetailRepository.findByQuotationId(
                        quotation.getQuotationId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("flag", true);
        response.put("message", "Quotation found successfully");
        response.put("quotation", quotation);
        response.put("products", details);

        return ResponseEntity.ok(response);
    }
}