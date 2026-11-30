package com.brainrush.live.game;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class AnswerNormalizer {
    private static final Pattern STRICT_NUMBER=Pattern.compile("^[+-]?(?:\\d{1,12})(?:[.,]\\d{1,6})?$");
    public Optional<BigDecimal> normalize(String raw, boolean commandRequired) {
        if(raw==null) return Optional.empty();
        String value=raw.strip();
        if(commandRequired){
            if(!value.toLowerCase().startsWith("!answer ")) return Optional.empty();
            value=value.substring(8).strip();
        }
        if(!STRICT_NUMBER.matcher(value).matches()) return Optional.empty();
        try { return Optional.of(new BigDecimal(value.replace(',','.')).stripTrailingZeros()); }
        catch(NumberFormatException ex){ return Optional.empty(); }
    }
    public boolean equivalent(BigDecimal expected, BigDecimal actual){ return expected.compareTo(actual)==0; }
}
