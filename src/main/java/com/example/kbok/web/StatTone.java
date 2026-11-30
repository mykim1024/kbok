package com.example.kbok.web;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

@Component("tone")
public class StatTone {
    
    public String higherBetter(BigDecimal value, BigDecimal average, boolean judged){
        return judge(value, average, judged, 1);
    }

    public String lowerBetter(BigDecimal value, BigDecimal average, boolean judged){
        return judge(value, average, judged, -1);
    }

    private String judge(BigDecimal value, BigDecimal average, boolean judged, int direction){
        if(!judged || value == null || average == null){
            return "";
        }

        int result = value.compareTo(average) * direction;
        if(result > 0) return "good";
        if(result < 0) return "bad";

        return "";
    }
}
