package com.brainrush.live.youtube;

import com.brainrush.live.config.BrainRushProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;import org.springframework.stereotype.Component;
import javax.crypto.Cipher;import javax.crypto.spec.*;
import java.nio.file.*;import java.security.SecureRandom;import java.util.*;

@Component
public class OAuthTokenStore {
    private static final Logger log=LoggerFactory.getLogger(OAuthTokenStore.class);private static final Path FILE=Path.of("../data/youtube-token.bin");
    private final ObjectMapper json;private final byte[] key;private volatile TokenBundle memory;
    public OAuthTokenStore(ObjectMapper json, BrainRushProperties props){this.json=json;this.key=decodeKey(props.youtube().tokenEncryptionKey());if(key==null)log.warn("TOKEN_ENCRYPTION_KEY is not configured; OAuth tokens will be kept in memory only");}
    public synchronized void save(TokenBundle token){memory=token;if(key==null)return;try{Files.createDirectories(FILE.getParent());byte[] nonce=new byte[12];new SecureRandom().nextBytes(nonce);var cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));byte[] encrypted=cipher.doFinal(json.writeValueAsBytes(token));byte[] output=new byte[nonce.length+encrypted.length];System.arraycopy(nonce,0,output,0,nonce.length);System.arraycopy(encrypted,0,output,nonce.length,encrypted.length);Files.write(FILE,output,StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);}catch(Exception ex){throw new IllegalStateException("Could not securely persist OAuth token",ex);}}
    public synchronized Optional<TokenBundle> load(){if(memory!=null)return Optional.of(memory);if(key==null||!Files.exists(FILE))return Optional.empty();try{byte[] input=Files.readAllBytes(FILE),nonce=Arrays.copyOfRange(input,0,12),encrypted=Arrays.copyOfRange(input,12,input.length);var cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));memory=json.readValue(cipher.doFinal(encrypted),TokenBundle.class);return Optional.of(memory);}catch(Exception ex){log.error("Stored OAuth token could not be decrypted",ex);return Optional.empty();}}
    public synchronized void clear(){memory=null;try{Files.deleteIfExists(FILE);}catch(Exception ex){log.warn("Could not delete OAuth token file",ex);}}
    private byte[] decodeKey(String value){if(value==null||value.isBlank())return null;try{byte[] decoded=Base64.getDecoder().decode(value);return decoded.length==32?decoded:null;}catch(IllegalArgumentException ex){return null;}}
    public record TokenBundle(String accessToken,String refreshToken,long expiresAtEpochSeconds){}
}
