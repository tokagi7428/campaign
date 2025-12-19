package com.discount.campaign.controller;

import com.discount.campaign.model.request.CartRequestDto;
import com.discount.campaign.service.DiscountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/discount")
public class DiscountController {

    @Autowired
    private DiscountService discountService;

    @PostMapping("/calculate")
    public ResponseEntity<?> calculate(@Valid @RequestBody CartRequestDto requestDto) throws Exception{
        System.out.println("Calculate Request is incoming : " + asJsonString(requestDto));
        double total = discountService.calculate(requestDto);
        Map<String,Object> response = new HashMap<>();
        response.put("total", total);
        return ResponseEntity.ok(response);
    }

    private String asJsonString(Object obj) {
        try{
            return new ObjectMapper().writeValueAsString(obj);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }
}
