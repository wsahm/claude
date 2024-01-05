package com.sunsheen.mom.generate.listener;

import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

public class JenkinsBuildConsoleStreamListener implements BuildConsoleStreamListener {

    private SseEmitter sseEmitter;

    public JenkinsBuildConsoleStreamListener(SseEmitter sseEmitter) {
        this.sseEmitter = sseEmitter;
    }

    @Override
    public void onData(String newLogChunk) {
        try {
            String[] console = newLogChunk.split("\n");
            for (String s : console) {
                sseEmitter.send(s);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void finished() {
        sseEmitter.complete();
    }
}
