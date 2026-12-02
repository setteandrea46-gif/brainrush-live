package com.brainrush.live.service;

import com.brainrush.live.config.BrainRushProperties;
import jakarta.annotation.PreDestroy;
import org.slf4j.*;import org.springframework.stereotype.Service;
import java.io.*;import java.net.URI;import java.net.http.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;import java.time.*;import java.util.concurrent.*;import java.util.regex.*;

@Service
public class CloudflareTunnelService {
    private static final Logger log=LoggerFactory.getLogger(CloudflareTunnelService.class);
    private static final Pattern QUICK_URL=Pattern.compile("https://[a-z0-9-]+\\.trycloudflare\\.com",Pattern.CASE_INSENSITIVE);
    private final BrainRushProperties properties;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NORMAL).build();
    private volatile Process process;private volatile String publicBaseUrl="",state="STOPPED",lastError="";private volatile Instant startedAt;private volatile CountDownLatch urlReady=new CountDownLatch(0);
    public CloudflareTunnelService(BrainRushProperties properties){this.properties=properties;}

    public StatusView ensureStarted(){
        CountDownLatch latch;
        synchronized(this){
            if(process==null||!process.isAlive())launch();
            if("READY".equals(state)&&!publicBaseUrl.isBlank())return view();
            latch=urlReady;
        }
        try{if(!latch.await(30,TimeUnit.SECONDS)){lastError="Cloudflare non ha restituito un URL entro 30 secondi";state="ERROR";return view();}}
        catch(InterruptedException ex){Thread.currentThread().interrupt();lastError="Avvio tunnel interrotto";state="ERROR";return view();}
        verifyPublicOverlay();return view();
    }
    private void launch(){
        Path executable=Path.of(properties.publicGateway().cloudflaredPath()).toAbsolutePath().normalize();
        if(!Files.isRegularFile(executable)){state="MISSING_BINARY";lastError="cloudflared.exe non trovato: "+executable;urlReady=new CountDownLatch(0);return;}
        try{
            String origin="http://127.0.0.1:"+properties.publicGateway().port();
            var builder=new ProcessBuilder(executable.toString(),"tunnel","--no-autoupdate","--url",origin,"--loglevel","info");
            builder.redirectErrorStream(true);process=builder.start();state="STARTING";lastError="";publicBaseUrl="";startedAt=Instant.now();urlReady=new CountDownLatch(1);
            Thread.ofVirtual().name("cloudflared-output").start(()->readOutput(process));
            log.info("Starting Cloudflare Quick Tunnel for filtered origin {}",origin);
        }catch(Exception ex){state="ERROR";lastError=ex.getMessage();urlReady.countDown();log.error("Cannot start cloudflared",ex);}
    }
    private void readOutput(Process running){
        try(var reader=new BufferedReader(new InputStreamReader(running.getInputStream(),StandardCharsets.UTF_8))){String line;while((line=reader.readLine())!=null){log.debug("cloudflared: {}",line);var match=QUICK_URL.matcher(line);if(match.find()&&publicBaseUrl.isBlank()){publicBaseUrl=match.group();state="VERIFYING";urlReady.countDown();}}}
        catch(IOException ex){if(running.isAlive())lastError=ex.getMessage();}
        finally{if(process==running&&!"STOPPED".equals(state)){int code=running.isAlive()?-1:running.exitValue();if(!"READY".equals(state)){state="ERROR";if(lastError.isBlank())lastError="cloudflared terminato con codice "+code;}urlReady.countDown();}}
    }
    private void verifyPublicOverlay(){
        if(publicBaseUrl.isBlank())return;String overlay=publicBaseUrl+"/live";
        for(int attempt=0;attempt<15;attempt++)try{var request=HttpRequest.newBuilder(URI.create(overlay)).timeout(Duration.ofSeconds(5)).GET().build();var response=http.send(request,HttpResponse.BodyHandlers.discarding());if(response.statusCode()==200){state="READY";lastError="";return;}lastError="Verifica HTTPS: HTTP "+response.statusCode();Thread.sleep(1000);}catch(InterruptedException ex){Thread.currentThread().interrupt();break;}catch(Exception ex){lastError="Verifica HTTPS: "+ex.getMessage();try{Thread.sleep(1000);}catch(InterruptedException interrupted){Thread.currentThread().interrupt();break;}}
        state="ERROR";
    }
    public synchronized StatusView stop(){var running=process;process=null;if(running!=null&&running.isAlive()){running.destroy();try{if(!running.waitFor(4,TimeUnit.SECONDS))running.destroyForcibly();}catch(InterruptedException ex){Thread.currentThread().interrupt();running.destroyForcibly();}}state="STOPPED";publicBaseUrl="";lastError="";startedAt=null;return view();}
    public StatusView view(){boolean running=process!=null&&process.isAlive();String overlay=publicBaseUrl.isBlank()?"":publicBaseUrl+"/live?output=tiktok";return new StatusView(state,running,"READY".equals(state),"http://127.0.0.1:"+properties.publicGateway().port(),overlay,lastError,startedAt);}
    @PreDestroy public void shutdown(){stop();}
    public record StatusView(String state,boolean processRunning,boolean ready,String localGatewayUrl,String overlayUrl,String lastError,Instant startedAt){}
}
