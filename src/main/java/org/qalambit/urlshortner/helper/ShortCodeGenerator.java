package org.qalambit.urlshortner.helper;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class ShortCodeGenerator {

    private static final String ALPHABET = "0123456789qwertyuiopasdfghjklzxcvbnmQWWERTYUIOPASDFGHJKLZXCVBNM";

    private static final int LENGTH = 7;

    private final SecureRandom secureRandom  = new SecureRandom();

    public String generator(){
        StringBuilder sb = new StringBuilder(LENGTH);
        for(int i = 0; i< LENGTH ; i++){
            sb.append( ALPHABET.charAt( secureRandom.nextInt(ALPHABET.length()) ) );

        }

        return sb.toString();
    }


}
